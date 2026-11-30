package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AyahNoteItem
import com.example.data.model.AyahOfTheDay
import com.example.data.model.BookmarkColor
import com.example.data.model.BookmarkItem
import com.example.data.model.DualDateDisplay
import com.example.data.model.KhatmahPlan
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.StarredAyahItem
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.util.ArabicTextUtils
import java.util.Locale

/**
 * Compact collapsible "Ayah of the Day" banner displayed on the main reader chrome
 * showing both Hijri & Gregorian dates in both Arabic and English.
 */
@Composable
fun AyahOfTheDayBannerCard(
    ayahOfTheDay: AyahOfTheDay,
    dualDates: DualDateDisplay,
    onJumpToAyahPage: (Int) -> Unit,
    onOpenFullHub: () -> Unit,
    onShareBanner: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    Surface(
        color = colors.chromeSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, colors.frameSecondary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenFullHub)
            .testTag("ayah_of_day_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = colors.frameSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "آية اليوم • سورة ${ayahOfTheDay.surahName}",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.chromeAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "التدبر والختمة",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.chromeAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.chromeAccent.copy(alpha = 0.12f))
                            .clickable(onClick = onOpenFullHub)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onShareBanner,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("share_ayah_banner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "مشاركة آية اليوم",
                            tint = colors.chromeAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismissBanner,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("dismiss_ayah_banner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إخفاء بطاقة آية اليوم",
                            tint = colors.secondaryInk,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Dual Calendar Dates (Arabic + English)
            Text(
                text = "${dualDates.hijriArabic}  •  ${dualDates.gregorianArabic}",
                fontFamily = CairoUiFontFamily,
                fontSize = 10.sp,
                color = colors.secondaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${dualDates.hijriEnglish}  •  ${dualDates.gregorianEnglish}",
                fontFamily = CairoUiFontFamily,
                fontSize = 10.sp,
                color = colors.secondaryInk.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "﴿${ayahOfTheDay.uthmaniText}﴾",
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 15.sp,
                    color = colors.inkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ص ${ArabicTextUtils.toArabicDigits(ayahOfTheDay.pageNumber)}",
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = colors.chromeAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onJumpToAyahPage(ayahOfTheDay.pageNumber) }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun AyahOfTheDayCard(
    ayahOfTheDay: AyahOfTheDay,
    dualDates: DualDateDisplay,
    onJumpToPage: (Int) -> Unit,
    onShare: (AyahOfTheDay, DualDateDisplay) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current

    Surface(
        color = colors.paperBackground,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, colors.frameSecondary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .testTag("ayah_of_day_full_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IslamicStarIcon(
                        tintPrimary = colors.chromeAccent,
                        tintSecondary = colors.frameSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "آية اليوم",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.chromeAccent
                    )
                }

                Surface(
                    color = colors.chromeAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "سورة ${ayahOfTheDay.surahName} • آية ${ArabicTextUtils.toArabicDigits(ayahOfTheDay.ayahNumber)}",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.chromeAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hijri & Gregorian Dates in both Arabic & English
            Surface(
                color = colors.frameAccentFill,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dualDates.hijriArabic,
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = colors.inkText
                        )
                        Text(
                            text = dualDates.gregorianArabic,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk
                        )
                    }
                    HorizontalDivider(color = colors.frameSecondary.copy(alpha = 0.25f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dualDates.hijriEnglish,
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = colors.inkText
                        )
                        Text(
                            text = dualDates.gregorianEnglish,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "﴿${ayahOfTheDay.uthmaniText}﴾",
                fontFamily = AmiriQuranFontFamily,
                fontSize = 21.sp,
                lineHeight = 40.sp,
                color = colors.inkText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "التفسير الميسر: ${ayahOfTheDay.muyassarNote}",
                fontFamily = CairoUiFontFamily,
                fontSize = 13.sp,
                lineHeight = 22.sp,
                color = colors.secondaryInk
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onShare(ayahOfTheDay, dualDates) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_ayah_of_day_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                }
                Button(
                    onClick = { onJumpToPage(ayahOfTheDay.pageNumber) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("jump_ayah_of_day_button")
                ) {
                    Text(
                        text = "فتح صفحة ${ArabicTextUtils.toArabicDigits(ayahOfTheDay.pageNumber)}",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TadabburAndKhatmahSheet(
    initialTab: Int,
    currentPage: Int,
    ayahOfTheDay: AyahOfTheDay,
    dualDates: DualDateDisplay,
    khatmahPlan: KhatmahPlan?,
    bookmarks: List<BookmarkItem>,
    starredAyahs: List<StarredAyahItem>,
    ayahNotes: List<AyahNoteItem>,
    onCreateOrUpdateKhatmah: (totalDays: Int, startPage: Int) -> Unit,
    onCompleteTodayWird: () -> Unit,
    onSyncKhatmahToCurrentPage: () -> Unit,
    onUpdateKhatmahReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onJumpToPage: (page: Int, highlightAyahGlobalNumber: Int?) -> Unit,
    onShareAyahOfDay: (AyahOfTheDay, DualDateDisplay) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onRemoveStarred: (Int) -> Unit,
    onEditNote: (AyahNoteItem, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalMushafColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }

    val tabs = listOf(
        "اليوم والختمة",
        "الفواصل الملونة",
        "الآيات المميزة بنجمة",
        "الملاحظات"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.chromeSurface,
        contentColor = colors.chromeOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
        ) {
            Text(
                text = "أدوات التدبر والمتابعة اليومية",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = colors.inkText,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.chromeSurface,
                contentColor = colors.chromeAccent,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = colors.chromeAccent
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier.testTag("tadabbur_tab_$index"),
                        text = {
                            Text(
                                text = title,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    DailyAyahAndKhatmahTab(
                        currentPage = currentPage,
                        ayahOfTheDay = ayahOfTheDay,
                        dualDates = dualDates,
                        khatmahPlan = khatmahPlan,
                        onCreateOrUpdateKhatmah = onCreateOrUpdateKhatmah,
                        onCompleteTodayWird = onCompleteTodayWird,
                        onSyncKhatmahToCurrentPage = onSyncKhatmahToCurrentPage,
                        onUpdateKhatmahReminder = onUpdateKhatmahReminder,
                        onJumpToPage = { page ->
                            onDismiss()
                            onJumpToPage(page, null)
                        },
                        onShareAyahOfDay = onShareAyahOfDay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                1 -> {
                    ColoredBookmarksTab(
                        bookmarks = bookmarks,
                        onJumpToBookmark = { bm ->
                            onDismiss()
                            onJumpToPage(bm.pageNumber, bm.globalAyahNumber)
                        },
                        onRemoveBookmark = onRemoveBookmark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                2 -> {
                    StarredAyahsTab(
                        starredAyahs = starredAyahs,
                        onJumpToAyah = { item ->
                            onDismiss()
                            onJumpToPage(item.pageNumber, item.globalAyahNumber)
                        },
                        onRemoveStarred = onRemoveStarred,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                else -> {
                    NotesTab(
                        notes = ayahNotes,
                        onJumpToNote = { note ->
                            onDismiss()
                            onJumpToPage(note.pageNumber, note.globalAyahNumber)
                        },
                        onEditNote = onEditNote,
                        onDeleteNote = onDeleteNote,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyAyahAndKhatmahTab(
    currentPage: Int,
    ayahOfTheDay: AyahOfTheDay,
    dualDates: DualDateDisplay,
    khatmahPlan: KhatmahPlan?,
    onCreateOrUpdateKhatmah: (totalDays: Int, startPage: Int) -> Unit,
    onCompleteTodayWird: () -> Unit,
    onSyncKhatmahToCurrentPage: () -> Unit,
    onUpdateKhatmahReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onJumpToPage: (Int) -> Unit,
    onShareAyahOfDay: (AyahOfTheDay, DualDateDisplay) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val context = LocalContext.current

    var editingPlan by remember(khatmahPlan == null) { mutableStateOf(khatmahPlan == null) }
    var selectedDays by remember(khatmahPlan) { mutableIntStateOf(khatmahPlan?.totalDays ?: 30) }
    var startFromCurrent by remember { mutableStateOf(false) }

    val activePlan = khatmahPlan ?: KhatmahPlan(totalDays = selectedDays)
    var reminderHour by remember(activePlan.reminderHour) { mutableIntStateOf(activePlan.reminderHour) }
    var reminderMinute by remember(activePlan.reminderMinute) { mutableIntStateOf(activePlan.reminderMinute) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateKhatmahReminder(true, reminderHour, reminderMinute)
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Ayah of the Day Card
        AyahOfTheDayCard(
            ayahOfTheDay = ayahOfTheDay,
            dualDates = dualDates,
            onJumpToPage = onJumpToPage,
            onShare = onShareAyahOfDay
        )

        // 2. Daily Khatmah Tracker Card
        Surface(
            color = colors.paperBackground,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, colors.frameSecondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .testTag("khatmah_tracker_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الختمة اليومية",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = colors.chromeAccent
                    )
                    if (khatmahPlan != null) {
                        Text(
                            text = if (editingPlan) "عرض التقدم" else "تعديل الخطة",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.chromeAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { editingPlan = !editingPlan }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("toggle_edit_khatmah_button")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (khatmahPlan != null && !editingPlan) {
                    // Progress Bar + Percentage
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نسبة الإنجاز: ${ArabicTextUtils.toArabicDigits(khatmahPlan.progressPercent)}٪",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.inkText
                        )
                        Text(
                            text = "${ArabicTextUtils.toArabicDigits(khatmahPlan.completedPages)} / ${ArabicTextUtils.toArabicDigits(khatmahPlan.totalTargetPages)} صفحة",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp,
                            color = colors.secondaryInk
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { khatmahPlan.progressFraction },
                        color = colors.chromeAccent,
                        trackColor = colors.frameSecondary.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = colors.frameAccentFill,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "الورد اليومي المطلوب: ${ArabicTextUtils.toArabicDigits(khatmahPlan.dailyPagesTarget)} صفحة يومياً (خطة ${ArabicTextUtils.toArabicDigits(khatmahPlan.totalDays)} يوماً)",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.chromeAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (khatmahPlan.completedPages >= khatmahPlan.totalTargetPages) {
                                    "تقبّل الله طاعتك! أتممت الختمة المباركة."
                                } else {
                                    "وردك الحالي: من صفحة ${ArabicTextUtils.toArabicDigits(khatmahPlan.nextWirdStartPage)} إلى صفحة ${ArabicTextUtils.toArabicDigits(khatmahPlan.nextWirdEndPage)}"
                                },
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp,
                                color = colors.inkText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCompleteTodayWird,
                            enabled = khatmahPlan.completedPages < khatmahPlan.totalTargetPages,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("complete_wird_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إتمام ورد اليوم", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onJumpToPage(khatmahPlan.nextWirdStartPage) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "ابدأ ص ${ArabicTextUtils.toArabicDigits(khatmahPlan.nextWirdStartPage)}",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedButton(
                        onClick = onSyncKhatmahToCurrentPage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sync_khatmah_page_button")
                    ) {
                        Text(
                            text = "مزامنة التقدم مع صفحتي الحالية (${ArabicTextUtils.toArabicDigits(currentPage)})",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    // Create / Configure Khatmah Duration Plan
                    Text(
                        text = "اختر مدة الختم المناسبة لك:",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.inkText
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val presets = listOf(7, 15, 30, 60)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { days ->
                            val isSelected = selectedDays == days
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) colors.chromeAccent else colors.frameAccentFill
                                    )
                                    .clickable { selectedDays = days }
                                    .padding(vertical = 10.dp)
                                    .testTag("khatmah_preset_$days")
                            ) {
                                Text(
                                    text = "${ArabicTextUtils.toArabicDigits(days)} يوماً",
                                    fontFamily = CairoUiFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isSelected) colors.paperBackground else colors.inkText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Custom Days Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تحديد مخصص للأيام:",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 13.sp,
                            color = colors.secondaryInk
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (selectedDays > 1) selectedDays-- },
                                modifier = Modifier.testTag("khatmah_days_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "تقليل الأيام")
                            }
                            Text(
                                text = "${ArabicTextUtils.toArabicDigits(selectedDays)} يوماً",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = colors.chromeAccent
                            )
                            IconButton(
                                onClick = { if (selectedDays < 365) selectedDays++ },
                                modifier = Modifier.testTag("khatmah_days_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة الأيام")
                            }
                        }
                    }

                    // Start page choice
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val fromStartSelected = !startFromCurrent
                        Surface(
                            color = if (fromStartSelected) colors.chromeAccent.copy(alpha = 0.14f) else colors.frameAccentFill,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (fromStartSelected) 1.5.dp else 1.dp,
                                    color = if (fromStartSelected) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { startFromCurrent = false }
                        ) {
                            Text(
                                text = "من البداية (ص ١)",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = if (fromStartSelected) colors.chromeAccent else colors.inkText,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                            )
                        }
                        Surface(
                            color = if (startFromCurrent) colors.chromeAccent.copy(alpha = 0.14f) else colors.frameAccentFill,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (startFromCurrent) 1.5.dp else 1.dp,
                                    color = if (startFromCurrent) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { startFromCurrent = true }
                        ) {
                            Text(
                                text = "من صفحتي (${ArabicTextUtils.toArabicDigits(currentPage)})",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = if (startFromCurrent) colors.chromeAccent else colors.inkText,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val previewStart = if (startFromCurrent) currentPage else 1
                    val previewTarget = (QuranMetadataCatalog.TOTAL_PAGES - previewStart + 1).coerceAtLeast(1)
                    val previewDaily = ((previewTarget + selectedDays - 1) / selectedDays).coerceAtLeast(1)

                    Text(
                        text = "الورد المحسوب: ${ArabicTextUtils.toArabicDigits(previewDaily)} صفحات يومياً (إجمالي ${ArabicTextUtils.toArabicDigits(previewTarget)} صفحة)",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.chromeAccent
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            onCreateOrUpdateKhatmah(selectedDays, previewStart)
                            editingPlan = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_khatmah_plan_button")
                    ) {
                        Text("بدء خطة الختمة", fontFamily = CairoUiFontFamily, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.frameSecondary.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(10.dp))

                // Daily Reminder Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = colors.chromeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "تذكير يومي بالورد",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = colors.inkText
                            )
                            Text(
                                text = "الساعة ${formatArabicTime(reminderHour, reminderMinute)}",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 11.sp,
                                color = colors.secondaryInk
                            )
                        }
                    }

                    Switch(
                        checked = activePlan.reminderEnabled,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    return@Switch
                                }
                            }
                            onUpdateKhatmahReminder(wantEnabled, reminderHour, reminderMinute)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.chromeAccent),
                        modifier = Modifier.testTag("khatmah_reminder_switch")
                    )
                }

                // Quick reminder time adjustments
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "الفجر ٥:٠٠" to (5 to 0),
                        "الظهر ١:٠٠" to (13 to 0),
                        "المغرب ٦:٣٠" to (18 to 30),
                        "المساء ٨:٠٠" to (20 to 0),
                        "الليل ١٠:٠٠" to (22 to 0)
                    ).forEach { (label, hm) ->
                        val isMatch = reminderHour == hm.first && reminderMinute == hm.second
                        Surface(
                            color = if (isMatch) colors.chromeAccent.copy(alpha = 0.16f) else colors.frameAccentFill,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable {
                                reminderHour = hm.first
                                reminderMinute = hm.second
                                if (activePlan.reminderEnabled) {
                                    onUpdateKhatmahReminder(true, hm.first, hm.second)
                                }
                            }
                        ) {
                            Text(
                                text = label,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 11.sp,
                                fontWeight = if (isMatch) FontWeight.Bold else FontWeight.Normal,
                                color = if (isMatch) colors.chromeAccent else colors.inkText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatArabicTime(hour24: Int, minute: Int): String {
    val period = if (hour24 < 12) "ص" else "م"
    val h12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val minStr = String.format(Locale.US, "%02d", minute)
    return "${ArabicTextUtils.toArabicDigits(h12)}:${minStr.map { ch ->
        if (ch.isDigit()) ArabicTextUtils.toArabicDigits(ch.digitToInt()) else ch.toString()
    }.joinToString("")} $period"
}

@Composable
private fun ColoredBookmarksTab(
    bookmarks: List<BookmarkItem>,
    onJumpToBookmark: (BookmarkItem) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    var filterColor by remember { mutableStateOf<BookmarkColor?>(null) }

    val filtered = remember(bookmarks, filterColor) {
        if (filterColor == null) bookmarks else bookmarks.filter { it.color == filterColor }
    }

    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Color filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (filterColor == null) colors.chromeAccent else colors.frameAccentFill,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .clickable { filterColor = null }
                    .testTag("bookmark_filter_ALL")
            ) {
                Text(
                    text = "الكل (${ArabicTextUtils.toArabicDigits(bookmarks.size)})",
                    fontFamily = CairoUiFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (filterColor == null) colors.paperBackground else colors.inkText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            BookmarkColor.entries.forEach { bColor ->
                val count = bookmarks.count { it.color == bColor }
                val selected = filterColor == bColor
                Surface(
                    color = if (selected) bColor.colorHex else colors.paperBackground,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .border(1.dp, bColor.colorHex, RoundedCornerShape(16.dp))
                        .clickable { filterColor = bColor }
                        .testTag("bookmark_filter_${bColor.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else bColor.colorHex)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${bColor.arabicLabel} (${ArabicTextUtils.toArabicDigits(count)})",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else colors.inkText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد فواصل مرجعية في هذا التصنيف بعد. اضغط مطوّلاً على أي آية لإضافة فاصل ملون.",
                    fontFamily = CairoUiFontFamily,
                    fontSize = 13.sp,
                    color = colors.secondaryInk,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.globalAyahNumber }) { bm ->
                    Surface(
                        color = colors.paperBackground,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, bm.color.colorHex.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .clickable { onJumpToBookmark(bm) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = bm.color.arabicLabel,
                                tint = bm.color.colorHex,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سورة ${bm.surahName} • آية ${ArabicTextUtils.toArabicDigits(bm.ayahNumber)} • ص ${ArabicTextUtils.toArabicDigits(bm.pageNumber)}",
                                    fontFamily = CairoUiFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = bm.color.colorHex
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bm.ayahPreview,
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = 16.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.inkText
                                )
                            }
                            IconButton(onClick = { onRemoveBookmark(bm.globalAyahNumber) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "حذف الفاصل",
                                    tint = colors.secondaryInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StarredAyahsTab(
    starredAyahs: List<StarredAyahItem>,
    onJumpToAyah: (StarredAyahItem) -> Unit,
    onRemoveStarred: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current

    if (starredAyahs.isEmpty()) {
        Box(
            modifier = modifier.padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "لا توجد آيات مميزة بنجمة بعد. اضغط مطوّلاً على أي آية واضغط على النجمة لإضافتها للمفضلة.",
                fontFamily = CairoUiFontFamily,
                fontSize = 13.sp,
                color = colors.secondaryInk,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(starredAyahs, key = { it.globalAyahNumber }) { item ->
                Surface(
                    color = colors.paperBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.frameSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable { onJumpToAyah(item) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "آية مميزة بنجمة",
                            tint = Color(0xFFD4A017),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "سورة ${item.surahName} • آية ${ArabicTextUtils.toArabicDigits(item.ayahNumber)} • ص ${ArabicTextUtils.toArabicDigits(item.pageNumber)}",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.chromeAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.ayahPreview,
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.inkText
                            )
                        }
                        IconButton(onClick = { onRemoveStarred(item.globalAyahNumber) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "إزالة من المفضلة",
                                tint = colors.secondaryInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesTab(
    notes: List<AyahNoteItem>,
    onJumpToNote: (AyahNoteItem) -> Unit,
    onEditNote: (AyahNoteItem, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    var editingNoteItem by remember { mutableStateOf<AyahNoteItem?>(null) }
    var draftText by remember { mutableStateOf("") }

    if (notes.isEmpty()) {
        Box(
            modifier = modifier.padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "لا توجد ملاحظات شخصية بعد. اضغط مطوّلاً على أي آية لإضافة تدبرك وملاحظاتك.",
                fontFamily = CairoUiFontFamily,
                fontSize = 13.sp,
                color = colors.secondaryInk,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(notes, key = { it.globalAyahNumber }) { note ->
                Surface(
                    color = colors.paperBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.frameSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable { onJumpToNote(note) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سورة ${note.surahName} • آية ${ArabicTextUtils.toArabicDigits(note.ayahNumber)} • ص ${ArabicTextUtils.toArabicDigits(note.pageNumber)}",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.chromeAccent
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        editingNoteItem = note
                                        draftText = note.noteText
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "تعديل الملاحظة",
                                        tint = colors.chromeAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteNote(note.globalAyahNumber) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "حذف الملاحظة",
                                        tint = colors.secondaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = note.ayahPreview,
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = 15.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.inkText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            color = colors.frameAccentFill,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = note.noteText,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 21.sp,
                                color = colors.inkText,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    editingNoteItem?.let { item ->
        AlertDialog(
            onDismissRequest = { editingNoteItem = null },
            title = {
                Text(
                    text = "تعديل الملاحظة",
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditNote(item, draftText)
                        editingNoteItem = null
                    }
                ) {
                    Text("حفظ", fontFamily = CairoUiFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteItem = null }) {
                    Text("إلغاء", fontFamily = CairoUiFontFamily)
                }
            }
        )
    }
}
