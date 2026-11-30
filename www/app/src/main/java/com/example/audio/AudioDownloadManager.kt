package com.example.audio

import android.content.Context
import com.example.data.model.AudioDownloadState
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.ReciterCatalog
import com.example.data.model.ReciterInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class AudioDownloadManager(context: Context) {

    private val rootDir = File(context.filesDir, "recitations").apply { mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val _downloadState = MutableStateFlow(AudioDownloadState())
    val downloadState: StateFlow<AudioDownloadState> = _downloadState.asStateFlow()

    private val _offlineVersionTick = MutableStateFlow(0)
    val offlineVersionTick: StateFlow<Int> = _offlineVersionTick.asStateFlow()

    private var activeJob: Job? = null

    fun getLocalFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File {
        val dir = File(rootDir, reciterId)
        return File(dir, ReciterCatalog.buildAyahFileName(surahNumber, ayahNumber))
    }

    fun isAyahDownloaded(reciterId: String, surahNumber: Int, ayahNumber: Int): Boolean {
        val file = getLocalFile(reciterId, surahNumber, ayahNumber)
        return file.exists() && file.length() > 512L
    }

    fun countDownloadedInSurah(reciterId: String, surahNumber: Int): Int {
        val surah = QuranMetadataCatalog.getSurahByNumber(surahNumber)
        var count = 0
        for (ayah in 1..surah.ayahCount) {
            if (isAyahDownloaded(reciterId, surahNumber, ayah)) {
                count++
            }
        }
        return count
    }

    fun isSurahFullyDownloaded(reciterId: String, surahNumber: Int): Boolean {
        val surah = QuranMetadataCatalog.getSurahByNumber(surahNumber)
        return countDownloadedInSurah(reciterId, surahNumber) >= surah.ayahCount
    }

    fun resolveAudioSource(reciter: ReciterInfo, surahNumber: Int, ayahNumber: Int): Pair<String, Boolean> {
        val local = getLocalFile(reciter.id, surahNumber, ayahNumber)
        return if (local.exists() && local.length() > 512L) {
            local.absolutePath to true
        } else {
            ReciterCatalog.buildAyahAudioUrl(reciter, surahNumber, ayahNumber) to false
        }
    }

    fun downloadRange(
        reciter: ReciterInfo,
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int
    ) {
        activeJob?.cancel()
        val surah = QuranMetadataCatalog.getSurahByNumber(surahNumber)
        val safeStart = startAyah.coerceIn(1, surah.ayahCount)
        val safeEnd = endAyah.coerceIn(safeStart, surah.ayahCount)
        val total = (safeEnd - safeStart) + 1

        activeJob = scope.launch {
            val reciterDir = File(rootDir, reciter.id).apply { mkdirs() }
            var completed = 0
            _downloadState.value = AudioDownloadState(
                isDownloading = true,
                reciterId = reciter.id,
                surahNumber = surahNumber,
                completedFiles = 0,
                totalFiles = total,
                statusMessage = "جاري تحميل سورة ${surah.arabicName} بصوت ${reciter.arabicName}…"
            )

            try {
                for (ayah in safeStart..safeEnd) {
                    val target = File(reciterDir, ReciterCatalog.buildAyahFileName(surahNumber, ayah))
                    if (!target.exists() || target.length() <= 512L) {
                        val url = ReciterCatalog.buildAyahAudioUrl(reciter, surahNumber, ayah)
                        downloadSingleFile(url, target)
                    }
                    completed++
                    _downloadState.value = _downloadState.value.copy(
                        completedFiles = completed
                    )
                    _offlineVersionTick.value += 1
                }

                _downloadState.value = AudioDownloadState(
                    isDownloading = false,
                    reciterId = reciter.id,
                    surahNumber = surahNumber,
                    completedFiles = total,
                    totalFiles = total,
                    statusMessage = "تم التحميل بنجاح للاستماع أوفلاين"
                )
            } catch (_: CancellationException) {
                _downloadState.value = AudioDownloadState(
                    isDownloading = false,
                    statusMessage = "تم إيقاف التحميل"
                )
            } catch (_: Throwable) {
                _downloadState.value = AudioDownloadState(
                    isDownloading = false,
                    reciterId = reciter.id,
                    surahNumber = surahNumber,
                    completedFiles = completed,
                    totalFiles = total,
                    errorMessage = "تعذر إكمال التحميل. تحقق من الاتصال بالإنترنت."
                )
            }
        }
    }

    fun cancelDownload() {
        activeJob?.cancel()
        activeJob = null
        _downloadState.value = AudioDownloadState(isDownloading = false)
    }

    fun deleteSurahDownloads(reciterId: String, surahNumber: Int) {
        scope.launch {
            val surah = QuranMetadataCatalog.getSurahByNumber(surahNumber)
            for (ayah in 1..surah.ayahCount) {
                val f = getLocalFile(reciterId, surahNumber, ayah)
                if (f.exists()) f.delete()
            }
            _offlineVersionTick.value += 1
        }
    }

    /**
     * Silently caches a streamed ayah so repeats (e.g. 5x or 10x) play directly from disk.
     */
    suspend fun ensureAyahCachedForRepeats(reciter: ReciterInfo, surahNumber: Int, ayahNumber: Int) {
        val target = getLocalFile(reciter.id, surahNumber, ayahNumber)
        if (target.exists() && target.length() > 512L) return
        target.parentFile?.mkdirs()
        runCatching {
            val url = ReciterCatalog.buildAyahAudioUrl(reciter, surahNumber, ayahNumber)
            downloadSingleFile(url, target)
            _offlineVersionTick.value += 1
        }
    }

    private fun downloadSingleFile(url: String, target: File) {
        val tempFile = File(target.parentFile, "${target.name}.tmp")
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            val body = response.body ?: throw IllegalStateException("Empty body")
            body.byteStream().use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
        if (tempFile.exists() && tempFile.length() > 512L) {
            if (target.exists()) target.delete()
            tempFile.renameTo(target)
        } else {
            tempFile.delete()
            throw IllegalStateException("Invalid audio file")
        }
    }
}
