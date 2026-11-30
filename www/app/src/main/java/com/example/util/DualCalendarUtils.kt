package com.example.util

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.ULocale
import com.example.data.model.DualDateDisplay
import java.util.Date
import java.util.Locale

object DualCalendarUtils {

    fun getTodayDualDates(nowMillis: Long = System.currentTimeMillis()): DualDateDisplay {
        val date = Date(nowMillis)

        return try {
            val hijriArLocale = ULocale("ar-SA@calendar=islamic-umalqura")
            val hijriEnLocale = ULocale("en@calendar=islamic-umalqura")

            val hijriArCalendar = Calendar.getInstance(hijriArLocale).apply {
                timeInMillis = nowMillis
            }
            val hijriEnCalendar = Calendar.getInstance(hijriEnLocale).apply {
                timeInMillis = nowMillis
            }

            val hijriArFmt = SimpleDateFormat("EEEE d MMMM yyyy هـ", hijriArLocale).apply {
                calendar = hijriArCalendar
            }
            val hijriEnFmt = SimpleDateFormat("d MMMM yyyy AH", hijriEnLocale).apply {
                calendar = hijriEnCalendar
            }

            val gregArFmt = SimpleDateFormat("EEEE d MMMM yyyy م", ULocale("ar-SA"))
            val gregEnFmt = SimpleDateFormat("EEE, d MMM yyyy", ULocale.ENGLISH)

            DualDateDisplay(
                hijriArabic = hijriArFmt.format(date),
                hijriEnglish = hijriEnFmt.format(date),
                gregorianArabic = gregArFmt.format(date),
                gregorianEnglish = gregEnFmt.format(date)
            )
        } catch (_: Throwable) {
            val gregAr = java.text.SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ar")).format(date)
            val gregEn = java.text.SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(date)
            DualDateDisplay(
                hijriArabic = "التقويم الهجري",
                hijriEnglish = "Hijri Calendar",
                gregorianArabic = gregAr,
                gregorianEnglish = gregEn
            )
        }
    }
}
