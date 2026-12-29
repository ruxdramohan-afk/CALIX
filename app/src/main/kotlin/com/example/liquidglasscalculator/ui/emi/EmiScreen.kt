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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.EmiCalculator
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.roundToInt

private enum class DonutSelection {
  NONE,
  PRINCIPAL,
  INTEREST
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

  var loanAmountText by remember { mutableStateOf("1000000") }
  var rateText by remember { mutableStateOf("8.5") }
  var isYearsMode by remember { mutableStateOf(true) }
  var tenureText by remember { mutableStateOf("5") }
  var selectedSegment by remember { mutableStateOf(DonutSelection.NONE) }
  var showAmortization by remember { mutableStateOf(false) }

  val principal = loanAmountText.toDoubleOrNull()?.coerceIn(0.0, 100_000_000.0) ?: 0.0
  val annualRate = rateText.toDoubleOrNull()?.coerceIn(0.0, 50.0) ?: 0.0
  val tenureRaw = tenureText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val tenureMonths = if (isYearsMode) {
    (tenureRaw * 12).roundToInt().coerceIn(0, 480)
  } else {
    tenureRaw.roundToInt().coerceIn(0, 480)
  }

  val result = remember(principal, annualRate, tenureMonths, showAmortization) {
    EmiCalculator.calculate(principal, annualRate, tenureMonths, includeBreakdown = showAmortization)
  }

  val animatedPrincipalFrac by animateFloatAsState(
    targetValue = result.principalFraction,
    animationSpec = AppMotion.expressiveSpring(),
    label = "principal_frac"
  )
  val animatedMonthlyEmi by animateFloatAsState(
    targetValue = result.monthlyEmi.toFloat(),
    animationSpec = AppMotion.expressiveSpring(),
    label = "monthly_emi_anim"
  )
  val animatedTotalInterest by animateFloatAsState(
    targetValue = result.totalInterest.toFloat(),
    animationSpec = AppMotion.expressiveSpring(),
    label = "total_int_anim"
  )
  val animatedTotalRepay by animateFloatAsState(
    targetValue = result.totalRepayment.toFloat(),
    animationSpec = AppMotion.expressiveSpring(),
    label = "total_repay_anim"
  )
  val principalStrokeDp by animateFloatAsState(
    targetValue = if (selectedSegment == DonutSelection.PRINCIPAL) 19f else 14f,
    animationSpec = AppMotion.tactileSpring(),
    label = "p_stroke"
  )
  val interestStrokeDp by animateFloatAsState(
    targetValue = if (selectedSegment == DonutSelection.INTEREST) 19f else 14f,
    animationSpec = AppMotion.tactileSpring(),
    label = "i_stroke"
  )

  val glassPanelShape = RoundedCornerShape(palette.panelCornerRadius)
  val glassPanelBrush = Brush.linearGradient(
    colors = listOf(palette.panelFillTop, palette.panelFillBottom),
    start = Offset.Zero,
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )
  val glassBorderBrush = Brush.linearGradient(
    colors = listOf(palette.panelBorderTop, palette.panelBorderBottom)
  )

  val principalColor = palette.accent
  val interestColor = palette.accentSecondary

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero EMI Summary Card with Interactive Donut Chart
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(glassPanelShape)
        .background(glassPanelBrush)
        .border(palette.panelBorderWidth, glassBorderBrush, glassPanelShape)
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
              EmiCalculator.formatCurrency(animatedMonthlyEmi.toDouble().coerceAtLeast(0.0), currencySymbol)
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

        // Interactive Principal vs Interest Donut Chart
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
                // Align 0 deg to top (-90 deg)
                angleDeg = (angleDeg + 90f + 360f) % 360f
                val principalSweep = animatedPrincipalFrac * 360f
                haptics.tap()
                selectedSegment = if (angleDeg <= principalSweep) {
                  if (selectedSegment == DonutSelection.PRINCIPAL) DonutSelection.NONE else DonutSelection.PRINCIPAL
                } else {
                  if (selectedSegment == DonutSelection.INTEREST) DonutSelection.NONE else DonutSelection.INTEREST
                }
              }
            },
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val pSweep = animatedPrincipalFrac * 360f
            val iSweep = (1f - animatedPrincipalFrac) * 360f
            val gap = if (iSweep > 4f && pSweep > 4f) 5f else 0f

            // Principal arc
            drawArc(
              color = principalColor,
              startAngle = -90f + gap / 2f,
              sweepAngle = (pSweep - gap).coerceAtLeast(1f),
              useCenter = false,
              topLeft = Offset.Zero,
              size = Size(size.width, size.height),
              style = Stroke(width = principalStrokeDp.dp.toPx(), cap = StrokeCap.Round)
            )
            // Interest arc
            if (iSweep > 0.5f) {
              drawArc(
                color = interestColor,
                startAngle = -90f + pSweep + gap / 2f,
                sweepAngle = (iSweep - gap).coerceAtLeast(1f),
                useCenter = false,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                style = Stroke(width = interestStrokeDp.dp.toPx(), cap = StrokeCap.Round)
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

      // Interactive Legend Stats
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
            selectedSegment = if (selectedSegment == DonutSelection.PRINCIPAL) DonutSelection.NONE else DonutSelection.PRINCIPAL
          },
          modifier = Modifier.weight(1f)
        )
        BreakdownStatPill(
          label = "Interest",
          value = EmiCalculator.formatCurrency(animatedTotalInterest.toDouble().coerceAtLeast(0.0), currencySymbol),
          dotColor = interestColor,
          selected = selectedSegment == DonutSelection.INTEREST,
          onClick = {
            haptics.tap()
            selectedSegment = if (selectedSegment == DonutSelection.INTEREST) DonutSelection.NONE else DonutSelection.INTEREST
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
          text = EmiCalculator.formatCurrency(animatedTotalRepay.toDouble().coerceAtLeast(0.0), currencySymbol),
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = palette.textPrimary
        )
      }
    }

    // Inputs Card (Thumb-friendly sliders + editable fields)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(26.dp))
        .background(glassPanelBrush)
        .border(palette.panelBorderWidth, glassBorderBrush, RoundedCornerShape(26.dp))
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Loan Amount
      EmiInputSection(
        label = "Loan Amount",
        valueText = loanAmountText,
        prefix = currencySymbol,
        onValueChange = { next ->
          if (next.length <= 10 && next.all { it.isDigit() || it == '.' }) {
            loanAmountText = next
          }
        },
        sliderValue = principal.toFloat().coerceIn(0f, 10_000_000f),
        sliderRange = 10_000f..10_000_000f,
        onSliderChange = { v ->
          val snapped = (v / 10_000f).roundToInt() * 10_000
          loanAmountText = snapped.toString()
        },
        minLabel = "${currencySymbol}10K",
        maxLabel = "${currencySymbol}1Cr"
      )

      // Preset Amount Chips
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
                loanAmountText = raw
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

      // Annual Interest Rate
      EmiInputSection(
        label = "Annual Interest Rate",
        valueText = rateText,
        suffix = "%",
        onValueChange = { next ->
          if (next.length <= 6 && next.all { it.isDigit() || it == '.' }) {
            rateText = next
          }
        },
        sliderValue = annualRate.toFloat().coerceIn(0f, 30f),
        sliderRange = 0f..30f,
        onSliderChange = { v ->
          val snapped = ((v * 10f).roundToInt() / 10f)
          rateText = String.format(Locale.US, "%.1f", snapped)
        },
        minLabel = "0%",
        maxLabel = "30%"
      )

      // Loan Tenure with Years / Months toggle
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
                  .clickable {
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
                  }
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
              tenureText = next
            }
          },
          sliderValue = if (isYearsMode) {
            tenureRaw.toFloat().coerceIn(1f, 30f)
          } else {
            tenureRaw.toFloat().coerceIn(1f, 360f)
          },
          sliderRange = if (isYearsMode) 1f..30f else 1f..360f,
          onSliderChange = { v ->
            tenureText = v.roundToInt().toString()
          },
          minLabel = if (isYearsMode) "1 yr" else "1 mo",
          maxLabel = if (isYearsMode) "30 yrs" else "360 mo",
          hideLabel = true
        )
      }
    }

    // Action Bar: Reset, Copy, Share
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ActionPillButton(
        label = "Reset",
        icon = AppIcons.Reset,
        onClick = {
          haptics.action()
          loanAmountText = "1000000"
          rateText = "8.5"
          isYearsMode = true
          tenureText = "5"
          selectedSegment = DonutSelection.NONE
          onToast("EMI reset")
        },
        highlighted = false,
        modifier = Modifier.weight(1f)
      )
      ActionPillButton(
        label = "Copy",
        icon = AppIcons.Copy,
        onClick = {
          if (result.isValid) {
            haptics.operator()
            clipboard.setText(AnnotatedString(EmiCalculator.buildShareText(result, currencySymbol)))
            onToast("Summary copied")
          }
        },
        highlighted = false,
        modifier = Modifier.weight(1f)
      )
      ActionPillButton(
        label = "Share",
        icon = AppIcons.Share,
        onClick = {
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
        highlighted = true,
        modifier = Modifier.weight(1.2f)
      )
    }

    // Collapsible Yearly Schedule
    if (result.isValid) {
      val totalYears = (result.tenureMonths + 11) / 12
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(glassPanelBrush)
          .border(palette.panelBorderWidth, glassBorderBrush, RoundedCornerShape(22.dp))
          .clickable {
            haptics.tap()
            showAmortization = !showAmortization
          }
          .padding(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Yearly Amortization ($totalYears yrs)",
            fontSize = 14.sp,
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
            result.yearlyBreakdown.forEach { row ->
              val totalYr = (row.principalPaid + row.interestPaid).coerceAtLeast(1.0)
              val pRatio = (row.principalPaid / totalYr).toFloat().coerceIn(0f, 1f)
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "Year ${row.year}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                  )
                  Text(
                    text = "Bal: ${EmiCalculator.formatCurrency(row.endingBalance, currencySymbol)}",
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
                  Text(
                    text = "P: ${EmiCalculator.formatCurrency(row.principalPaid, currencySymbol)}",
                    fontSize = 10.sp,
                    color = principalColor
                  )
                  Text(
                    text = "I: ${EmiCalculator.formatCurrency(row.interestPaid, currencySymbol)}",
                    fontSize = 10.sp,
                    color = interestColor
                  )
                }
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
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
