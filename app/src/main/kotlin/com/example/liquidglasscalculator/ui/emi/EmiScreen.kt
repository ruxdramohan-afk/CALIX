package com.example.liquidglasscalculator.ui.emi

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.EmiCalculator
import com.example.liquidglasscalculator.EmiResult
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt

private enum class DonutSelection {
  NONE,
  PRINCIPAL,
  INTEREST
}

private enum class EmiProMode(val label: String) {
  CALCULATOR("Calculator"),
  PREPAY("Prepay"),
  COMPARE("Compare")
}

@Composable
fun EmiScreen(
  currencySymbol: String,
  haptics: AppHaptics,
  onToast: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val context = LocalContext.current
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current

  var proMode by remember { mutableStateOf(EmiProMode.CALCULATOR) }

  // Core Loan inputs
  var loanAmountText by remember { mutableStateOf("1000000") }
  var rateText by remember { mutableStateOf("8.5") }
  var isYearsMode by remember { mutableStateOf(true) }
  var tenureText by remember { mutableStateOf("5") }
  var selectedSegment by remember { mutableStateOf(DonutSelection.NONE) }
  var showAmortization by remember { mutableStateOf(false) }
  var showMonthlySchedule by remember { mutableStateOf(false) }
  var monthlyVisibleLimit by remember { mutableIntStateOf(24) }

  // Prepayment Pro inputs
  var extraMonthlyText by remember { mutableStateOf("5000") }
  var lumpSumText by remember { mutableStateOf("100000") }
  var lumpSumMonthText by remember { mutableStateOf("1") }

  // Loan Compare inputs (Loan B)
  var loanBAmountText by remember { mutableStateOf("1000000") }
  var loanBRateText by remember { mutableStateOf("7.8") }
  var loanBTenureYearsText by remember { mutableStateOf("5") }

  val principal = loanAmountText.toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0
  val annualRate = rateText.toDoubleOrNull()?.coerceIn(0.0, 50.0) ?: 0.0
  val tenureRaw = tenureText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val tenureMonths = if (isYearsMode) {
    (tenureRaw * 12).roundToInt().coerceIn(0, 480)
  } else {
    tenureRaw.roundToInt().coerceIn(0, 480)
  }

  val result = remember(principal, annualRate, tenureMonths, showAmortization, showMonthlySchedule) {
    EmiCalculator.calculate(
      principal = principal,
      annualRatePercent = annualRate,
      tenureMonths = tenureMonths,
      includeYearlyBreakdown = showAmortization && !showMonthlySchedule,
      includeMonthlyBreakdown = showAmortization && showMonthlySchedule
    )
  }

  val glassPanelShape = remember(palette.panelCornerRadius) { RoundedCornerShape(palette.panelCornerRadius) }
  val glassPanelBrush = remember(palette.panelFillTop, palette.panelFillBottom) {
    if (palette.panelFillTop == palette.panelFillBottom) {
      SolidColor(palette.panelFillTop)
    } else {
      Brush.linearGradient(
        colors = listOf(palette.panelFillTop, palette.panelFillBottom),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
      )
    }
  }
  val glassBorderBrush = remember(palette.panelBorderTop, palette.panelBorderBottom) {
    Brush.linearGradient(
      colors = listOf(palette.panelBorderTop, palette.panelBorderBottom)
    )
  }

  val principalColor = palette.accent
  val interestColor = palette.accentSecondary

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // EMI Pro Mode Switcher: Calculator | Prepay | Compare
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(palette.pillTrack)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      EmiProMode.entries.forEach { mode ->
        val selected = proMode == mode
        val bg by animateColorAsState(
          targetValue = if (selected) palette.pillActive else Color.Transparent,
          animationSpec = AppMotion.colorTransition(),
          label = "emi_mode_bg"
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable {
              haptics.tap()
              proMode = mode
            }
            .padding(vertical = 8.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = mode.label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) palette.pillTextActive else palette.pillTextInactive
          )
        }
      }
    }

    when (proMode) {
      EmiProMode.CALCULATOR -> {
        StandardEmiContent(
          currencySymbol = currencySymbol,
          result = result,
          principal = principal,
          annualRate = annualRate,
          tenureRaw = tenureRaw,
          loanAmountText = loanAmountText,
          rateText = rateText,
          tenureText = tenureText,
          isYearsMode = isYearsMode,
          selectedSegment = selectedSegment,
          showAmortization = showAmortization,
          showMonthlySchedule = showMonthlySchedule,
          monthlyVisibleLimit = monthlyVisibleLimit,
          principalColor = principalColor,
          interestColor = interestColor,
          glassPanelShape = glassPanelShape,
          glassPanelBrush = glassPanelBrush,
          glassBorderBrush = glassBorderBrush,
          haptics = haptics,
          onSelectSegment = { selectedSegment = it },
          onLoanAmountChange = { loanAmountText = it },
          onRateChange = { rateText = it },
          onTenureChange = { tenureText = it },
          onToggleYearsMode = { yrs ->
            if (isYearsMode != yrs) {
              haptics.tap()
              val current = tenureText.toDoubleOrNull() ?: 0.0
              tenureText = if (yrs) {
                val converted = (current / 12.0).coerceAtLeast(1.0)
                if (converted % 1.0 == 0.0) converted.toInt().toString()
                else String.format(Locale.US, "%.1f", converted)
              } else {
                (current * 12.0).roundToInt().coerceAtLeast(1).toString()
              }
              isYearsMode = yrs
            }
          },
          onReset = {
            haptics.action()
            loanAmountText = "1000000"
            rateText = "8.5"
            isYearsMode = true
            tenureText = "5"
            selectedSegment = DonutSelection.NONE
            onToast("EMI reset")
          },
          onCopy = {
            if (result.isValid) {
              haptics.operator()
              clipboard.setText(AnnotatedString(EmiCalculator.buildShareText(result, currencySymbol)))
              onToast("Summary copied")
            }
          },
          onShare = {
            if (result.isValid) {
              haptics.action()
              val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, EmiCalculator.buildShareText(result, currencySymbol))
                type = "text/plain"
              }
              context.startActivity(Intent.createChooser(sendIntent, "Share EMI Summary"))
            }
          },
          onToggleAmortization = { showAmortization = !showAmortization },
          onToggleMonthlySchedule = { monthly ->
            showMonthlySchedule = monthly
            monthlyVisibleLimit = 24
          },
          onShowMoreMonths = { monthlyVisibleLimit += 24 }
        )
      }

      EmiProMode.PREPAY -> {
        PrepayEmiContent(
          currencySymbol = currencySymbol,
          principal = principal,
          annualRate = annualRate,
          tenureMonths = tenureMonths,
          extraMonthlyText = extraMonthlyText,
          lumpSumText = lumpSumText,
          lumpSumMonthText = lumpSumMonthText,
          glassPanelShape = glassPanelShape,
          glassPanelBrush = glassPanelBrush,
          glassBorderBrush = glassBorderBrush,
          haptics = haptics,
          onExtraMonthlyChange = { extraMonthlyText = it },
          onLumpSumChange = { lumpSumText = it },
          onLumpSumMonthChange = { lumpSumMonthText = it },
          onReset = {
            haptics.action()
            extraMonthlyText = "0"
            lumpSumText = "0"
            lumpSumMonthText = "1"
            onToast("Prepayment reset")
          },
          onShare = { prepay ->
            if (prepay.isValid) {
              haptics.action()
              val text = EmiCalculator.buildPrepaymentShareText(principal, annualRate, prepay, currencySymbol)
              val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
              }
              context.startActivity(Intent.createChooser(sendIntent, "Share Prepayment Plan"))
            }
          }
        )
      }

      EmiProMode.COMPARE -> {
        CompareLoansContent(
          currencySymbol = currencySymbol,
          loanAText = loanAmountText,
          rateAText = rateText,
          tenureAYearsText = if (isYearsMode) tenureText else String.format(Locale.US, "%.1f", (tenureMonths / 12.0).coerceAtLeast(1.0)),
          loanBText = loanBAmountText,
          rateBText = loanBRateText,
          tenureBYearsText = loanBTenureYearsText,
          glassPanelShape = glassPanelShape,
          glassPanelBrush = glassPanelBrush,
          glassBorderBrush = glassBorderBrush,
          haptics = haptics,
          onLoanAChange = { loanAmountText = it },
          onRateAChange = { rateText = it },
          onTenureAYearsChange = {
            isYearsMode = true
            tenureText = it
          },
          onLoanBChange = { loanBAmountText = it },
          onRateBChange = { loanBRateText = it },
          onTenureBYearsChange = { loanBTenureYearsText = it }
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}

@Composable
private fun StandardEmiContent(
  currencySymbol: String,
  result: EmiResult,
  principal: Double,
  annualRate: Double,
  tenureRaw: Double,
  loanAmountText: String,
  rateText: String,
  tenureText: String,
  isYearsMode: Boolean,
  selectedSegment: DonutSelection,
  showAmortization: Boolean,
  showMonthlySchedule: Boolean,
  monthlyVisibleLimit: Int,
  principalColor: Color,
  interestColor: Color,
  glassPanelShape: RoundedCornerShape,
  glassPanelBrush: Brush,
  glassBorderBrush: Brush,
  haptics: AppHaptics,
  onSelectSegment: (DonutSelection) -> Unit,
  onLoanAmountChange: (String) -> Unit,
  onRateChange: (String) -> Unit,
  onTenureChange: (String) -> Unit,
  onToggleYearsMode: (Boolean) -> Unit,
  onReset: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onToggleAmortization: () -> Unit,
  onToggleMonthlySchedule: (Boolean) -> Unit,
  onShowMoreMonths: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val animatedPrincipalFracState = animateFloatAsState(
    targetValue = result.principalFraction,
    animationSpec = AppMotion.expressiveSpring(),
    label = "principal_frac"
  )
  val principalStrokeState = animateFloatAsState(
    targetValue = if (selectedSegment == DonutSelection.PRINCIPAL) 19f else 14f,
    animationSpec = AppMotion.tactileSpring(),
    label = "p_stroke"
  )
  val interestStrokeState = animateFloatAsState(
    targetValue = if (selectedSegment == DonutSelection.INTEREST) 19f else 14f,
    animationSpec = AppMotion.tactileSpring(),
    label = "i_stroke"
  )

  // Hero EMI Summary Card with Interactive Donut Chart
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(glassPanelShape)
      .background(glassPanelBrush)
      .then(
        if (palette.panelBorderWidth > 0.dp) {
          Modifier.border(palette.panelBorderWidth, glassBorderBrush, glassPanelShape)
        } else {
          Modifier
        }
      )
      .padding(18.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Monthly EMI",
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = palette.textMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = if (result.isValid) {
            EmiCalculator.formatCurrency(result.monthlyEmi, currencySymbol)
          } else {
            "${currencySymbol}0"
          },
          fontSize = 32.sp,
          fontWeight = FontWeight.Bold,
          color = palette.textPrimary
        )
        if (result.isValid) {
          Text(
            text = "${result.tenureMonths} monthly payments",
            fontSize = 11.sp,
            color = palette.textSecondary
          )
        }
      }

      Box(
        modifier = Modifier
          .size(116.dp)
          .pointerInput(result) {
            detectTapGestures { offset ->
              val cx = size.width / 2f
              val cy = size.height / 2f
              val dx = offset.x - cx
              val dy = offset.y - cy
              var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
              angleDeg = (angleDeg + 90f + 360f) % 360f
              val principalSweep = animatedPrincipalFracState.value * 360f
              haptics.tap()
              val next = if (angleDeg <= principalSweep) {
                if (selectedSegment == DonutSelection.PRINCIPAL) DonutSelection.NONE else DonutSelection.PRINCIPAL
              } else {
                if (selectedSegment == DonutSelection.INTEREST) DonutSelection.NONE else DonutSelection.INTEREST
              }
              onSelectSegment(next)
            }
          },
        contentAlignment = Alignment.Center
      ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
          val pFrac = animatedPrincipalFracState.value
          val pSweep = pFrac * 360f
          val iSweep = (1f - pFrac) * 360f
          val gap = if (iSweep > 4f && pSweep > 4f) 5f else 0f

          drawArc(
            color = principalColor,
            startAngle = -90f + gap / 2f,
            sweepAngle = (pSweep - gap).coerceAtLeast(1f),
            useCenter = false,
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            style = Stroke(width = principalStrokeState.value.dp.toPx(), cap = StrokeCap.Round)
          )
          if (iSweep > 0.5f) {
            drawArc(
              color = interestColor,
              startAngle = -90f + pSweep + gap / 2f,
              sweepAngle = (iSweep - gap).coerceAtLeast(1f),
              useCenter = false,
              topLeft = Offset.Zero,
              size = Size(size.width, size.height),
              style = Stroke(width = interestStrokeState.value.dp.toPx(), cap = StrokeCap.Round)
            )
          }
        }

        AnimatedContent(
          targetState = selectedSegment,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "donut_center"
        ) { sel ->
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val pct = when (sel) {
              DonutSelection.INTEREST -> "${(result.interestFraction * 100).roundToInt()}%"
              else -> "${(result.principalFraction * 100).roundToInt()}%"
            }
            val lbl = when (sel) {
              DonutSelection.INTEREST -> "Interest"
              else -> "Principal"
            }
            Text(
              text = pct,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = palette.textPrimary
            )
            Text(
              text = lbl,
              fontSize = 9.sp,
              color = palette.textMuted
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      BreakdownStatPill(
        label = "Principal",
        value = EmiCalculator.formatCurrency(result.principalAmount, currencySymbol),
        dotColor = principalColor,
        selected = selectedSegment == DonutSelection.PRINCIPAL,
        onClick = {
          haptics.tap()
          onSelectSegment(
            if (selectedSegment == DonutSelection.PRINCIPAL) DonutSelection.NONE else DonutSelection.PRINCIPAL
          )
        },
        modifier = Modifier.weight(1f)
      )
      BreakdownStatPill(
        label = "Interest",
        value = EmiCalculator.formatCurrency(result.totalInterest, currencySymbol),
        dotColor = interestColor,
        selected = selectedSegment == DonutSelection.INTEREST,
        onClick = {
          haptics.tap()
          onSelectSegment(
            if (selectedSegment == DonutSelection.INTEREST) DonutSelection.NONE else DonutSelection.INTEREST
          )
        },
        modifier = Modifier.weight(1f)
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(palette.pillTrack)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Total Repayment",
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = palette.textSecondary
      )
      Text(
        text = EmiCalculator.formatCurrency(result.totalRepayment, currencySymbol),
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = palette.textPrimary
      )
    }
  }

  // Inputs Card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(26.dp))
      .background(glassPanelBrush)
      .then(
        if (palette.panelBorderWidth > 0.dp) {
          Modifier.border(palette.panelBorderWidth, glassBorderBrush, RoundedCornerShape(26.dp))
        } else {
          Modifier
        }
      )
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    EmiInputSection(
      label = "Loan Amount",
      valueText = loanAmountText,
      prefix = currencySymbol,
      onValueChange = { next ->
        if (next.length <= 10 && next.all { it.isDigit() || it == '.' }) {
          onLoanAmountChange(next)
        }
      },
      sliderValue = principal.toFloat().coerceIn(0f, 10_000_000f),
      sliderRange = 10_000f..10_000_000f,
      onSliderChange = { v ->
        val snapped = (v / 10_000f).roundToInt() * 10_000
        onLoanAmountChange(snapped.toString())
      },
      minLabel = "${currencySymbol}10K",
      maxLabel = "${currencySymbol}1Cr"
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      val presets = listOf(
        "100000" to "1L",
        "500000" to "5L",
        "1000000" to "10L",
        "2500000" to "25L",
        "5000000" to "50L"
      )
      presets.forEach { (raw, label) ->
        val active = loanAmountText == raw
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) palette.accentSoft else palette.pillTrack)
            .border(
              width = 1.dp,
              color = if (active) palette.accent else Color.Transparent,
              shape = RoundedCornerShape(12.dp)
            )
            .clickable {
              haptics.tap()
              onLoanAmountChange(raw)
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text(
            text = "$currencySymbol$label",
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = if (active) palette.accent else palette.textSecondary
          )
        }
      }
    }

    EmiInputSection(
      label = "Annual Interest Rate",
      valueText = rateText,
      suffix = "%",
      onValueChange = { next ->
        if (next.length <= 6 && next.all { it.isDigit() || it == '.' }) {
          onRateChange(next)
        }
      },
      sliderValue = annualRate.toFloat().coerceIn(0f, 30f),
      sliderRange = 0f..30f,
      onSliderChange = { v ->
        val snapped = ((v * 10f).roundToInt() / 10f)
        onRateChange(String.format(Locale.US, "%.1f", snapped))
      },
      minLabel = "0%",
      maxLabel = "30%"
    )

    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "Loan Tenure",
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = palette.textSecondary
        )
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.pillTrack)
            .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          listOf(true to "Years", false to "Months").forEach { (yrs, label) ->
            val active = isYearsMode == yrs
            val bg by animateColorAsState(
              targetValue = if (active) palette.pillActive else Color.Transparent,
              label = "tenure_toggle_bg"
            )
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(bg)
                .clickable { onToggleYearsMode(yrs) }
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                color = if (active) palette.pillTextActive else palette.pillTextInactive
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      EmiInputSection(
        label = "",
        valueText = tenureText,
        suffix = if (isYearsMode) "yrs" else "mo",
        onValueChange = { next ->
          if (next.length <= 4 && next.all { it.isDigit() || it == '.' }) {
            onTenureChange(next)
          }
        },
        sliderValue = if (isYearsMode) {
          tenureRaw.toFloat().coerceIn(1f, 30f)
        } else {
          tenureRaw.toFloat().coerceIn(1f, 360f)
        },
        sliderRange = if (isYearsMode) 1f..30f else 1f..360f,
        onSliderChange = { v -> onTenureChange(v.roundToInt().toString()) },
        minLabel = if (isYearsMode) "1 yr" else "1 mo",
        maxLabel = if (isYearsMode) "30 yrs" else "360 mo",
        hideLabel = true
      )
    }
  }

  // Action Bar
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    ActionPillButton(
      label = "Reset",
      icon = AppIcons.Reset,
      onClick = onReset,
      highlighted = false,
      modifier = Modifier.weight(1f)
    )
    ActionPillButton(
      label = "Copy",
      icon = AppIcons.Copy,
      onClick = onCopy,
      highlighted = false,
      modifier = Modifier.weight(1f)
    )
    ActionPillButton(
      label = "Share",
      icon = AppIcons.Share,
      onClick = onShare,
      highlighted = true,
      modifier = Modifier.weight(1.2f)
    )
  }

  // Expandable Amortization Schedule with Yearly / Monthly Switch
  if (result.isValid) {
    val totalYears = (result.tenureMonths + 11) / 12
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(glassPanelBrush)
        .then(
          if (palette.panelBorderWidth > 0.dp) {
            Modifier.border(palette.panelBorderWidth, glassBorderBrush, RoundedCornerShape(22.dp))
          } else {
            Modifier
          }
        )
        .clickable {
          haptics.tap()
          onToggleAmortization()
        }
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "Loan Breakdown ($totalYears yrs / ${result.tenureMonths} mos)",
          fontSize = 13.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = palette.textPrimary
        )
        Text(
          text = if (showAmortization) "Hide" else "Show",
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = palette.accent
        )
      }

      AnimatedVisibility(
        visible = showAmortization,
        enter = expandVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy)) + fadeIn(),
        exit = shrinkVertically() + fadeOut()
      ) {
        Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // Yearly | Monthly pill toggle
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(palette.pillTrack)
              .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            listOf(false to "Yearly", true to "Monthly").forEach { (isMonthly, title) ->
              val active = showMonthlySchedule == isMonthly
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(9.dp))
                  .background(if (active) palette.pillActive else Color.Transparent)
                  .clickable {
                    haptics.tap()
                    onToggleMonthlySchedule(isMonthly)
                  }
                  .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = title,
                  fontSize = 11.5.sp,
                  fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                  color = if (active) palette.pillTextActive else palette.pillTextInactive
                )
              }
            }
          }

          if (!showMonthlySchedule) {
            result.yearlyBreakdown.forEach { row ->
              val totalYr = (row.principalPaid + row.interestPaid).coerceAtLeast(1.0)
              val pRatio = (row.principalPaid / totalYr).toFloat().coerceIn(0f, 1f)
              AmortizationBarRow(
                title = "Year ${row.year}",
                balanceText = "Bal: ${EmiCalculator.formatCurrency(row.endingBalance, currencySymbol)}",
                principalText = "P: ${EmiCalculator.formatCurrency(row.principalPaid, currencySymbol)}",
                interestText = "I: ${EmiCalculator.formatCurrency(row.interestPaid, currencySymbol)}",
                pRatio = pRatio,
                principalColor = principalColor,
                interestColor = interestColor
              )
            }
          } else {
            val visibleMonths = result.monthlyBreakdown.take(monthlyVisibleLimit)
            visibleMonths.forEach { row ->
              val totalMo = (row.principalPaid + row.interestPaid).coerceAtLeast(1.0)
              val pRatio = (row.principalPaid / totalMo).toFloat().coerceIn(0f, 1f)
              AmortizationBarRow(
                title = "Month ${row.month}",
                balanceText = "Bal: ${EmiCalculator.formatCurrency(row.endingBalance, currencySymbol)}",
                principalText = "P: ${EmiCalculator.formatCurrency(row.principalPaid, currencySymbol)}",
                interestText = "I: ${EmiCalculator.formatCurrency(row.interestPaid, currencySymbol)}",
                pRatio = pRatio,
                principalColor = principalColor,
                interestColor = interestColor
              )
            }
            if (result.monthlyBreakdown.size > visibleMonths.size) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.pillTrack)
                  .clickable {
                    haptics.tap()
                    onShowMoreMonths()
                  }
                  .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Show more months (${visibleMonths.size}/${result.monthlyBreakdown.size})",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Medium,
                  color = palette.accent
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
private fun AmortizationBarRow(
  title: String,
  balanceText: String,
  principalText: String,
  interestText: String,
  pRatio: Float,
  principalColor: Color,
  interestColor: Color
) {
  val palette = LocalCalcPalette.current
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textPrimary
      )
      Text(
        text = balanceText,
        fontSize = 11.sp,
        color = palette.textMuted
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(CircleShape)
        .background(palette.pillTrack)
    ) {
      if (pRatio > 0f) {
        Box(
          modifier = Modifier
            .weight(pRatio)
            .height(6.dp)
            .background(principalColor)
        )
      }
      if (1f - pRatio > 0f) {
        Box(
          modifier = Modifier
            .weight((1f - pRatio).coerceAtLeast(0.001f))
            .height(6.dp)
            .background(interestColor)
        )
      }
    }
    Spacer(modifier = Modifier.height(3.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(text = principalText, fontSize = 10.sp, color = principalColor)
      Text(text = interestText, fontSize = 10.sp, color = interestColor)
    }
  }
}

@Composable
private fun PrepayEmiContent(
  currencySymbol: String,
  principal: Double,
  annualRate: Double,
  tenureMonths: Int,
  extraMonthlyText: String,
  lumpSumText: String,
  lumpSumMonthText: String,
  glassPanelShape: RoundedCornerShape,
  glassPanelBrush: Brush,
  glassBorderBrush: Brush,
  haptics: AppHaptics,
  onExtraMonthlyChange: (String) -> Unit,
  onLumpSumChange: (String) -> Unit,
  onLumpSumMonthChange: (String) -> Unit,
  onReset: () -> Unit,
  onShare: (com.example.liquidglasscalculator.PrepaymentSavingsResult) -> Unit
) {
  val palette = LocalCalcPalette.current
  val extraMonthly = extraMonthlyText.toDoubleOrNull()?.coerceIn(0.0, 10_000_000.0) ?: 0.0
  val lumpSum = lumpSumText.toDoubleOrNull()?.coerceIn(0.0, principal) ?: 0.0
  val lumpMonth = lumpSumMonthText.toIntOrNull()?.coerceIn(1, tenureMonths.coerceAtLeast(1)) ?: 1

  val prepay = remember(principal, annualRate, tenureMonths, extraMonthly, lumpSum, lumpMonth) {
    EmiCalculator.calculatePrepayment(
      principal = principal,
      annualRatePercent = annualRate,
      tenureMonths = tenureMonths,
      extraMonthlyPayment = extraMonthly,
      lumpSumAmount = lumpSum,
      lumpSumAtMonth = lumpMonth
    )
  }

  // Savings Hero Card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(glassPanelShape)
      .background(glassPanelBrush)
      .then(
        if (palette.panelBorderWidth > 0.dp) {
          Modifier.border(palette.panelBorderWidth, glassBorderBrush, glassPanelShape)
        } else {
          Modifier
        }
      )
      .padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Interest Saved via Prepayment",
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = palette.textMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = EmiCalculator.formatCurrency(prepay.interestSaved, currencySymbol),
          fontSize = 30.sp,
          fontWeight = FontWeight.Bold,
          color = palette.accent
        )
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(palette.accentSoft)
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "${prepay.monthsSaved} mos",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accent
          )
          Text(
            text = "Saved",
            fontSize = 10.sp,
            color = palette.textSecondary
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      BreakdownStatPill(
        label = "Original Interest",
        value = EmiCalculator.formatCurrency(prepay.originalTotalInterest, currencySymbol),
        dotColor = palette.accentSecondary,
        selected = false,
        onClick = {},
        modifier = Modifier.weight(1f)
      )
      BreakdownStatPill(
        label = "New Interest",
        value = EmiCalculator.formatCurrency(prepay.newTotalInterest, currencySymbol),
        dotColor = palette.accent,
        selected = true,
        onClick = {},
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(palette.pillTrack)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Payoff Timeline",
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = palette.textSecondary
      )
      Text(
        text = "${prepay.newMonths} mos (was ${prepay.originalMonths} mos)",
        fontSize = 13.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textPrimary
      )
    }
  }

  // Prepayment Inputs
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(26.dp))
      .background(glassPanelBrush)
      .then(
        if (palette.panelBorderWidth > 0.dp) {
          Modifier.border(palette.panelBorderWidth, glassBorderBrush, RoundedCornerShape(26.dp))
        } else {
          Modifier
        }
      )
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text(
      text = "Loan: ${EmiCalculator.formatCurrency(principal, currencySymbol)} @ ${String.format(Locale.US, "%.2f", annualRate)}% for $tenureMonths mos",
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      color = palette.textMuted
    )

    EmiInputSection(
      label = "Extra Monthly Payment",
      valueText = extraMonthlyText,
      prefix = currencySymbol,
      onValueChange = { next ->
        if (next.length <= 8 && next.all { it.isDigit() || it == '.' }) {
          onExtraMonthlyChange(next)
        }
      },
      sliderValue = extraMonthly.toFloat().coerceIn(0f, 100_000f),
      sliderRange = 0f..100_000f,
      onSliderChange = { v ->
        val snapped = (v / 1000f).roundToInt() * 1000
        onExtraMonthlyChange(snapped.toString())
      },
      minLabel = "${currencySymbol}0",
      maxLabel = "${currencySymbol}1L/mo"
    )

    EmiInputSection(
      label = "One-Time Lump Sum",
      valueText = lumpSumText,
      prefix = currencySymbol,
      onValueChange = { next ->
        if (next.length <= 9 && next.all { it.isDigit() || it == '.' }) {
          onLumpSumChange(next)
        }
      },
      sliderValue = lumpSum.toFloat().coerceIn(0f, principal.toFloat().coerceAtLeast(10_000f)),
      sliderRange = 0f..principal.toFloat().coerceAtLeast(10_000f),
      onSliderChange = { v ->
        val snapped = (v / 5000f).roundToInt() * 5000
        onLumpSumChange(snapped.toString())
      },
      minLabel = "${currencySymbol}0",
      maxLabel = EmiCalculator.formatCurrency(principal, currencySymbol)
    )

    EmiInputSection(
      label = "Lump Sum Paid in Month",
      valueText = lumpSumMonthText,
      suffix = "mo",
      onValueChange = { next ->
        if (next.length <= 3 && next.all { it.isDigit() }) {
          onLumpSumMonthChange(next)
        }
      },
      sliderValue = lumpMonth.toFloat().coerceIn(1f, tenureMonths.coerceAtLeast(1).toFloat()),
      sliderRange = 1f..tenureMonths.coerceAtLeast(2).toFloat(),
      onSliderChange = { v -> onLumpSumMonthChange(v.roundToInt().toString()) },
      minLabel = "Mo 1",
      maxLabel = "Mo ${tenureMonths.coerceAtLeast(1)}"
    )
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    ActionPillButton(
      label = "Reset",
      icon = AppIcons.Reset,
      onClick = onReset,
      highlighted = false,
      modifier = Modifier.weight(1f)
    )
    ActionPillButton(
      label = "Share Plan",
      icon = AppIcons.Share,
      onClick = { onShare(prepay) },
      highlighted = true,
      modifier = Modifier.weight(1.4f)
    )
  }
}

@Composable
private fun CompareLoansContent(
  currencySymbol: String,
  loanAText: String,
  rateAText: String,
  tenureAYearsText: String,
  loanBText: String,
  rateBText: String,
  tenureBYearsText: String,
  glassPanelShape: RoundedCornerShape,
  glassPanelBrush: Brush,
  glassBorderBrush: Brush,
  haptics: AppHaptics,
  onLoanAChange: (String) -> Unit,
  onRateAChange: (String) -> Unit,
  onTenureAYearsChange: (String) -> Unit,
  onLoanBChange: (String) -> Unit,
  onRateBChange: (String) -> Unit,
  onTenureBYearsChange: (String) -> Unit
) {
  val palette = LocalCalcPalette.current

  val pA = loanAText.toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0
  val rA = rateAText.toDoubleOrNull()?.coerceIn(0.0, 50.0) ?: 0.0
  val mA = ((tenureAYearsText.toDoubleOrNull() ?: 0.0) * 12).roundToInt().coerceIn(0, 480)

  val pB = loanBText.toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0
  val rB = rateBText.toDoubleOrNull()?.coerceIn(0.0, 50.0) ?: 0.0
  val mB = ((tenureBYearsText.toDoubleOrNull() ?: 0.0) * 12).roundToInt().coerceIn(0, 480)

  val resA = remember(pA, rA, mA) {
    EmiCalculator.calculate(pA, rA, mA, includeYearlyBreakdown = false, includeMonthlyBreakdown = false)
  }
  val resB = remember(pB, rB, mB) {
    EmiCalculator.calculate(pB, rB, mB, includeYearlyBreakdown = false, includeMonthlyBreakdown = false)
  }

  val totalDiff = if (resA.isValid && resB.isValid) resA.totalRepayment - resB.totalRepayment else 0.0
  val emiDiff = if (resA.isValid && resB.isValid) resA.monthlyEmi - resB.monthlyEmi else 0.0
  val winnerText = when {
    !resA.isValid || !resB.isValid -> "Enter valid details for both loans"
    abs(totalDiff) < 1.0 -> "Both loans have identical total cost"
    totalDiff > 0 -> "Loan B saves ${EmiCalculator.formatCurrency(totalDiff, currencySymbol)} overall"
    else -> "Loan A saves ${EmiCalculator.formatCurrency(-totalDiff, currencySymbol)} overall"
  }

  // Comparison Verdict & Metrics Card
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(glassPanelShape)
      .background(glassPanelBrush)
      .then(
        if (palette.panelBorderWidth > 0.dp) {
          Modifier.border(palette.panelBorderWidth, glassBorderBrush, glassPanelShape)
        } else {
          Modifier
        }
      )
      .padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(palette.accentSoft)
        .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
      Column {
        Text(
          text = "Side-by-Side Comparison",
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = winnerText,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = palette.accent
        )
      }
    }

    CompareMetricRow(
      metric = "Monthly EMI",
      valA = EmiCalculator.formatCurrency(resA.monthlyEmi, currencySymbol),
      valB = EmiCalculator.formatCurrency(resB.monthlyEmi, currencySymbol),
      highlightA = resA.isValid && resB.isValid && emiDiff < 0,
      highlightB = resA.isValid && resB.isValid && emiDiff > 0
    )
    CompareMetricRow(
      metric = "Total Interest",
      valA = EmiCalculator.formatCurrency(resA.totalInterest, currencySymbol),
      valB = EmiCalculator.formatCurrency(resB.totalInterest, currencySymbol),
      highlightA = resA.isValid && resB.isValid && resA.totalInterest < resB.totalInterest,
      highlightB = resA.isValid && resB.isValid && resB.totalInterest < resA.totalInterest
    )
    CompareMetricRow(
      metric = "Total Payment",
      valA = EmiCalculator.formatCurrency(resA.totalRepayment, currencySymbol),
      valB = EmiCalculator.formatCurrency(resB.totalRepayment, currencySymbol),
      highlightA = resA.isValid && resB.isValid && totalDiff < 0,
      highlightB = resA.isValid && resB.isValid && totalDiff > 0
    )
  }

  // Two Compact Side-by-Side Loan Cards
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    CompareLoanInputCard(
      title = "Loan A",
      currencySymbol = currencySymbol,
      amount = loanAText,
      rate = rateAText,
      years = tenureAYearsText,
      accent = palette.accent,
      glassPanelBrush = glassPanelBrush,
      glassBorderBrush = glassBorderBrush,
      onAmountChange = { if (it.length <= 10 && it.all { c -> c.isDigit() || c == '.' }) onLoanAChange(it) },
      onRateChange = { if (it.length <= 5 && it.all { c -> c.isDigit() || c == '.' }) onRateAChange(it) },
      onYearsChange = { if (it.length <= 4 && it.all { c -> c.isDigit() || c == '.' }) onTenureAYearsChange(it) },
      modifier = Modifier.weight(1f)
    )
    CompareLoanInputCard(
      title = "Loan B",
      currencySymbol = currencySymbol,
      amount = loanBText,
      rate = rateBText,
      years = tenureBYearsText,
      accent = palette.accentSecondary,
      glassPanelBrush = glassPanelBrush,
      glassBorderBrush = glassBorderBrush,
      onAmountChange = { if (it.length <= 10 && it.all { c -> c.isDigit() || c == '.' }) onLoanBChange(it) },
      onRateChange = { if (it.length <= 5 && it.all { c -> c.isDigit() || c == '.' }) onRateBChange(it) },
      onYearsChange = { if (it.length <= 4 && it.all { c -> c.isDigit() || c == '.' }) onTenureBYearsChange(it) },
      modifier = Modifier.weight(1f)
    )
  }

  ActionPillButton(
    label = "Copy Loan A to B",
    icon = AppIcons.Copy,
    onClick = {
      haptics.tap()
      onLoanBChange(loanAText)
      onRateBChange(rateAText)
      onTenureBYearsChange(tenureAYearsText)
    },
    highlighted = false,
    modifier = Modifier.fillMaxWidth()
  )
}

@Composable
private fun CompareMetricRow(
  metric: String,
  valA: String,
  valB: String,
  highlightA: Boolean,
  highlightB: Boolean
) {
  val palette = LocalCalcPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(palette.pillTrack)
      .padding(horizontal = 12.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = metric,
      fontSize = 11.5.sp,
      fontWeight = FontWeight.Medium,
      color = palette.textMuted,
      modifier = Modifier.weight(1f)
    )
    Text(
      text = valA,
      fontSize = 12.5.sp,
      fontWeight = if (highlightA) FontWeight.Bold else FontWeight.SemiBold,
      color = if (highlightA) palette.accent else palette.textPrimary,
      textAlign = TextAlign.End,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f)
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = valB,
      fontSize = 12.5.sp,
      fontWeight = if (highlightB) FontWeight.Bold else FontWeight.SemiBold,
      color = if (highlightB) palette.accent else palette.textPrimary,
      textAlign = TextAlign.End,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun CompareLoanInputCard(
  title: String,
  currencySymbol: String,
  amount: String,
  rate: String,
  years: String,
  accent: Color,
  glassPanelBrush: Brush,
  glassBorderBrush: Brush,
  onAmountChange: (String) -> Unit,
  onRateChange: (String) -> Unit,
  onYearsChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(22.dp))
      .background(glassPanelBrush)
      .then(
        if (palette.panelBorderWidth > 0.dp) {
          Modifier.border(palette.panelBorderWidth, glassBorderBrush, RoundedCornerShape(22.dp))
        } else {
          Modifier
        }
      )
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
      Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
    }

    CompactField(label = "Amount ($currencySymbol)", value = amount, onValueChange = onAmountChange)
    CompactField(label = "Rate (% p.a.)", value = rate, onValueChange = onRateChange)
    CompactField(label = "Tenure (yrs)", value = years, onValueChange = onYearsChange)
  }
}

@Composable
private fun CompactField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit
) {
  val palette = LocalCalcPalette.current
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(text = label, fontSize = 10.5.sp, color = palette.textMuted)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(palette.pillTrack)
        .border(1.dp, palette.divider, RoundedCornerShape(10.dp))
        .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = TextStyle(
          color = palette.textPrimary,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold
        ),
        cursorBrush = SolidColor(palette.accent),
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}

@Composable
private fun BreakdownStatPill(
  label: String,
  value: String,
  dotColor: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(if (selected) dotColor.copy(alpha = 0.16f) else palette.pillTrack)
      .border(
        width = if (selected) 1.2.dp else 0.dp,
        color = if (selected) dotColor else Color.Transparent,
        shape = RoundedCornerShape(16.dp)
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(dotColor)
    )
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(text = label, fontSize = 10.sp, color = palette.textMuted)
      Text(
        text = value,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = palette.textPrimary,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun EmiInputSection(
  label: String,
  valueText: String,
  prefix: String = "",
  suffix: String = "",
  onValueChange: (String) -> Unit,
  sliderValue: Float,
  sliderRange: ClosedFloatingPointRange<Float>,
  onSliderChange: (Float) -> Unit,
  minLabel: String,
  maxLabel: String,
  hideLabel: Boolean = false
) {
  val palette = LocalCalcPalette.current
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      if (!hideLabel) {
        Text(
          text = label,
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = palette.textSecondary
        )
      } else {
        Spacer(modifier = Modifier.width(1.dp))
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .background(palette.pillTrack)
          .border(1.dp, palette.divider, RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
      ) {
        if (prefix.isNotEmpty()) {
          Text(
            text = prefix,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.accent
          )
          Spacer(modifier = Modifier.width(4.dp))
        }
        BasicTextField(
          value = valueText,
          onValueChange = onValueChange,
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          textStyle = TextStyle(
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
          ),
          cursorBrush = SolidColor(palette.accent),
          modifier = Modifier.width(if (prefix.isNotEmpty()) 96.dp else 56.dp)
        )
        if (suffix.isNotEmpty()) {
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = suffix,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textMuted
          )
        }
      }
    }

    Slider(
      value = sliderValue,
      onValueChange = onSliderChange,
      valueRange = sliderRange,
      colors = SliderDefaults.colors(
        thumbColor = palette.accent,
        activeTrackColor = palette.accent,
        inactiveTrackColor = palette.pillTrack
      ),
      modifier = Modifier.height(34.dp)
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(text = minLabel, fontSize = 10.sp, color = palette.textMuted)
      Text(text = maxLabel, fontSize = 10.sp, color = palette.textMuted)
    }
  }
}

@Composable
private fun ActionPillButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  highlighted: Boolean,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val bg = if (highlighted) palette.accent else palette.pillTrack
  val fg = if (highlighted) palette.textOnEquals else palette.textPrimary
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .background(bg)
      .border(
        width = if (highlighted) 0.dp else 1.dp,
        color = if (highlighted) Color.Transparent else palette.divider,
        shape = RoundedCornerShape(18.dp)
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
      modifier = Modifier.size(17.dp)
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
