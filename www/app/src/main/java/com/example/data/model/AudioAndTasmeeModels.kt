package com.example.data.model

data class ReciterInfo(
    val id: String,
    val arabicName: String,
    val styleLabel: String,
    val qualityLabel: String,
    val everyAyahFolder: String
)

object ReciterCatalog {
    val reciters: List<ReciterInfo> = listOf(
        ReciterInfo(
            id = "maher_muaiqly",
            arabicName = "ماهر المعيقلي",
            styleLabel = "مرتّل",
            qualityLabel = "١٢٨ ك.ب/ث",
            everyAyahFolder = "MaherAlMuaiqly128kbps"
        ),
        ReciterInfo(
            id = "yasser_dosari",
            arabicName = "ياسر الدوسري",
            styleLabel = "مرتّل",
            qualityLabel = "١٢٨ ك.ب/ث",
            everyAyahFolder = "Yasser_Ad-Dussary_128kbps"
        ),
        ReciterInfo(
            id = "abdulbasit_murattal",
            arabicName = "عبد الباسط عبد الصمد",
            styleLabel = "مرتّل",
            qualityLabel = "١٩٢ ك.ب/ث",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps"
        ),
        ReciterInfo(
            id = "abdulbasit_mujawwad",
            arabicName = "عبد الباسط عبد الصمد",
            styleLabel = "مجوّد",
            qualityLabel = "١٢٨ ك.ب/ث",
            everyAyahFolder = "Abdul_Basit_Mujawwad_128kbps"
        ),
        ReciterInfo(
            id = "husary_muallim",
            arabicName = "محمود خليل الحصري",
            styleLabel = "المقرئ المعلم",
            qualityLabel = "١٢٨ ك.ب/ث",
            everyAyahFolder = "Husary_Muallim_128kbps"
        ),
        ReciterInfo(
            id = "minshawi_murattal",
            arabicName = "محمد صديق المنشاوي",
            styleLabel = "مرتّل",
            qualityLabel = "١٢٨ ك.ب/ث",
            everyAyahFolder = "Minshawy_Murattal_128kbps"
        )
    )

    fun getById(id: String): ReciterInfo {
        return reciters.firstOrNull { it.id == id } ?: reciters.first()
    }

    fun buildAyahFileName(surahNumber: Int, ayahNumber: Int): String {
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "$s$a.mp3"
    }

    fun buildAyahAudioUrl(reciter: ReciterInfo, surahNumber: Int, ayahNumber: Int): String {
        return "https://everyayah.com/data/${reciter.everyAyahFolder}/${buildAyahFileName(surahNumber, ayahNumber)}"
    }
}

data class RecitationConfig(
    val reciter: ReciterInfo,
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
    val ayahRepeatCount: Int = 1,
    val rangeRepeatCount: Int = 1 // 0 means infinite loop
)

data class RecitationPlaybackState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val reciter: ReciterInfo = ReciterCatalog.reciters.first(),
    val surahNumber: Int = 1,
    val currentAyah: Int = 1,
    val startAyah: Int = 1,
    val endAyah: Int = 7,
    val currentAyahRepeat: Int = 1,
    val totalAyahRepeats: Int = 1,
    val currentRangeRepeat: Int = 1,
    val totalRangeRepeats: Int = 1,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val isPlayingOfflineFile: Boolean = false,
    val errorMessage: String? = null
)

data class AudioDownloadState(
    val isDownloading: Boolean = false,
    val reciterId: String = "",
    val surahNumber: Int = 0,
    val completedFiles: Int = 0,
    val totalFiles: Int = 0,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

enum class TasmeeWordStatus {
    HIDDEN,
    CORRECT,
    MISTAKE
}

data class TasmeeWordSlot(
    val id: Int,
    val ayahGlobalNumber: Int,
    val surahNumber: Int,
    val ayahNumberInSurah: Int,
    val displayUthmaniWord: String,
    val canonicalWord: String,
    val rawUthmaniWord: String,
    val status: TasmeeWordStatus = TasmeeWordStatus.HIDDEN,
    val heardMistake: String? = null
)

data class TasmeeSessionState(
    val isTasmeeMode: Boolean = false,
    val isListening: Boolean = false,
    val pageNumber: Int = 1,
    val words: List<TasmeeWordSlot> = emptyList(),
    val cursorIndex: Int = 0,
    val currentAyahNumber: Int = 1,
    val currentSurahNumber: Int = 1,
    val liveTranscript: String = "",
    val lastMistakeNotice: String? = null,
    val rmsLevel: Float = 0f,
    val correctCount: Int = 0,
    val mistakeCount: Int = 0,
    val isPageCompleted: Boolean = false,
    val sttErrorMessage: String? = null
)
