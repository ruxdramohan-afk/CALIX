package com.example.liquidglasscalculator.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.AngleUnit
import com.example.liquidglasscalculator.CalculatorEngine
import com.example.liquidglasscalculator.data.AppPreferences
import com.example.liquidglasscalculator.data.HistoryEntry
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.components.rememberAppHaptics
import com.example.liquidglasscalculator.ui.emi.EmiScreen
import com.example.liquidglasscalculator.ui.sheets.HistorySheet
import com.example.liquidglasscalculator.ui.sheets.SettingsSheet
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class ButtonStyle {
  Number,
  Function,
  Operator,
  Equals
}

private data class CalcButton(
  val label: String,
  val style: ButtonStyle,
  val contentDesc: String = label
)

@Composable
fun MainScreen(
  preferences: AppPreferences,
  history: List<HistoryEntry>,
  onUpdatePreferences: (AppPreferences) -> Unit,
  onAddHistory: (HistoryEntry) -> Unit,
  onDeleteHistory: (Long) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val haptics = rememberAppHaptics(preferences.hapticsEnabled)
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

  var showHistorySheet by remember { mutableStateOf(false) }
  var showSettingsSheet by remember { mutableStateOf(false) }
  var toastMessage by remember { mutableStateOf<String?>(null) }

  // Restore target passed from History sheet into Calculator view
  var pendingRestore by remember { mutableStateOf<HistoryEntry?>(null) }

  LaunchedEffect(toastMessage) {
    if (toastMessage != null) {
      delay(1800)
      toastMessage = null
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background)
  ) {
    // Ambient orbs only for Glass / Pastel / Dynamic themes (battery-friendly!)
    if (palette.showAmbientOrbs && palette.orbColors.size >= 3) {
      LiquidAmbientBackground(orbColors = palette.orbColors, isDark = palette.isDark)
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()
    ) {
      // Compact Top Header Bar
      TopHeaderBar(
        selectedTab = pagerState.currentPage,
        hasHistory = history.isNotEmpty(),
        onSelectTab = { index ->
          haptics.tap()
          scope.launch {
            pagerState.animateScrollToPage(
              page = index,
              animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
              )
            )
          }
        },
        onOpenHistory = {
          haptics.tap()
          showHistorySheet = true
        },
        onOpenSettings = {
          haptics.tap()
          showSettingsSheet = true
        }
      )

      // Swipeable Calculator / EMI Pager
      HorizontalPager(
        state = pagerState,
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        beyondViewportPageCount = 1
      ) { page ->
        when (page) {
          0 -> CalculatorTab(
            preferences = preferences,
            haptics = haptics,
            pendingRestore = pendingRestore,
            onConsumeRestore = { pendingRestore = null },
            onUpdatePreferences = onUpdatePreferences,
            onAddHistory = onAddHistory,
            onToast = { toastMessage = it }
          )
          1 -> EmiScreen(
            currencySymbol = preferences.currencySymbol,
            haptics = haptics,
            onToast = { toastMessage = it }
          )
        }
      }
    }

    // Subtle floating pill toast
    AnimatedVisibility(
      visible = toastMessage != null,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .systemBarsPadding()
        .padding(top = 62.dp)
    ) {
      Box(
        modifier = Modifier
          .clip(CircleShape)
          .background(palette.sheetBackground.copy(alpha = 0.94f))
          .border(1.dp, palette.accent.copy(alpha = 0.45f), CircleShape)
          .padding(horizontal = 16.dp, vertical = 8.dp)
      ) {
        Text(
          text = toastMessage.orEmpty(),
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = palette.textPrimary
        )
      }
    }
  }

  if (showHistorySheet) {
    HistorySheet(
      entries = history,
      haptics = haptics,
      onRestore = { entry ->
        pendingRestore = entry
        showHistorySheet = false
        scope.launch { pagerState.animateScrollToPage(0) }
      },
      onDelete = onDeleteHistory,
      onClearAll = onClearHistory,
      onDismiss = { showHistorySheet = false }
    )
  }

  if (showSettingsSheet) {
    SettingsSheet(
      preferences = preferences,
      haptics = haptics,
      onUpdatePreferences = onUpdatePreferences,
      onDismiss = { showSettingsSheet = false }
    )
  }
}

@Composable
private fun TopHeaderBar(
  selectedTab: Int,
  hasHistory: Boolean,
  onSelectTab: (Int) -> Unit,
  onOpenHistory: () -> Unit,
  onOpenSettings: () -> Unit
) {
  val palette = LocalCalcPalette.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Segmented Calc | EMI switcher
    Row(
      modifier = Modifier
        .clip(CircleShape)
        .background(palette.pillTrack)
        .border(0.8.dp, palette.divider, CircleShape)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      listOf(0 to "Calculator", 1 to "EMI").forEach { (index, title) ->
        val selected = selectedTab == index
        val bg by animateColorAsState(
          targetValue = if (selected) palette.pillActive else Color.Transparent,
          animationSpec = spring(stiffness = Spring.StiffnessMedium),
          label = "tab_bg"
        )
        val fg by animateColorAsState(
          targetValue = if (selected) palette.pillTextActive else palette.pillTextInactive,
          label = "tab_fg"
        )
        Box(
          modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable { onSelectTab(index) }
            .padding(horizontal = 16.dp, vertical = 7.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg
          )
        }
      }
    }

    // Right Icon Actions
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(palette.pillTrack)
          .border(0.8.dp, palette.divider, CircleShape)
          .clickable(onClick = onOpenHistory)
          .semantics { contentDescription = "Open calculation history" },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = AppIcons.History,
          contentDescription = null,
          tint = palette.textPrimary,
          modifier = Modifier.size(19.dp)
        )
        if (hasHistory) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(top = 7.dp, end = 7.dp)
              .size(6.dp)
              .clip(CircleShape)
              .background(palette.accent)
          )
        }
      }

      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(palette.pillTrack)
          .border(0.8.dp, palette.divider, CircleShape)
          .clickable(onClick = onOpenSettings)
          .semantics { contentDescription = "Open settings and themes" },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = AppIcons.Settings,
          contentDescription = null,
          tint = palette.textPrimary,
          modifier = Modifier.size(19.dp)
        )
      }
    }
  }
}

@Composable
private fun CalculatorTab(
  preferences: AppPreferences,
  haptics: AppHaptics,
  pendingRestore: HistoryEntry?,
  onConsumeRestore: () -> Unit,
  onUpdatePreferences: (AppPreferences) -> Unit,
  onAddHistory: (HistoryEntry) -> Unit,
  onToast: (String) -> Unit
) {
  val palette = LocalCalcPalette.current
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current

  var expression by remember { mutableStateOf("") }
  var resultText by remember { mutableStateOf("0") }
  var justEvaluated by remember { mutableStateOf(false) }
  var showScientific by remember { mutableStateOf(false) }
  var isSecondSci by remember { mutableStateOf(false) }

  LaunchedEffect(pendingRestore) {
    if (pendingRestore != null) {
      expression = pendingRestore.result
      resultText = pendingRestore.result
      justEvaluated = true
      onConsumeRestore()
      onToast("Restored from history")
    }
  }

  val preview = remember(expression, preferences.angleUnit, justEvaluated) {
    if (!justEvaluated) CalculatorEngine.evaluatePreview(expression, preferences.angleUnit) else null
  }

  fun currentNumericValue(): Double? {
    val target = if (expression.isNotBlank()) expression else resultText
    return CalculatorEngine.evaluateToDouble(target, preferences.angleUnit)
  }

  fun appendToken(token: String, replaceAfterEquals: Boolean = false) {
    if (justEvaluated) {
      expression = if (replaceAfterEquals) token else expression + token
      justEvaluated = false
    } else {
      expression = if (expression == "0" && token.length == 1 && token[0].isDigit()) {
        token
      } else {
        expression + token
      }
    }
    resultText = expression.ifEmpty { "0" }
  }

  fun handleBackspace() {
    if (justEvaluated) {
      expression = ""
      resultText = "0"
      justEvaluated = false
    } else if (expression.isNotEmpty()) {
      // Remove full function name like "sin(" cleanly
      val funcSuffixes = listOf("asin(", "acos(", "atan(", "sqrt(", "sin(", "cos(", "tan(", "abs(", "exp(", "log(", "ln(", "√(")
      val matchedFunc = funcSuffixes.firstOrNull { expression.endsWith(it) }
      expression = if (matchedFunc != null) {
        expression.dropLast(matchedFunc.length)
      } else {
        expression.dropLast(1)
      }
      resultText = if (expression.isEmpty()) "0" else expression
    }
  }

  fun onKeyPress(label: String) {
    when (label) {
      "AC" -> {
        expression = ""
        resultText = "0"
        justEvaluated = false
      }
      "⌫" -> handleBackspace()
      "=" -> {
        if (expression.isNotEmpty()) {
          val evaluated = CalculatorEngine.evaluate(expression, preferences.angleUnit)
          if (evaluated != "Error" && evaluated != expression) {
            onAddHistory(
              HistoryEntry(
                id = System.nanoTime(),
                expression = expression,
                result = evaluated,
                timestampMillis = System.currentTimeMillis()
              )
            )
          }
          resultText = evaluated
          expression = if (evaluated == "Error") "" else evaluated
          justEvaluated = true
        }
      }
      "( )" -> {
        val paren = CalculatorEngine.smartParenthesis(if (justEvaluated) "" else expression)
        if (justEvaluated && paren == "(") {
          expression = "("
          justEvaluated = false
        } else {
          expression += paren
          justEvaluated = false
        }
        resultText = expression.ifEmpty { "0" }
      }
      "%" -> {
        if (expression.isNotEmpty()) {
          val last = expression.last()
          if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
            expression += "%"
            justEvaluated = false
            resultText = expression
          }
        }
      }
      "+", "−", "×", "÷" -> {
        justEvaluated = false
        if (expression.isEmpty()) {
          if (label == "−") {
            expression = "−"
            resultText = expression
          }
        } else {
          val last = expression.last()
          expression = if (last in listOf('+', '−', '×', '÷')) {
            expression.dropLast(1) + label
          } else {
            expression + label
          }
          resultText = expression
        }
      }
      "." -> {
        if (justEvaluated) {
          expression = "0."
          justEvaluated = false
        } else {
          val lastSegment = expression.split('+', '−', '×', '÷', '(', '^').lastOrNull() ?: ""
          if (!lastSegment.contains('.')) {
            expression += if (lastSegment.isEmpty()) "0." else "."
          }
        }
        resultText = expression
      }
      // Scientific keys
      "sin" -> appendToken("sin(", replaceAfterEquals = true)
      "cos" -> appendToken("cos(", replaceAfterEquals = true)
      "tan" -> appendToken("tan(", replaceAfterEquals = true)
      "sin⁻¹" -> appendToken("asin(", replaceAfterEquals = true)
      "cos⁻¹" -> appendToken("acos(", replaceAfterEquals = true)
      "tan⁻¹" -> appendToken("atan(", replaceAfterEquals = true)
      "ln" -> appendToken("ln(", replaceAfterEquals = true)
      "log" -> appendToken("log(", replaceAfterEquals = true)
      "exp" -> appendToken("exp(", replaceAfterEquals = true)
      "abs" -> appendToken("abs(", replaceAfterEquals = true)
      "√" -> appendToken("√(", replaceAfterEquals = true)
      "x²" -> {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "^2"
          resultText = expression
        }
      }
      "xʸ" -> {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "^"
          resultText = expression
        }
      }
      "x!" -> {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "!"
          resultText = expression
        }
      }
      "π" -> appendToken("π", replaceAfterEquals = true)
      "e" -> appendToken("e", replaceAfterEquals = true)
      else -> appendToken(label, replaceAfterEquals = true)
    }
  }

  val mainRows = remember {
    listOf(
      listOf(
        CalcButton("AC", ButtonStyle.Function, "All Clear"),
        CalcButton("( )", ButtonStyle.Function, "Parentheses"),
        CalcButton("%", ButtonStyle.Function, "Percent"),
        CalcButton("÷", ButtonStyle.Operator, "Divide")
      ),
      listOf(
        CalcButton("7", ButtonStyle.Number),
        CalcButton("8", ButtonStyle.Number),
        CalcButton("9", ButtonStyle.Number),
        CalcButton("×", ButtonStyle.Operator, "Multiply")
      ),
      listOf(
        CalcButton("4", ButtonStyle.Number),
        CalcButton("5", ButtonStyle.Number),
        CalcButton("6", ButtonStyle.Number),
        CalcButton("−", ButtonStyle.Operator, "Subtract")
      ),
      listOf(
        CalcButton("1", ButtonStyle.Number),
        CalcButton("2", ButtonStyle.Number),
        CalcButton("3", ButtonStyle.Number),
        CalcButton("+", ButtonStyle.Operator, "Add")
      ),
      listOf(
        CalcButton("0", ButtonStyle.Number),
        CalcButton(".", ButtonStyle.Number, "Decimal point"),
        CalcButton("⌫", ButtonStyle.Function, "Backspace"),
        CalcButton("=", ButtonStyle.Equals, "Equals")
      )
    )
  }

  val sciRow1 = remember(isSecondSci) {
    if (isSecondSci) listOf("sin⁻¹", "cos⁻¹", "tan⁻¹", "exp", "abs")
    else listOf("sin", "cos", "tan", "ln", "log")
  }
  val sciRow2 = remember { listOf("√", "x²", "xʸ", "π", "e", "x!") }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .padding(bottom = 14.dp, top = 4.dp)
  ) {
    val compactHeight = maxHeight < 640.dp
    val keyGap = if (compactHeight) 8.dp else 10.dp
    val buttonMaxHeight = if (showScientific) {
      if (compactHeight) 56.dp else 66.dp
    } else {
      if (compactHeight) 68.dp else 78.dp
    }

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Bottom
    ) {
      // Display Panel (flexible upper area, keeping keys comfortably in thumb zone)
      GlassDisplayPanel(
        expression = expression,
        resultText = resultText,
        preview = preview,
        hasMemory = preferences.hasMemory,
        memoryFormatted = CalculatorEngine.formatNumber(preferences.memoryValue),
        onSwipeBackspace = {
          if (expression.isNotEmpty() || resultText != "0") {
            haptics.tap()
            handleBackspace()
          }
        },
        onCopy = {
          val toCopy = if (justEvaluated || preview == null) resultText else preview
          haptics.operator()
          clipboard.setText(AnnotatedString(toCopy))
          onToast("Copied $toCopy")
        },
        onPaste = {
          val raw = clipboard.getText()?.text?.trim().orEmpty()
          val sanitized = raw.filter { it.isDigit() || it in "+-*/.()×÷−^%πe" }
          if (sanitized.isNotEmpty()) {
            haptics.operator()
            expression = if (justEvaluated) sanitized else expression + sanitized
            justEvaluated = false
            resultText = expression
            onToast("Pasted")
          } else {
            onToast("Nothing numeric to paste")
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .heightIn(min = 120.dp)
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Utility strip: Memory (MC, MR, M+, M-) + Scientific toggle + DEG/RAD
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        UtilityChip(
          label = "MC",
          enabled = preferences.hasMemory,
          onClick = {
            haptics.action()
            onUpdatePreferences(preferences.copy(memoryValue = 0.0, hasMemory = false))
            onToast("Memory cleared")
          }
        )
        UtilityChip(
          label = "MR",
          enabled = preferences.hasMemory,
          onClick = {
            if (preferences.hasMemory) {
              haptics.tap()
              val memText = CalculatorEngine.formatNumber(preferences.memoryValue)
              expression = if (justEvaluated) memText else expression + memText
              justEvaluated = false
              resultText = expression
            }
          }
        )
        UtilityChip(
          label = "M+",
          enabled = true,
          onClick = {
            val v = currentNumericValue()
            if (v != null) {
              haptics.operator()
              val next = preferences.memoryValue + v
              onUpdatePreferences(preferences.copy(memoryValue = next, hasMemory = true))
              onToast("M = ${CalculatorEngine.formatNumber(next)}")
            }
          }
        )
        UtilityChip(
          label = "M−",
          enabled = true,
          onClick = {
            val v = currentNumericValue()
            if (v != null) {
              haptics.operator()
              val next = preferences.memoryValue - v
              onUpdatePreferences(preferences.copy(memoryValue = next, hasMemory = true))
              onToast("M = ${CalculatorEngine.formatNumber(next)}")
            }
          }
        )
        Spacer(modifier = Modifier.width(2.dp))
        UtilityChip(
          label = if (showScientific) "f(x) •" else "f(x)",
          active = showScientific,
          enabled = true,
          onClick = {
            haptics.operator()
            showScientific = !showScientific
          }
        )
        if (showScientific) {
          UtilityChip(
            label = preferences.angleUnit.name,
            active = false,
            enabled = true,
            onClick = {
              haptics.tap()
              val next = if (preferences.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
              onUpdatePreferences(preferences.copy(angleUnit = next))
              onToast("Angle mode: ${next.name}")
            }
          )
        }
      }

      // Collapsible Scientific Keypad
      AnimatedVisibility(
        visible = showScientific,
        enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
        exit = shrinkVertically() + fadeOut()
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            SciKeyButton(
              label = "2nd",
              active = isSecondSci,
              onClick = {
                haptics.tap()
                isSecondSci = !isSecondSci
              },
              modifier = Modifier.weight(1f)
            )
            sciRow1.forEach { sci ->
              SciKeyButton(
                label = sci,
                active = false,
                onClick = {
                  haptics.operator()
                  onKeyPress(sci)
                },
                modifier = Modifier.weight(1f)
              )
            }
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            sciRow2.forEach { sci ->
              SciKeyButton(
                label = sci,
                active = false,
                onClick = {
                  haptics.operator()
                  onKeyPress(sci)
                },
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Main 5x4 Keypad with Material Expressive Spring Physics
      Column(
        verticalArrangement = Arrangement.spacedBy(keyGap),
        modifier = Modifier.fillMaxWidth()
      ) {
        mainRows.forEach { row ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(keyGap),
            modifier = Modifier.fillMaxWidth()
          ) {
            row.forEach { btn ->
              ExpressiveCalcButton(
                label = btn.label,
                style = btn.style,
                contentDesc = btn.contentDesc,
                onClick = {
                  when (btn.style) {
                    ButtonStyle.Number -> haptics.tap()
                    ButtonStyle.Operator -> haptics.operator()
                    ButtonStyle.Function -> {
                      if (btn.label == "AC") haptics.action() else haptics.operator()
                    }
                    ButtonStyle.Equals -> haptics.action()
                  }
                  onKeyPress(btn.label)
                },
                modifier = Modifier
                  .weight(1f)
                  .height(buttonMaxHeight)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LiquidAmbientBackground(
  orbColors: List<Color>,
  isDark: Boolean
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ambient_orbs")
  val phase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 18000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "orb_phase"
  )
  val alphaBoost = if (isDark) 0.45f else 0.30f

  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    val c1 = Offset(
      x = w * (0.20f + 0.07f * cos(phase)),
      y = h * (0.16f + 0.05f * sin(phase))
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(orbColors[0].copy(alpha = alphaBoost), Color.Transparent),
        center = c1,
        radius = w * 0.68f
      ),
      radius = w * 0.68f,
      center = c1
    )

    val c2 = Offset(
      x = w * (0.85f + 0.06f * sin(phase * 1.1f)),
      y = h * (0.45f + 0.07f * cos(phase * 0.8f))
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(orbColors[1].copy(alpha = alphaBoost * 0.9f), Color.Transparent),
        center = c2,
        radius = w * 0.72f
      ),
      radius = w * 0.72f,
      center = c2
    )

    val c3 = Offset(
      x = w * (0.26f + 0.08f * sin(phase * 0.9f)),
      y = h * (0.85f + 0.04f * cos(phase * 1.1f))
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(orbColors[2].copy(alpha = alphaBoost * 0.75f), Color.Transparent),
        center = c3,
        radius = w * 0.65f
      ),
      radius = w * 0.65f,
      center = c3
    )
  }
}

@Composable
private fun GlassDisplayPanel(
  expression: String,
  resultText: String,
  preview: String?,
  hasMemory: Boolean,
  memoryFormatted: String,
  onSwipeBackspace: () -> Unit,
  onCopy: () -> Unit,
  onPaste: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val shape = RoundedCornerShape(palette.panelCornerRadius)
  val glassFill = Brush.linearGradient(
    colors = listOf(palette.panelFillTop, palette.panelFillBottom),
    start = Offset.Zero,
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )
  val borderBrush = Brush.linearGradient(
    colors = listOf(palette.panelBorderTop, palette.panelBorderBottom)
  )

  var dragAccum by remember { mutableFloatStateOf(0f) }

  Box(
    modifier = modifier
      .clip(shape)
      .background(glassFill)
      .border(palette.panelBorderWidth, borderBrush, shape)
      .pointerInput(Unit) {
        detectHorizontalDragGestures(
          onDragStart = { dragAccum = 0f },
          onHorizontalDrag = { _, dragAmount ->
            dragAccum += dragAmount
            if (abs(dragAccum) > 72f) {
              onSwipeBackspace()
              dragAccum = 0f
            }
          }
        )
      }
      .padding(horizontal = 20.dp, vertical = 14.dp)
  ) {
    // Top row inside display: memory badge + copy/paste actions
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (hasMemory) {
        Box(
          modifier = Modifier
            .clip(CircleShape)
            .background(palette.accentSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Text(
            text = "M  $memoryFormatted",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      } else {
        Text(
          text = "Swipe to delete",
          fontSize = 10.sp,
          color = palette.textMuted.copy(alpha = 0.65f)
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SmallDisplayIconBtn(icon = AppIcons.Copy, desc = "Copy result", onClick = onCopy)
        SmallDisplayIconBtn(icon = AppIcons.Paste, desc = "Paste number", onClick = onPaste)
      }
    }

    // Bottom-aligned calculation output
    Column(
      horizontalAlignment = Alignment.End,
      verticalArrangement = Arrangement.Bottom,
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomEnd)
    ) {
      if (expression.isNotEmpty() && expression != resultText) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState(), reverseScrolling = true),
          horizontalArrangement = Arrangement.End
        ) {
          Text(
            text = expression,
            color = palette.textSecondary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Light,
            maxLines = 1
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
      }

      val fontSize = when {
        resultText.length > 14 -> 30.sp
        resultText.length > 10 -> 38.sp
        resultText.length > 7 -> 46.sp
        else -> 54.sp
      }

      Text(
        text = resultText,
        color = palette.textPrimary,
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.End,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = (fontSize.value + 4f).sp
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = preview?.let { "= $it" } ?: "",
        color = palette.accent,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun SmallDisplayIconBtn(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  desc: String,
  onClick: () -> Unit
) {
  val palette = LocalCalcPalette.current
  Box(
    modifier = Modifier
      .size(30.dp)
      .clip(CircleShape)
      .background(palette.pillTrack)
      .clickable(onClick = onClick)
      .semantics { contentDescription = desc },
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = palette.textSecondary,
      modifier = Modifier.size(15.dp)
    )
  }
}

@Composable
private fun UtilityChip(
  label: String,
  enabled: Boolean,
  active: Boolean = false,
  onClick: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val bg = when {
    active -> palette.accentSoft
    else -> palette.pillTrack
  }
  val fg = when {
    !enabled -> palette.textMuted.copy(alpha = 0.45f)
    active -> palette.accent
    else -> palette.textSecondary
  }
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bg)
      .border(
        width = if (active) 1.dp else 0.7.dp,
        color = if (active) palette.accent else palette.divider,
        shape = RoundedCornerShape(12.dp)
      )
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 7.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      fontSize = 12.sp,
      fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
      color = fg
    )
  }
}

@Composable
private fun SciKeyButton(
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "sci_scale"
  )
  Box(
    modifier = modifier
      .height(38.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(14.dp))
      .background(if (active) palette.accentSoft else palette.pillTrack)
      .border(
        width = 0.8.dp,
        color = if (active) palette.accent else palette.divider,
        shape = RoundedCornerShape(14.dp)
      )
      .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      fontSize = 12.sp,
      fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
      color = if (active) palette.accent else palette.textFunction,
      maxLines = 1
    )
  }
}

@Composable
private fun ExpressiveCalcButton(
  label: String,
  style: ButtonStyle,
  contentDesc: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  // Material Expressive spring deformation: scale + morphing corner radius
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.92f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium
    ),
    label = "btn_scale"
  )
  val cornerRadius: Dp by animateDpAsState(
    targetValue = if (isPressed) (palette.keyCornerRadius + 10.dp).coerceAtMost(38.dp) else palette.keyCornerRadius,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "btn_corner"
  )

  val shape = RoundedCornerShape(cornerRadius)

  val (topColor, bottomColor) = when (style) {
    ButtonStyle.Number -> palette.numberKeyFillTop to palette.numberKeyFillBottom
    ButtonStyle.Function -> palette.functionKeyFillTop to palette.functionKeyFillBottom
    ButtonStyle.Operator -> palette.operatorKeyFillTop to palette.operatorKeyFillBottom
    ButtonStyle.Equals -> palette.equalsKeyFillTop to palette.equalsKeyFillBottom
  }

  val pressBoost = if (isPressed) (if (palette.isDark) 0.14f else 0.10f) else 0f

  val fillBrush = Brush.linearGradient(
    colors = listOf(
      topColor.copy(alpha = (topColor.alpha + pressBoost).coerceAtMost(1f)),
      bottomColor.copy(alpha = (bottomColor.alpha + pressBoost * 0.6f).coerceAtMost(1f))
    ),
    start = Offset.Zero,
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )

  val borderBrush = Brush.linearGradient(
    colors = listOf(
      palette.keyBorderTop.copy(alpha = (palette.keyBorderTop.alpha + pressBoost).coerceAtMost(1f)),
      palette.keyBorderBottom
    )
  )

  val textColor = when (style) {
    ButtonStyle.Equals -> palette.textOnEquals
    ButtonStyle.Operator -> palette.textOperator
    ButtonStyle.Function -> palette.textFunction
    ButtonStyle.Number -> palette.textPrimary
  }

  Box(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(shape)
      .background(fillBrush)
      .then(
        if (palette.keyBorderWidth > 0.dp) {
          Modifier.border(palette.keyBorderWidth, borderBrush, shape)
        } else {
          Modifier
        }
      )
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      )
      .semantics { contentDescription = contentDesc },
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      color = textColor,
      fontSize = when {
        label.length >= 3 -> 19.sp
        style == ButtonStyle.Operator || style == ButtonStyle.Equals -> 28.sp
        else -> 25.sp
      },
      fontWeight = when (style) {
        ButtonStyle.Equals, ButtonStyle.Operator -> FontWeight.SemiBold
        ButtonStyle.Function -> FontWeight.Medium
        ButtonStyle.Number -> FontWeight.Normal
      }
    )
  }
}
