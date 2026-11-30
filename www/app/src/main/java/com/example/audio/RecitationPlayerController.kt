package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.RecitationConfig
import com.example.data.model.RecitationPlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Manages ayah-by-ayah recitation playback with Teacher Mode repetition:
 * - Individual ayah repeat (1..10x)
 * - Full selected range repeat (1..10x or infinite)
 * - Offline file priority with automatic streaming fallback and repeat caching
 */
class RecitationPlayerController(
    private val downloadManager: AudioDownloadManager,
    private val onActiveAyahChanged: (surahNumber: Int, ayahNumber: Int) -> Unit
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var activeConfig: RecitationConfig? = null
    private var playbackGeneration = 0L

    private val _state = MutableStateFlow(RecitationPlaybackState())
    val state: StateFlow<RecitationPlaybackState> = _state.asStateFlow()

    fun startRecitation(config: RecitationConfig) {
        val surah = QuranMetadataCatalog.getSurahByNumber(config.surahNumber)
        val safeStart = config.startAyah.coerceIn(1, surah.ayahCount)
        val safeEnd = config.endAyah.coerceIn(safeStart, surah.ayahCount)
        val sanitized = config.copy(startAyah = safeStart, endAyah = safeEnd)

        activeConfig = sanitized
        playbackGeneration++

        _state.value = RecitationPlaybackState(
            isActive = true,
            isPlaying = false,
            isBuffering = true,
            reciter = sanitized.reciter,
            surahNumber = sanitized.surahNumber,
            currentAyah = safeStart,
            startAyah = safeStart,
            endAyah = safeEnd,
            currentAyahRepeat = 1,
            totalAyahRepeats = sanitized.ayahRepeatCount,
            currentRangeRepeat = 1,
            totalRangeRepeats = sanitized.rangeRepeatCount
        )

        onActiveAyahChanged(sanitized.surahNumber, safeStart)
        playCurrentSlot(playbackGeneration)
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        val current = _state.value
        if (!current.isActive) return

        if (current.isPlaying) {
            runCatching { player.pause() }
            _state.update { it.copy(isPlaying = false) }
            progressJob?.cancel()
        } else {
            runCatching { player.start() }
            _state.update { it.copy(isPlaying = true) }
            startProgressTicker()
        }
    }

    fun nextAyah() {
        val current = _state.value
        val config = activeConfig ?: return
        if (!current.isActive) return

        val next = current.currentAyah + 1
        if (next <= config.endAyah) {
            playbackGeneration++
            _state.update {
                it.copy(
                    currentAyah = next,
                    currentAyahRepeat = 1,
                    isBuffering = true,
                    errorMessage = null
                )
            }
            onActiveAyahChanged(config.surahNumber, next)
            playCurrentSlot(playbackGeneration)
        } else {
            handleRangeCompleted()
        }
    }

    fun previousAyah() {
        val current = _state.value
        val config = activeConfig ?: return
        if (!current.isActive) return

        val prev = (current.currentAyah - 1).coerceAtLeast(config.startAyah)
        playbackGeneration++
        _state.update {
            it.copy(
                currentAyah = prev,
                currentAyahRepeat = 1,
                isBuffering = true,
                errorMessage = null
            )
        }
        onActiveAyahChanged(config.surahNumber, prev)
        playCurrentSlot(playbackGeneration)
    }

    fun stop() {
        playbackGeneration++
        progressJob?.cancel()
        releasePlayer()
        activeConfig = null
        _state.value = RecitationPlaybackState(isActive = false)
    }

    private fun playCurrentSlot(gen: Long) {
        val config = activeConfig ?: return
        val current = _state.value
        val ayahNum = current.currentAyah

        releasePlayer()
        progressJob?.cancel()

        val (source, isOffline) = downloadManager.resolveAudioSource(
            reciter = config.reciter,
            surahNumber = config.surahNumber,
            ayahNumber = ayahNum
        )

        _state.update {
            it.copy(
                isBuffering = !isOffline,
                isPlaying = false,
                isPlayingOfflineFile = isOffline,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        // Pre-cache current & next ayah in background so repeats and transitions play smoothly offline
        scope.launch(Dispatchers.IO) {
            if (!isOffline) {
                downloadManager.ensureAyahCachedForRepeats(config.reciter, config.surahNumber, ayahNum)
            }
            if (ayahNum + 1 <= config.endAyah) {
                downloadManager.ensureAyahCachedForRepeats(config.reciter, config.surahNumber, ayahNum + 1)
            }
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { mp ->
                    if (gen != playbackGeneration) {
                        runCatching { mp.release() }
                        return@setOnPreparedListener
                    }
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = mp.duration.coerceAtLeast(0),
                            positionMs = 0
                        )
                    }
                    mp.start()
                    startProgressTicker()
                }
                setOnCompletionListener {
                    if (gen != playbackGeneration) return@setOnCompletionListener
                    handleAyahAudioFinished()
                }
                setOnErrorListener { _, _, _ ->
                    if (gen != playbackGeneration) return@setOnErrorListener true
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "تعذر تشغيل التلاوة. تحقق من الاتصال أو حمّل السورة أوفلاين."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Throwable) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "تعذر تهيئة المشغل الصوتي."
                )
            }
        }
    }

    private fun handleAyahAudioFinished() {
        val config = activeConfig ?: return
        val current = _state.value

        if (current.currentAyahRepeat < config.ayahRepeatCount) {
            playbackGeneration++
            _state.update { it.copy(currentAyahRepeat = it.currentAyahRepeat + 1) }
            playCurrentSlot(playbackGeneration)
            return
        }

        if (current.currentAyah < config.endAyah) {
            val next = current.currentAyah + 1
            playbackGeneration++
            _state.update {
                it.copy(
                    currentAyah = next,
                    currentAyahRepeat = 1
                )
            }
            onActiveAyahChanged(config.surahNumber, next)
            playCurrentSlot(playbackGeneration)
        } else {
            handleRangeCompleted()
        }
    }

    private fun handleRangeCompleted() {
        val config = activeConfig ?: return
        val current = _state.value
        val shouldRepeatRange = config.rangeRepeatCount == 0 ||
            current.currentRangeRepeat < config.rangeRepeatCount

        if (shouldRepeatRange) {
            playbackGeneration++
            _state.update {
                it.copy(
                    currentAyah = config.startAyah,
                    currentAyahRepeat = 1,
                    currentRangeRepeat = it.currentRangeRepeat + 1
                )
            }
            onActiveAyahChanged(config.surahNumber, config.startAyah)
            playCurrentSlot(playbackGeneration)
        } else {
            progressJob?.cancel()
            releasePlayer()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isActive = false
                )
            }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && _state.value.isPlaying) {
                    val pos = runCatching { player.currentPosition }.getOrDefault(0)
                    val dur = runCatching { player.duration }.getOrDefault(_state.value.durationMs)
                    _state.update {
                        it.copy(
                            positionMs = pos.coerceAtLeast(0),
                            durationMs = dur.coerceAtLeast(0)
                        )
                    }
                }
                delay(200L)
            }
        }
    }

    private fun releasePlayer() {
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching {
                if (old.isPlaying) old.stop()
            }
            runCatching { old.release() }
        }
    }

    fun release() {
        stop()
    }
}
