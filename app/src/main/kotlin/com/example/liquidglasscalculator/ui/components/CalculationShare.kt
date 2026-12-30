package com.example.liquidglasscalculator.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.liquidglasscalculator.ui.sheets.ExpressiveOverlaySheet
import com.example.liquidglasscalculator.ui.theme.CalculatorPalette
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import java.io.File
import java.io.FileOutputStream

@Immutable
data class ShareableCalculation(
  val expression: String,
  val result: String,
  val badge: String = "CALIX"
)

fun formatCalculationShareText(calc: ShareableCalculation): String =
  if (calc.expression.isNotBlank() && calc.expression != calc.result) {
    "${calc.expression}\n= ${calc.result}\n\n— Shared from CALIX"
  } else {
    "${calc.result}\n\n— Shared from CALIX"
  }

fun renderCalculationCardBitmap(
  calc: ShareableCalculation,
  palette: CalculatorPalette
): Bitmap {
  val w = 1080
  val h = 680
  val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(bmp)

  // 1. Background canvas matching active theme
  val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = palette.background.toArgb()
  }
  canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

  // Subtle theme aura
  val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    shader = RadialGradient(
      w * 0.85f,
      h * 0.16f,
      w * 0.65f,
      palette.accent.copy(alpha = if (palette.isDark) 0.22f else 0.14f).toArgb(),
      android.graphics.Color.TRANSPARENT,
      Shader.TileMode.CLAMP
    )
  }
  canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), auraPaint)

  val aura2Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    shader = RadialGradient(
      w * 0.14f,
      h * 0.88f,
      w * 0.55f,
      palette.accentSecondary.copy(alpha = if (palette.isDark) 0.16f else 0.10f).toArgb(),
      android.graphics.Color.TRANSPARENT,
      Shader.TileMode.CLAMP
    )
  }
  canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), aura2Paint)

  // 2. Main frosted / tonal card
  val cardRect = RectF(64f, 64f, w - 64f, h - 64f)
  val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    shader = LinearGradient(
      cardRect.left,
      cardRect.top,
      cardRect.right,
      cardRect.bottom,
      palette.sheetSurface.toArgb(),
      palette.sheetBackground.toArgb(),
      Shader.TileMode.CLAMP
    )
  }
  canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

  val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = 3f
    color = palette.divider.toArgb()
  }
  canvas.drawRoundRect(cardRect, 48f, 48f, borderPaint)

  // 3. Monochrome CALIX mark + title + badge
  val inkPrimary = palette.textPrimary.toArgb()
  val inkSecondary = palette.textSecondary.toArgb()
  val inkMuted = palette.textMuted.toArgb()
  val accentArgb = palette.accent.toArgb()

  val markLeft = 114f
  val markTop = 112f
  val markSize = 54f
  val markStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = 4f
    strokeCap = Paint.Cap.ROUND
    color = inkPrimary
  }
  canvas.drawRoundRect(
    RectF(markLeft, markTop, markLeft + markSize, markTop + markSize),
    14f,
    14f,
    markStroke
  )
  val markFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = accentArgb
  }
  canvas.drawRoundRect(
    RectF(markLeft + markSize * 0.54f, markTop + markSize * 0.54f, markLeft + markSize - 7f, markTop + markSize - 7f),
    7f,
    7f,
    markFill
  )
  // Tiny '+' top-left inside mark
  val pCx = markLeft + markSize * 0.29f
  val pCy = markTop + markSize * 0.29f
  canvas.drawLine(pCx - 6f, pCy, pCx + 6f, pCy, markStroke)
  canvas.drawLine(pCx, pCy - 6f, pCx, pCy + 6f, markStroke)

  val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = inkPrimary
    textSize = 34f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    letterSpacing = 0.14f
  }
  canvas.drawText("CALIX", markLeft + markSize + 20f, markTop + 39f, brandPaint)

  // Badge pill on top-right
  val badgeText = calc.badge.ifBlank { "CALIX" }
  val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = accentArgb
    textSize = 24f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val badgeW = badgeTextPaint.measureText(badgeText) + 44f
  val badgeRect = RectF(w - 114f - badgeW, markTop + 6f, w - 114f, markTop + 48f)
  val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = palette.accentSoft.toArgb()
  }
  canvas.drawRoundRect(badgeRect, 22f, 22f, badgeBgPaint)
  canvas.drawText(badgeText, badgeRect.left + 22f, badgeRect.bottom - 13f, badgeTextPaint)

  // 4. Expression (StaticLayout centered/right-aligned nicely)
  val contentWidth = (w - 228f).toInt()
  val exprStr = calc.expression.ifBlank { "Result" }
  val exprPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
    color = inkSecondary
    textSize = if (exprStr.length > 34) 34f else 42f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
  }
  val exprLayout = StaticLayout.Builder.obtain(exprStr, 0, exprStr.length, exprPaint, contentWidth)
    .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
    .setMaxLines(2)
    .build()
  canvas.save()
  val exprY = 232f
  canvas.translate(114f, exprY)
  exprLayout.draw(canvas)
  canvas.restore()

  // 5. Bold Result
  val resStr = "= ${calc.result}"
  val resSize = when {
    resStr.length > 18 -> 58f
    resStr.length > 12 -> 74f
    else -> 94f
  }
  val resPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
    color = inkPrimary
    textSize = resSize
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  }
  val resLayout = StaticLayout.Builder.obtain(resStr, 0, resStr.length, resPaint, contentWidth)
    .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
    .setMaxLines(2)
    .build()
  canvas.save()
  val resY = (h - 190f - resLayout.height).coerceAtLeast(exprY + exprLayout.height + 24f)
  canvas.translate(114f, resY)
  resLayout.draw(canvas)
  canvas.restore()

  // 6. Subtle bottom footer line
  val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = palette.divider.toArgb()
    strokeWidth = 2f
  }
  canvas.drawLine(114f, h - 144f, w - 114f, h - 144f, divPaint)

  val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = inkMuted
    textSize = 24f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
  }
  canvas.drawText("Precision Calculation • Shared via CALIX", 114f, h - 102f, footerPaint)

  return bmp
}

fun shareCalculationText(context: Context, calc: ShareableCalculation) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_TEXT, formatCalculationShareText(calc))
  }
  context.startActivity(Intent.createChooser(sendIntent, "Share Calculation"))
}

fun shareCalculationImage(
  context: Context,
  calc: ShareableCalculation,
  palette: CalculatorPalette
): Boolean {
  return try {
    val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
    // Keep cache compact (retain last 8 cards max)
    sharedDir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(8)?.forEach { it.delete() }

    val file = File(sharedDir, "calix_calc_${System.currentTimeMillis()}.png")
    val bitmap = renderCalculationCardBitmap(calc, palette)
    FileOutputStream(file).use { out ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "image/png"
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_TEXT, formatCalculationShareText(calc))
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share Calculation Card"))
    true
  } catch (_: Exception) {
    false
  }
}

@Composable
fun ShareCalculationSheet(
  calculation: ShareableCalculation?,
  haptics: AppHaptics,
  onToast: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val context = LocalContext.current
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current

  val previewBitmap = remember(calculation, palette) {
    calculation?.let { renderCalculationCardBitmap(it, palette).asImageBitmap() }
  }

  ExpressiveOverlaySheet(visible = calculation != null, onDismiss = onDismiss) {
    if (calculation != null) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Column {
          Text(
            text = "Share Calculation",
            fontSize = 21.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
          )
          Text(
            text = "Export as a themed card image or formatted text",
            fontSize = 12.sp,
            color = palette.textMuted
          )
        }

        if (previewBitmap != null) {
          Image(
            bitmap = previewBitmap,
            contentDescription = "Calculation share card preview",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1080f / 680f)
              .clip(RoundedCornerShape(22.dp))
              .border(1.dp, palette.divider, RoundedCornerShape(22.dp))
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ShareActionButton(
            label = "Copy",
            icon = AppIcons.Copy,
            highlighted = false,
            onClick = {
              haptics.tap()
              clipboard.setText(AnnotatedString(formatCalculationShareText(calculation)))
              onToast("Copied calculation")
              onDismiss()
            },
            modifier = Modifier.weight(1f)
          )
          ShareActionButton(
            label = "Text",
            icon = AppIcons.Share,
            highlighted = false,
            onClick = {
              haptics.operator()
              shareCalculationText(context, calculation)
              onDismiss()
            },
            modifier = Modifier.weight(1f)
          )
          ShareActionButton(
            label = "Image",
            icon = AppIcons.ImageCard,
            highlighted = true,
            onClick = {
              haptics.action()
              val ok = shareCalculationImage(context, calculation, palette)
              if (!ok) {
                onToast("Image share unavailable, sharing text")
                shareCalculationText(context, calculation)
              }
              onDismiss()
            },
            modifier = Modifier.weight(1.25f)
          )
        }
      }
    }
  }
}

@Composable
private fun ShareActionButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  highlighted: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val bg = if (highlighted) palette.accent else palette.pillTrack
  val fg = if (highlighted) palette.textOnEquals else palette.textPrimary
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(bg)
      .then(
        if (!highlighted) Modifier.border(1.dp, palette.divider, RoundedCornerShape(16.dp))
        else Modifier
      )
      .clickable(onClick = onClick)
      .padding(vertical = 13.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = fg,
      modifier = Modifier.size(16.dp)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      color = fg
    )
  }
}
