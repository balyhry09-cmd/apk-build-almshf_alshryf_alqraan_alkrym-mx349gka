package com.example.share

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

object ShareCardBitmapRenderer {

    private const val CARD_WIDTH = 1080
    private const val HORIZONTAL_PADDING = 104

    fun renderCardBitmap(
        context: Context,
        target: ShareTarget,
        template: ShareCardTemplate,
        includeTafsir: Boolean,
        tafsirText: String?
    ): Bitmap {
        val quranTypeface = ResourcesCompat.getFont(context, R.font.amiri_quran) ?: Typeface.SERIF
        val amiriTypeface = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        val cairoTypeface = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.SANS_SERIF

        val effectiveTafsir = if (includeTafsir) {
            tafsirText?.takeIf { it.isNotBlank() } ?: target.defaultTafsirOrNote
        } else {
            null
        }

        val contentWidth = CARD_WIDTH - HORIZONTAL_PADDING * 2

        val primaryLength = target.primaryArabicText.length
        val mainTextSize = when {
            target is ShareTarget.SurahInfo -> 68f
            primaryLength < 70 -> 58f
            primaryLength < 150 -> 50f
            primaryLength < 280 -> 42f
            else -> 36f
        }

        val mainTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.primaryTextColor.toArgb()
            textSize = mainTextSize
            typeface = if (target is ShareTarget.SurahInfo) amiriTypeface else quranTypeface
        }

        val mainLayout = buildRtlLayout(
            text = target.primaryArabicText,
            paint = mainTextPaint,
            width = contentWidth,
            lineSpacingMult = 1.48f
        )

        val secondaryHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.secondaryTextColor.toArgb()
            textSize = 28f
            typeface = cairoTypeface
        }
        val secondaryHeaderLayout = target.secondaryHeaderLine?.let { line ->
            buildRtlLayout(
                text = line,
                paint = secondaryHeaderPaint,
                width = contentWidth,
                lineSpacingMult = 1.35f
            )
        }

        val tafsirLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor.toArgb()
            textSize = 26f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
        }

        val tafsirTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.secondaryTextColor.toArgb()
            textSize = if ((effectiveTafsir?.length ?: 0) > 260) 27f else 30f
            typeface = cairoTypeface
        }

        val tafsirLayout = effectiveTafsir?.let { text ->
            buildRtlLayout(
                text = text.trim(),
                paint = tafsirTextPaint,
                width = contentWidth - 48,
                lineSpacingMult = 1.45f
            )
        }

        // Compute dynamic total height so nothing ever clips or overflows
        val topSectionHeight = 205
        val secondaryHeaderHeight = if (secondaryHeaderLayout != null) secondaryHeaderLayout.height + 28 else 0
        val mainTextHeight = mainLayout.height
        val tafsirBoxHeight = if (tafsirLayout != null) tafsirLayout.height + 104 else 0
        val bottomFooterHeight = 165

        val computedHeight = topSectionHeight +
            secondaryHeaderHeight +
            mainTextHeight +
            (if (tafsirLayout != null) 46 + tafsirBoxHeight else 32) +
            bottomFooterHeight

        val cardHeight = max(1080, computedHeight)

        val bitmap = Bitmap.createBitmap(CARD_WIDTH, cardHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background luxury gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f,
                CARD_WIDTH.toFloat(), cardHeight.toFloat(),
                template.bgStart.toArgb(),
                template.bgEnd.toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), cardHeight.toFloat(), bgPaint)

        // 2. Subtle Islamic geometric background lattice
        drawSubtleLattice(canvas, CARD_WIDTH.toFloat(), cardHeight.toFloat(), template.borderColor.copy(alpha = 0.10f).toArgb())

        // 3. Soft inner card glass/parchment overlay
        val cardRect = RectF(46f, 46f, CARD_WIDTH - 46f, cardHeight - 46f)
        val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.cardOverlay.toArgb()
        }
        canvas.drawRoundRect(cardRect, 34f, 34f, overlayPaint)

        // 4. Ornate frame matching selected template ornament style
        drawTemplateBorder(canvas, CARD_WIDTH.toFloat(), cardHeight.toFloat(), template)

        // 5. Top medallion / header
        drawEightPointStar(
            canvas = canvas,
            cx = CARD_WIDTH / 2f,
            cy = 108f,
            outerRadius = 26f,
            innerRadius = 11f,
            strokeColor = template.accentColor.toArgb(),
            fillColor = template.accentColor.copy(alpha = 0.22f).toArgb()
        )

        val topTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor.toArgb()
            textSize = 27f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val headerLabel = if (target is ShareTarget.AyahOfDay) "آيَةُ اليَوْم" else "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        canvas.drawText(headerLabel, CARD_WIDTH / 2f, 174f, topTagPaint)

        // Compute centered vertical cursor for body block
        val bodyBlockHeight = secondaryHeaderHeight + mainTextHeight + if (tafsirLayout != null) 44 + tafsirBoxHeight else 0
        val availableBodyStart = 200f
        val availableBodyEnd = cardHeight - 150f
        val startY = (availableBodyStart + ((availableBodyEnd - availableBodyStart - bodyBlockHeight) / 2f))
            .coerceAtLeast(availableBodyStart)

        var cursorY = startY

        if (secondaryHeaderLayout != null) {
            canvas.save()
            canvas.translate(HORIZONTAL_PADDING.toFloat(), cursorY)
            secondaryHeaderLayout.draw(canvas)
            canvas.restore()
            cursorY += secondaryHeaderLayout.height + 28f
        }

        // Main Ayah / Surah title
        canvas.save()
        canvas.translate(HORIZONTAL_PADDING.toFloat(), cursorY)
        mainLayout.draw(canvas)
        canvas.restore()
        cursorY += mainLayout.height

        // Optional Tafsir Muyassar / Surah Virtue box inside the card
        if (tafsirLayout != null) {
            cursorY += 36f
            val boxTop = cursorY
            val boxBottom = boxTop + tafsirLayout.height + 84f
            val tafsirBox = RectF(
                HORIZONTAL_PADDING.toFloat(),
                boxTop,
                (CARD_WIDTH - HORIZONTAL_PADDING).toFloat(),
                boxBottom
            )
            val tafsirBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = template.accentColor.copy(alpha = 0.11f).toArgb()
            }
            val tafsirStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = template.borderColor.copy(alpha = 0.45f).toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRoundRect(tafsirBox, 22f, 22f, tafsirBgPaint)
            canvas.drawRoundRect(tafsirBox, 22f, 22f, tafsirStrokePaint)

            val labelTitle = if (target is ShareTarget.SurahInfo) "فضل السورة ومقصدها" else "التفسير الميسر"
            val labelPaintCentered = TextPaint(tafsirLabelPaint).apply {
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(labelTitle, CARD_WIDTH / 2f, boxTop + 38f, labelPaintCentered)

            canvas.save()
            canvas.translate((HORIZONTAL_PADDING + 24).toFloat(), boxTop + 56f)
            tafsirLayout.draw(canvas)
            canvas.restore()
        }

        // 6. Bottom attribution & brand badge
        val dividerY = cardHeight - 134f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.borderColor.copy(alpha = 0.45f).toArgb()
            strokeWidth = 2f
        }
        canvas.drawLine(160f, dividerY, CARD_WIDTH - 160f, dividerY, linePaint)

        val footerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor.toArgb()
            textSize = 31f
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "${target.titleArabic}  •  ${target.subtitleArabic}",
            CARD_WIDTH / 2f,
            dividerY + 46f,
            footerTitlePaint
        )

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.secondaryTextColor.copy(alpha = 0.78f).toArgb()
            textSize = 22f
            typeface = cairoTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق المصحف الشريف", CARD_WIDTH / 2f, dividerY + 80f, brandPaint)

        return bitmap
    }

    private fun buildRtlLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        lineSpacingMult: Float
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(true)
            .build()
    }

    private fun drawSubtleLattice(canvas: Canvas, width: Float, height: Float, colorArgb: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorArgb
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val step = 120f
        var y = 60f
        while (y < height) {
            var x = 60f
            while (x < width) {
                val path = Path().apply {
                    moveTo(x, y - 24f)
                    lineTo(x + 24f, y)
                    lineTo(x, y + 24f)
                    lineTo(x - 24f, y)
                    close()
                }
                canvas.drawPath(path, paint)
                x += step
            }
            y += step
        }
    }

    private fun drawTemplateBorder(
        canvas: Canvas,
        width: Float,
        height: Float,
        template: ShareCardTemplate
    ) {
        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.borderColor.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.borderColor.copy(alpha = 0.55f).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }

        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 32f, 32f, outerPaint)
        canvas.drawRoundRect(RectF(58f, 58f, width - 58f, height - 58f), 24f, 24f, innerPaint)

        if (template.ornamentStyle == ShareOrnamentStyle.ANDALUSIAN_ARCH ||
            template.ornamentStyle == ShareOrnamentStyle.CALLIGRAPHY_CREST
        ) {
            // Subtle top arch curve
            val archPath = Path().apply {
                moveTo(140f, 96f)
                quadTo(width / 2f, 42f, width - 140f, 96f)
            }
            canvas.drawPath(archPath, innerPaint)
        }

        // Corner 8-pointed stars
        val corners = listOf(
            78f to 78f,
            (width - 78f) to 78f,
            78f to (height - 78f),
            (width - 78f) to (height - 78f)
        )
        corners.forEach { (cx, cy) ->
            drawEightPointStar(
                canvas = canvas,
                cx = cx,
                cy = cy,
                outerRadius = 15f,
                innerRadius = 7f,
                strokeColor = template.accentColor.toArgb(),
                fillColor = template.accentColor.copy(alpha = 0.25f).toArgb()
            )
        }
    }

    private fun drawEightPointStar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        outerRadius: Float,
        innerRadius: Float,
        strokeColor: Int,
        fillColor: Int
    ) {
        val path = Path()
        val totalPoints = 16
        for (i in 0 until totalPoints) {
            val angle = Math.toRadians((i * 22.5) - 90.0)
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = strokeColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
    }

    fun saveBitmapToCacheForSharing(context: Context, bitmap: Bitmap): Uri {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        // Clean stale shared cards older than 1 hour to keep cache tidy
        dir.listFiles()?.forEach { oldFile ->
            if (System.currentTimeMillis() - oldFile.lastModified() > 3_600_000L) {
                oldFile.delete()
            }
        }
        val outFile = File(dir, "mushaf_card_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    fun saveBitmapToGalleryApi29Plus(context: Context, bitmap: Bitmap): Result<String> {
        return runCatching {
            val fileName = "Mushaf_Share_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/المصحف الشريف")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("تعذر إنشاء ملف الصورة في المعرض")

            resolver.openOutputStream(uri)?.use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    error("تعذر حفظ بيانات الصورة")
                }
            } ?: error("تعذر فتح مجرى الكتابة للمعرض")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            fileName
        }
    }

    fun writeBitmapToSafUri(context: Context, uri: Uri, bitmap: Bitmap): Result<Unit> {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    error("تعذر حفظ الصورة")
                }
            } ?: error("تعذر فتح الوجهة المحددة")
        }
    }

    data class SavedShareCardEntry(
        val id: String,
        val title: String,
        val subtitle: String,
        val templateName: String,
        val createdAt: Long,
        val imageFile: File
    )

    private fun savedCardsDir(context: Context): File {
        return File(context.filesDir, "saved_cards").apply { mkdirs() }
    }

    fun saveCardToAppGallery(
        context: Context,
        bitmap: Bitmap,
        title: String,
        subtitle: String,
        templateName: String
    ): Result<SavedShareCardEntry> {
        return runCatching {
            val dir = savedCardsDir(context)
            val createdAt = System.currentTimeMillis()
            val id = "card_${createdAt}_${(1000..9999).random()}"
            val imgFile = File(dir, "$id.jpg")
            val metaFile = File(dir, "$id.json")

            FileOutputStream(imgFile).use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)) {
                    error("تعذر ضغط وحفظ البطاقة")
                }
            }

            val json = org.json.JSONObject().apply {
                put("id", id)
                put("title", title)
                put("subtitle", subtitle)
                put("templateName", templateName)
                put("createdAt", createdAt)
            }
            metaFile.writeText(json.toString(), Charsets.UTF_8)

            SavedShareCardEntry(
                id = id,
                title = title,
                subtitle = subtitle,
                templateName = templateName,
                createdAt = createdAt,
                imageFile = imgFile
            )
        }
    }

    fun listSavedAppCards(context: Context): List<SavedShareCardEntry> {
        val dir = savedCardsDir(context)
        val jsonFiles = dir.listFiles { file -> file.extension == "json" } ?: return emptyList()
        return jsonFiles.mapNotNull { metaFile ->
            runCatching {
                val obj = org.json.JSONObject(metaFile.readText(Charsets.UTF_8))
                val id = obj.optString("id").ifBlank { metaFile.nameWithoutExtension }
                val imgFile = File(dir, "$id.jpg")
                if (!imgFile.exists()) return@runCatching null
                SavedShareCardEntry(
                    id = id,
                    title = obj.optString("title", "آية كريمة"),
                    subtitle = obj.optString("subtitle", ""),
                    templateName = obj.optString("templateName", ""),
                    createdAt = obj.optLong("createdAt", metaFile.lastModified()),
                    imageFile = imgFile
                )
            }.getOrNull()
        }.sortedByDescending { it.createdAt }
    }

    fun deleteSavedAppCard(context: Context, id: String): Boolean {
        val dir = savedCardsDir(context)
        val imgDeleted = File(dir, "$id.jpg").delete()
        val metaDeleted = File(dir, "$id.json").delete()
        return imgDeleted || metaDeleted
    }

    fun getShareUriForSavedCard(context: Context, entry: SavedShareCardEntry): Uri {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val shareCopy = File(dir, "${entry.id}.jpg")
        entry.imageFile.copyTo(shareCopy, overwrite = true)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            shareCopy
        )
    }
}
