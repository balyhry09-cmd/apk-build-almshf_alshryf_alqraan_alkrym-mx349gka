package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.share.ShareCardBitmapRenderer
import com.example.share.ShareCardTemplate
import com.example.share.ShareCardTemplateCatalog
import com.example.share.ShareOrnamentStyle
import com.example.share.ShareTarget
import com.example.share.ShareTextFormatter
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalShareSheet(
    target: ShareTarget,
    resolvedTafsirText: String?,
    isTafsirLoading: Boolean,
    onRequestTafsir: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalMushafColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedModeTab by remember { mutableIntStateOf(0) } // 0 = Text, 1 = Image Card, 2 = Saved Cards
    var includeTafsirInText by remember(target) { mutableStateOf(false) }
    var includeTafsirInImage by remember(target) { mutableStateOf(false) }
    var selectedTemplateIndex by remember { mutableIntStateOf(0) }
    var isExportingImage by remember { mutableStateOf(false) }
    var pendingSafBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedCards by remember {
        mutableStateOf(ShareCardBitmapRenderer.listSavedAppCards(context))
    }

    val selectedTemplate = ShareCardTemplateCatalog.templates[
        selectedTemplateIndex.coerceIn(0, ShareCardTemplateCatalog.templates.lastIndex)
    ]

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val bmp = pendingSafBitmap
        pendingSafBitmap = null
        if (uri != null && bmp != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    ShareCardBitmapRenderer.writeBitmapToSafUri(context, uri, bmp)
                }
                if (res.isSuccess) {
                    onShowMessage("تم حفظ الصورة في المعرض بنجاح")
                } else {
                    onShowMessage("تعذر حفظ الصورة، حاول مرة أخرى")
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.chromeSurface,
        contentColor = colors.chromeOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(if (isLandscape) 0.94f else 0.90f)
        ) {
            // Top Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.share_sheet_title),
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.inkText
                    )
                    Text(
                        text = "${target.titleArabic} • ${target.subtitleArabic}",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 12.sp,
                        color = colors.secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_share_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق",
                        tint = colors.secondaryInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Choice Tabs: Formatted Text vs Designed Image Card
            TabRow(
                selectedTabIndex = selectedModeTab,
                containerColor = colors.chromeSurface,
                contentColor = colors.chromeAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedModeTab]),
                        color = colors.chromeAccent
                    )
                }
            ) {
                Tab(
                    selected = selectedModeTab == 0,
                    onClick = { selectedModeTab = 0 },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_mode_text_tab"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.share_as_text),
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedModeTab == 1,
                    onClick = { selectedModeTab = 1 },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_mode_image_tab"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Image,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.share_as_image),
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedModeTab == 2,
                    onClick = {
                        savedCards = ShareCardBitmapRenderer.listSavedAppCards(context)
                        selectedModeTab = 2
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_mode_saved_cards_tab"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "بطاقاتي (${savedCards.size})",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                )
            }

            if (selectedModeTab == 0) {
                // Mode 1: Formatted Text Mode
                FormattedTextShareTab(
                    target = target,
                    includeTafsir = includeTafsirInText,
                    resolvedTafsirText = resolvedTafsirText,
                    isTafsirLoading = isTafsirLoading,
                    onToggleIncludeTafsir = { enabled ->
                        includeTafsirInText = enabled
                        if (enabled && target.supportsMuyassarFetch && resolvedTafsirText.isNullOrBlank()) {
                            onRequestTafsir()
                        }
                    },
                    onCopyText = { formatted ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Quran Share", formatted))
                        onShowMessage("تم نسخ النص المنسق بنجاح")
                    },
                    onShareText = { formatted ->
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, formatted)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "مشاركة النص القرآني"))
                        }.onFailure {
                            onShowMessage("تعذر فتح نافذة المشاركة")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else if (selectedModeTab == 1) {
                // Mode 2: Designed Image Card Studio (10 Visual Templates)
                val onSaveToAppCards: () -> Unit = {
                    if (!isExportingImage) {
                        isExportingImage = true
                        scope.launch {
                            val res = withContext(Dispatchers.Default) {
                                val bitmap = ShareCardBitmapRenderer.renderCardBitmap(
                                    context = context,
                                    target = target,
                                    template = selectedTemplate,
                                    includeTafsir = includeTafsirInImage,
                                    tafsirText = resolvedTafsirText
                                )
                                ShareCardBitmapRenderer.saveCardToAppGallery(
                                    context = context,
                                    bitmap = bitmap,
                                    title = target.titleArabic,
                                    subtitle = target.subtitleArabic,
                                    templateName = selectedTemplate.arabicName
                                )
                            }
                            isExportingImage = false
                            res.onSuccess {
                                savedCards = ShareCardBitmapRenderer.listSavedAppCards(context)
                                onShowMessage("تم حفظ البطاقة في «بطاقاتي المحفوظة» ✓")
                            }.onFailure {
                                onShowMessage("تعذر حفظ البطاقة داخل التطبيق")
                            }
                        }
                    }
                }

                val onSaveToGallery: () -> Unit = {
                    if (!isExportingImage) {
                        isExportingImage = true
                        scope.launch {
                            val bitmap = withContext(Dispatchers.Default) {
                                ShareCardBitmapRenderer.renderCardBitmap(
                                    context = context,
                                    target = target,
                                    template = selectedTemplate,
                                    includeTafsir = includeTafsirInImage,
                                    tafsirText = resolvedTafsirText
                                )
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                val result = withContext(Dispatchers.IO) {
                                    ShareCardBitmapRenderer.saveBitmapToGalleryApi29Plus(context, bitmap)
                                }
                                isExportingImage = false
                                if (result.isSuccess) {
                                    onShowMessage("تم حفظ الصورة في الاستوديو بنجاح")
                                } else {
                                    onShowMessage("تعذر حفظ الصورة في الاستوديو")
                                }
                            } else {
                                isExportingImage = false
                                pendingSafBitmap = bitmap
                                createDocumentLauncher.launch("Mushaf_Share_${System.currentTimeMillis()}.png")
                            }
                        }
                    }
                }

                val onShareImage: () -> Unit = {
                    if (!isExportingImage) {
                        isExportingImage = true
                        scope.launch {
                            val shareResult = withContext(Dispatchers.Default) {
                                runCatching {
                                    val bitmap = ShareCardBitmapRenderer.renderCardBitmap(
                                        context = context,
                                        target = target,
                                        template = selectedTemplate,
                                        includeTafsir = includeTafsirInImage,
                                        tafsirText = resolvedTafsirText
                                    )
                                    ShareCardBitmapRenderer.saveBitmapToCacheForSharing(context, bitmap)
                                }
                            }
                            isExportingImage = false
                            shareResult.onSuccess { uri ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "${target.titleArabic} • ${target.subtitleArabic}"
                                    )
                                    clipData = ClipData.newUri(context.contentResolver, "mushaf_card", uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة البطاقة القرآنية"))
                                }.onFailure {
                                    onShowMessage("تعذر فتح نافذة مشاركة الصورة")
                                }
                            }.onFailure {
                                onShowMessage("تعذر تجهيز الصورة للمشاركة")
                            }
                        }
                    }
                }

                DesignedImageShareTab(
                    target = target,
                    templates = ShareCardTemplateCatalog.templates,
                    selectedTemplateIndex = selectedTemplateIndex,
                    includeTafsir = includeTafsirInImage,
                    resolvedTafsirText = resolvedTafsirText,
                    isTafsirLoading = isTafsirLoading,
                    isExportingImage = isExportingImage,
                    isLandscape = isLandscape,
                    onSelectTemplate = { selectedTemplateIndex = it },
                    onToggleIncludeTafsir = { enabled ->
                        includeTafsirInImage = enabled
                        if (enabled && target.supportsMuyassarFetch && resolvedTafsirText.isNullOrBlank()) {
                            onRequestTafsir()
                        }
                    },
                    onSaveToAppCards = onSaveToAppCards,
                    onSaveToGallery = onSaveToGallery,
                    onShareImage = onShareImage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                // Mode 3: In-App Saved Cards Gallery ("بطاقاتي المحفوظة")
                SavedCardsGalleryTab(
                    savedCards = savedCards,
                    onShareCard = { entry ->
                        scope.launch {
                            val uriResult = withContext(Dispatchers.IO) {
                                runCatching { ShareCardBitmapRenderer.getShareUriForSavedCard(context, entry) }
                            }
                            uriResult.onSuccess { uri ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/jpeg"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_TEXT, "${entry.title} • ${entry.subtitle}")
                                    clipData = ClipData.newUri(context.contentResolver, "mushaf_saved_card", uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة البطاقة المحفوظة"))
                                }.onFailure {
                                    onShowMessage("تعذر فتح نافذة المشاركة")
                                }
                            }.onFailure {
                                onShowMessage("تعذر تجهيز البطاقة للمشاركة")
                            }
                        }
                    },
                    onDeleteCard = { entry ->
                        ShareCardBitmapRenderer.deleteSavedAppCard(context, entry.id)
                        savedCards = ShareCardBitmapRenderer.listSavedAppCards(context)
                        onShowMessage("تم حذف البطاقة من بطاقاتي")
                    },
                    onGoCreate = { selectedModeTab = 1 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FormattedTextShareTab(
    target: ShareTarget,
    includeTafsir: Boolean,
    resolvedTafsirText: String?,
    isTafsirLoading: Boolean,
    onToggleIncludeTafsir: (Boolean) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val formattedText = remember(target, includeTafsir, resolvedTafsirText) {
        ShareTextFormatter.formatText(target, includeTafsir, resolvedTafsirText)
    }

    val toggleLabel = when (target) {
        is ShareTarget.SurahInfo -> "إرفاق فضل السورة ومقصدها"
        else -> stringResource(R.string.include_tafsir_label)
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tafsir attachment toggle
        Surface(
            color = colors.paperBackground,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.frameSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toggleLabel,
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.inkText
                    )
                    Text(
                        text = if (isTafsirLoading) "جاري جلب التفسير الميسر…" else "إضافة الشرح أسفل النص المنسق",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 11.sp,
                        color = colors.secondaryInk
                    )
                }
                if (isTafsirLoading && includeTafsir) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 6.dp),
                        strokeWidth = 2.dp,
                        color = colors.chromeAccent
                    )
                }
                Switch(
                    checked = includeTafsir,
                    onCheckedChange = onToggleIncludeTafsir,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.chromeAccent),
                    modifier = Modifier.testTag("text_share_tafsir_toggle")
                )
            }
        }

        // Formatted text live preview
        Surface(
            color = colors.paperBackground,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, colors.frameSecondary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("formatted_text_share_preview")
        ) {
            Text(
                text = formattedText,
                fontFamily = AmiriClassicalFontFamily,
                fontSize = 18.sp,
                lineHeight = 32.sp,
                color = colors.inkText,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }

        // Copy & Share Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onCopyText(formattedText) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("share_sheet_copy_text_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "نسخ النص",
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            Button(
                onClick = { onShareText(formattedText) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("share_sheet_send_text_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "مشاركة النص",
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DesignedImageShareTab(
    target: ShareTarget,
    templates: List<ShareCardTemplate>,
    selectedTemplateIndex: Int,
    includeTafsir: Boolean,
    resolvedTafsirText: String?,
    isTafsirLoading: Boolean,
    isExportingImage: Boolean,
    isLandscape: Boolean,
    onSelectTemplate: (Int) -> Unit,
    onToggleIncludeTafsir: (Boolean) -> Unit,
    onSaveToAppCards: () -> Unit,
    onSaveToGallery: () -> Unit,
    onShareImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val selectedTemplate = templates[selectedTemplateIndex.coerceIn(0, templates.lastIndex)]
    val effectiveTafsir = if (includeTafsir) {
        resolvedTafsirText?.takeIf { it.isNotBlank() } ?: target.defaultTafsirOrNote
    } else {
        null
    }

    val controlsBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Toggle for showing Al-Tafsir Al-Muyassar inside the image
            Surface(
                color = colors.paperBackground,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.frameSecondary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (target is ShareTarget.SurahInfo) {
                                "إظهار فضل السورة داخل الصورة"
                            } else {
                                "إظهار التفسير الميسر داخل الصورة"
                            },
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.inkText
                        )
                        if (isTafsirLoading && includeTafsir) {
                            Text(
                                text = "جاري جلب التفسير الميسر…",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 11.sp,
                                color = colors.chromeAccent
                            )
                        }
                    }
                    Switch(
                        checked = includeTafsir,
                        onCheckedChange = onToggleIncludeTafsir,
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.chromeAccent),
                        modifier = Modifier.testTag("image_share_tafsir_toggle")
                    )
                }
            }

            // 10 Ready-to-use Visual Templates Picker
            Text(
                text = "اختر التصميم (${templates.size} قوالب جاهزة)",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.inkText
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(templates, key = { _, item -> item.id }) { index, template ->
                    val isSelected = index == selectedTemplateIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(min = 82.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTemplate(index) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("share_template_${template.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp, 54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(listOf(template.bgStart, template.bgEnd))
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) colors.chromeAccent else template.borderColor,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            IslamicStarIcon(
                                tintPrimary = template.accentColor,
                                tintSecondary = template.borderColor,
                                modifier = Modifier.size(20.dp)
                            )
                            if (isSelected) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(colors.chromeAccent)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = template.arabicName,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.chromeAccent else colors.secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Save in App Cards ("حفظ في بطاقاتي")
            OutlinedButton(
                onClick = onSaveToAppCards,
                enabled = !isExportingImage,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_card_app_gallery_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "حفظ في بطاقاتي",
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            // Save to Gallery & Share High-Res Image Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSaveToGallery,
                    enabled = !isExportingImage,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_card_gallery_button")
                ) {
                    if (isExportingImage) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.save_to_gallery),
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 19.sp
                        )
                    }
                }

                Button(
                    onClick = onShareImage,
                    enabled = !isExportingImage,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("share_card_image_button")
                ) {
                    if (isExportingImage) {
                        CircularProgressIndicator(
                            color = colors.paperBackground,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.share_image_action),
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }
    }

    if (isLandscape) {
        // Side-by-side layout on Landscape phones & tablets
        Row(
            modifier = modifier
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                DesignedShareCardPreview(
                    target = target,
                    template = selectedTemplate,
                    effectiveTafsirText = effectiveTafsir,
                    isTafsirLoading = isTafsirLoading && includeTafsir
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                controlsBlock()
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    } else {
        // Clean mobile-first vertical layout on Portrait
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DesignedShareCardPreview(
                target = target,
                template = selectedTemplate,
                effectiveTafsirText = effectiveTafsir,
                isTafsirLoading = isTafsirLoading && includeTafsir
            )
            controlsBlock()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DesignedShareCardPreview(
    target: ShareTarget,
    template: ShareCardTemplate,
    effectiveTafsirText: String?,
    isTafsirLoading: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(template.bgStart, template.bgEnd)))
            .testTag("designed_share_card_preview")
    ) {
        // Ornate Islamic border, subtle geometric lattice & corner stars
        Canvas(modifier = Modifier.matchParentSize()) {
            drawShareCardLattice(template.borderColor.copy(alpha = 0.09f))
            drawShareCardFrame(template)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IslamicStarIcon(
                tintPrimary = template.accentColor,
                tintSecondary = template.borderColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (target is ShareTarget.AyahOfDay) "آيَةُ اليَوْم" else "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                fontFamily = AmiriClassicalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = template.accentColor,
                textAlign = TextAlign.Center
            )

            target.secondaryHeaderLine?.let { infoLine ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = infoLine,
                    fontFamily = CairoUiFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    color = template.secondaryTextColor,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = target.primaryArabicText,
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = if (target is ShareTarget.SurahInfo) AmiriClassicalFontFamily else AmiriQuranFontFamily,
                    fontSize = when {
                        target is ShareTarget.SurahInfo -> 24.sp
                        target.primaryArabicText.length > 200 -> 17.sp
                        else -> 20.sp
                    },
                    lineHeight = when {
                        target is ShareTarget.SurahInfo -> 34.sp
                        target.primaryArabicText.length > 200 -> 31.sp
                        else -> 36.sp
                    },
                    color = template.primaryTextColor,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (isTafsirLoading) {
                Spacer(modifier = Modifier.height(12.dp))
                CircularProgressIndicator(
                    color = template.accentColor,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else if (!effectiveTafsirText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = template.accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, template.borderColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (target is ShareTarget.SurahInfo) "فضل السورة ومقصدها" else "التفسير الميسر",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = template.accentColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = effectiveTafsirText.trim(),
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            color = template.secondaryTextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(
                color = template.borderColor.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${target.titleArabic}  •  ${target.subtitleArabic}",
                fontFamily = AmiriClassicalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = template.accentColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = "تطبيق المصحف الشريف",
                fontFamily = CairoUiFontFamily,
                fontSize = 10.sp,
                color = template.secondaryTextColor.copy(alpha = 0.78f)
            )
        }
    }
}

private fun DrawScope.drawShareCardLattice(color: Color) {
    val step = 36.dp.toPx()
    val half = 8.dp.toPx()
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            val diamond = Path().apply {
                moveTo(x, y - half)
                lineTo(x + half, y)
                lineTo(x, y + half)
                lineTo(x - half, y)
                close()
            }
            drawPath(diamond, color = color, style = Stroke(width = 1.dp.toPx()))
            x += step
        }
        y += step
    }
}

private fun DrawScope.drawShareCardFrame(template: ShareCardTemplate) {
    val outer = 10.dp.toPx()
    val inner = 16.dp.toPx()
    drawRoundRect(
        color = template.borderColor,
        topLeft = Offset(outer, outer),
        size = Size(size.width - outer * 2, size.height - outer * 2),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )
    drawRoundRect(
        color = template.borderColor.copy(alpha = 0.55f),
        topLeft = Offset(inner, inner),
        size = Size(size.width - inner * 2, size.height - inner * 2),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )
    if (template.ornamentStyle == ShareOrnamentStyle.ANDALUSIAN_ARCH ||
        template.ornamentStyle == ShareOrnamentStyle.CALLIGRAPHY_CREST
    ) {
        val arch = Path().apply {
            moveTo(size.width * 0.16f, 28.dp.toPx())
            quadraticTo(size.width / 2f, 10.dp.toPx(), size.width * 0.84f, 28.dp.toPx())
        }
        drawPath(arch, color = template.borderColor.copy(alpha = 0.5f), style = Stroke(width = 1.dp.toPx()))
    }
    val offset = 22.dp.toPx()
    val corners = listOf(
        Offset(offset, offset),
        Offset(size.width - offset, offset),
        Offset(offset, size.height - offset),
        Offset(size.width - offset, size.height - offset)
    )
    corners.forEach { center ->
        val path = Path()
        for (i in 0 until 16) {
            val angle = Math.toRadians((i * 22.5) - 90.0)
            val r = if (i % 2 == 0) 5.dp.toPx() else 2.2.dp.toPx()
            val px = center.x + (r * cos(angle)).toFloat()
            val py = center.y + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(path, color = template.accentColor.copy(alpha = 0.75f))
    }
}
