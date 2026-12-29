package com.example.liquidglasscalculator.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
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
  var pendingRestore by remember { mutableStateOf<HistoryEntry?>(null) }
  var auroraBoost by remember { mutableStateOf(false) }

  val isOverlayOpen = showHistorySheet || showSettingsSheet

  // Coordinated layered depth scale when History or Settings glides open
  val contentScale by animateFloatAsState(
    targetValue = if (isOverlayOpen) 0.955f else 1f,
    animationSpec = AppMotion.spatialSpring(),
    label = "depth_scale"
  )
  val contentAlpha by animateFloatAsState(
    targetValue = if (isOverlayOpen) 0.86f else 1f,
    animationSpec = AppMotion.quickFade(),
    label = "depth_alpha"
  )

  LaunchedEffect(toastMessage) {
    if (toastMessage != null) {
      delay(2000)
      toastMessage = null
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background)
  ) {
    // GPU-cached ambient orbs (zero recomposition per frame!)
    if (palette.showAmbientOrbs && palette.orbColors.size >= 3) {
      LiquidAmbientBackground(
        orbColors = palette.orbColors,
        isDark = palette.isDark,
        boosted = auroraBoost
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          scaleX = contentScale
          scaleY = contentScale
          alpha = contentAlpha
        }
        .systemBarsPadding()
    ) {
      TopHeaderBar(
        currentPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
        selectedTab = pagerState.currentPage,
        hasHistory = history.isNotEmpty(),
        onSelectTab = { index ->
          haptics.tap()
          scope.launch {
            pagerState.animateScrollToPage(
              page = index,
              animationSpec = AppMotion.spatialSpring()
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
            onOpenHistory = {
              haptics.tap()
              showHistorySheet = true
            },
            onToggleAuroraBoost = {
              haptics.action()
              auroraBoost = !auroraBoost
              toastMessage = if (auroraBoost) "Aurora Boost ON" else "Aurora Boost OFF"
            },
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
      enter = slideInVertically(AppMotion.expressiveSpring()) { -it / 2 } + fadeIn(AppMotion.quickFade()),
      exit = slideOutVertically { -it / 2 } + fadeOut(AppMotion.quickFade()),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .systemBarsPadding()
        .padding(top = 60.dp)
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
      onInsertResult = { entry ->
        pendingRestore = entry
        showHistorySheet = false
        scope.launch {
          pagerState.animateScrollToPage(0, animationSpec = AppMotion.spatialSpring())
        }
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
  currentPosition: () -> Float,
  selectedTab: Int,
  hasHistory: Boolean,
  onSelectTab: (Int) -> Unit,
  onOpenHistory: () -> Unit,
  onOpenSettings: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val tabWidth = 92.dp
  val tabHeight = 32.dp
  val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Live-tracking sliding capsule switcher (runs on GPU graphicsLayer at 90/120Hz!)
    Box(
      modifier = Modifier
        .height(tabHeight + 8.dp)
        .clip(CircleShape)
        .background(palette.pillTrack)
        .border(0.8.dp, palette.divider, CircleShape)
        .padding(4.dp)
    ) {
      // Sliding active capsule
      Box(
        modifier = Modifier
          .width(tabWidth)
          .fillMaxHeight()
          .graphicsLayer {
            translationX = currentPosition().coerceIn(0f, 1f) * tabWidthPx
          }
          .clip(CircleShape)
          .background(palette.pillActive)
          .border(0.6.dp, palette.panelBorderTop.copy(alpha = 0.45f), CircleShape)
      )

      Row(modifier = Modifier.fillMaxHeight()) {
        listOf(0 to "Calculator", 1 to "EMI").forEach { (index, title) ->
          val selected = selectedTab == index
          val fg by animateColorAsState(
            targetValue = if (selected) palette.pillTextActive else palette.pillTextInactive,
            animationSpec = AppMotion.colorTransition(),
            label = "tab_fg"
          )
          Box(
            modifier = Modifier
              .width(tabWidth)
              .fillMaxHeight()
              .clip(CircleShape)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
              ) { onSelectTab(index) },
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
    }

    // Right Icon Actions
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      HeaderCircleButton(
        icon = AppIcons.History,
        contentDesc = "Open calculation history",
        showBadge = hasHistory,
        onClick = onOpenHistory
      )
      HeaderCircleButton(
        icon = AppIcons.Settings,
        contentDesc = "Open settings and themes",
        showBadge = false,
        onClick = onOpenSettings
      )
    }
  }
}

@Composable
private fun HeaderCircleButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDesc: String,
  showBadge: Boolean,
  onClick: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.88f else 1f,
    animationSpec = AppMotion.tactileSpring(),
    label = "header_btn_scale"
  )

  Box(
    modifier = Modifier
      .size(38.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(CircleShape)
      .background(palette.pillTrack)
      .border(0.8.dp, palette.divider, CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      )
      .semantics { contentDescription = contentDesc },
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = palette.textPrimary,
      modifier = Modifier.size(19.dp)
    )
    if (showBadge) {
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
}

@Composable
private fun CalculatorTab(
  preferences: AppPreferences,
  haptics: AppHaptics,
  pendingRestore: HistoryEntry?,
  onConsumeRestore: () -> Unit,
  onUpdatePreferences: (AppPreferences) -> Unit,
  onAddHistory: (HistoryEntry) -> Unit,
  onOpenHistory: () -> Unit,
  onToggleAuroraBoost: () -> Unit,
  onToast: (String) -> Unit
) {
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current

  var expression by remember { mutableStateOf("") }
  var resultText by remember { mutableStateOf("0") }
  var justEvaluated by remember { mutableStateOf(false) }
  var evalPulse by remember { mutableIntStateOf(0) }
  var showScientific by remember { mutableStateOf(false) }
  var isSecondSci by remember { mutableStateOf(false) }

  LaunchedEffect(pendingRestore) {
    if (pendingRestore != null) {
      val rawResult = pendingRestore.result.trim()
      if (justEvaluated || expression.isBlank() || expression == "0") {
        // No active partial expression — insert result cleanly
        expression = rawResult
      } else {
        // Preserve existing expression, operators, numbers, and parentheses!
        val lastChar = expression.trimEnd().lastOrNull()
        val isAfterOperator = lastChar in listOf('+', '−', '×', '÷', '-', '*', '/', '^', '(')
        val formattedInsert = if (rawResult.startsWith("-") && isAfterOperator) {
          "($rawResult)"
        } else {
          rawResult
        }
        expression += formattedInsert
      }
      justEvaluated = false
      resultText = expression.ifEmpty { "0" }
      onConsumeRestore()
      onToast("Inserted $rawResult")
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
          evalPulse++
          when (evaluated) {
            "42" -> onToast("The answer to everything")
            "777" -> onToast("Lucky prism!")
            "1337" -> onToast("Elite math unlocked")
            "314159" -> onToast("Pi vibes")
          }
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
    val targetButtonHeight = if (showScientific) {
      if (compactHeight) 56.dp else 66.dp
    } else {
      if (compactHeight) 68.dp else 78.dp
    }
    val buttonMaxHeight by animateDpAsState(
      targetValue = targetButtonHeight,
      animationSpec = AppMotion.dpSpring(),
      label = "keypad_height"
    )

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Bottom
    ) {
      GlassDisplayPanel(
        expression = expression,
        resultText = resultText,
        preview = preview,
        justEvaluated = justEvaluated,
        evalPulse = evalPulse,
        hasMemory = preferences.hasMemory,
        memoryFormatted = CalculatorEngine.formatNumber(preferences.memoryValue),
        onSwipeBackspace = {
          if (expression.isNotEmpty() || resultText != "0") {
            haptics.tap()
            handleBackspace()
          }
        },
        onOpenHistory = onOpenHistory,
        onToggleAuroraBoost = onToggleAuroraBoost,
        onSpectrumPulse = {
          haptics.action()
          evalPulse++
          onToast("Prism Mode: Spectrum Pulse")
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
        AnimatedVisibility(
          visible = showScientific,
          enter = fadeIn(AppMotion.quickFade()) + scaleIn(AppMotion.tactileSpring(), initialScale = 0.85f),
          exit = fadeOut(AppMotion.quickFade())
        ) {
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

      // Pre-composed scientific panel: warm from launch so the VERY FIRST tap on f(x)
      // has zero composition/allocation spike and runs smoothly at 90/120Hz!
      val sciReveal by animateFloatAsState(
        targetValue = if (showScientific) 1f else 0f,
        animationSpec = AppMotion.spatialSpring(),
        label = "sci_reveal"
      )

      Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clipToBounds()
          .layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val progress = sciReveal.coerceIn(0f, 1f)
            val currentHeight = (placeable.height * progress).roundToInt()
            layout(placeable.width, currentHeight) {
              if (currentHeight > 0) {
                placeable.placeRelative(0, 0)
              }
            }
          }
          .graphicsLayer {
            val p = sciReveal.coerceIn(0f, 1f)
            alpha = p
            translationY = (1f - p) * -18f
          }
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

      Spacer(modifier = Modifier.height(10.dp))

      // Pull-down-to-open-History on the entire number pad area.
      // Observes PointerEventPass.Initial so normal taps & rapid presses are NEVER blocked,
      // yields to HorizontalPager on horizontal drags (swipe to EMI), and cancels the button
      // press cleanly once a deliberate vertical downward pull exceeds touchSlop.
      val density = LocalDensity.current
      val triggerPx = with(density) { 68.dp.toPx() }
      val keypadPullOffset = remember { Animatable(0f) }
      val keypadScope = rememberCoroutineScope()
      val currentOnOpenHistory by androidx.compose.runtime.rememberUpdatedState(onOpenHistory)

      Column(
        verticalArrangement = Arrangement.spacedBy(keyGap),
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            translationY = keypadPullOffset.value
          }
          .pointerInput(Unit) {
            val touchSlop = viewConfiguration.touchSlop
            awaitEachGesture {
              val down = awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial
              )
              val startPos = down.position
              var gestureMode = 0 // 0=undecided, 1=pull-down-history, 2=yield-horizontal
              var maxPull = 0f
              var triggered = false

              while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                  if (gestureMode == 1 && !triggered && maxPull > triggerPx * 0.72f) {
                    currentOnOpenHistory()
                  }
                  if (keypadPullOffset.value != 0f) {
                    keypadScope.launch {
                      keypadPullOffset.animateTo(0f, AppMotion.spatialSpring())
                    }
                  }
                  break
                }

                val dx = change.position.x - startPos.x
                val dy = change.position.y - startPos.y

                if (gestureMode == 0) {
                  if (abs(dx) > touchSlop && abs(dx) > abs(dy) * 1.15f) {
                    gestureMode = 2 // Horizontal swipe — yield to EMI pager
                  } else if (dy > touchSlop && dy > abs(dx) * 1.35f) {
                    gestureMode = 1 // Deliberate downward pull — open History!
                  }
                }

                if (gestureMode == 1) {
                  change.consume() // Cancels underlying button tap cleanly
                  val pull = dy.coerceAtLeast(0f)
                  maxPull = maxOf(maxPull, pull)
                  val damped = (pull * 0.34f).coerceAtMost(48f)
                  keypadScope.launch { keypadPullOffset.snapTo(damped) }
                  if (!triggered && pull > triggerPx * 1.35f) {
                    triggered = true
                    currentOnOpenHistory()
                  }
                }
              }
            }
          }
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
                onPressHaptic = {
                  when (btn.style) {
                    ButtonStyle.Number -> haptics.tap()
                    ButtonStyle.Operator -> haptics.operator()
                    ButtonStyle.Function -> {
                      if (btn.label == "AC") haptics.action() else haptics.operator()
                    }
                    ButtonStyle.Equals -> haptics.action()
                  }
                },
                onClick = { onKeyPress(btn.label) },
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

/**
 * GPU-friendly animated aurora background.
 * Pre-renders radial gradients once via drawWithCache and translates each orb solely
 * inside graphicsLayer {} so animation runs smoothly on the RenderThread at 90/120Hz
 * with zero per-frame Compose recompositions or Brush allocations.
 */
@Composable
private fun LiquidAmbientBackground(
  orbColors: List<Color>,
  isDark: Boolean,
  boosted: Boolean = false
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ambient_orbs")
  val cycleMs = if (boosted) 7000 else 20000
  val phaseState = infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = cycleMs, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "orb_phase"
  )
  val alphaBoost = when {
    boosted && isDark -> 0.62f
    boosted -> 0.44f
    isDark -> 0.44f
    else -> 0.28f
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // Orb 1 — top-left
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val p = phaseState.value
          translationX = size.width * (0.06f * cos(p))
          translationY = size.height * (0.045f * sin(p))
        }
        .drawWithCache {
          val center = Offset(size.width * 0.20f, size.height * 0.16f)
          val radius = size.width * 0.68f
          val brush = Brush.radialGradient(
            colors = listOf(orbColors[0].copy(alpha = alphaBoost), Color.Transparent),
            center = center,
            radius = radius
          )
          onDrawBehind {
            drawCircle(brush = brush, radius = radius, center = center)
          }
        }
    )

    // Orb 2 — middle-right
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val p = phaseState.value
          translationX = size.width * (0.055f * sin(p * 1.1f))
          translationY = size.height * (0.06f * cos(p * 0.8f))
        }
        .drawWithCache {
          val center = Offset(size.width * 0.84f, size.height * 0.46f)
          val radius = size.width * 0.72f
          val brush = Brush.radialGradient(
            colors = listOf(orbColors[1].copy(alpha = alphaBoost * 0.88f), Color.Transparent),
            center = center,
            radius = radius
          )
          onDrawBehind {
            drawCircle(brush = brush, radius = radius, center = center)
          }
        }
    )

    // Orb 3 — bottom-left
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val p = phaseState.value
          translationX = size.width * (0.065f * sin(p * 0.9f))
          translationY = size.height * (0.04f * cos(p * 1.1f))
        }
        .drawWithCache {
          val center = Offset(size.width * 0.26f, size.height * 0.85f)
          val radius = size.width * 0.66f
          val brush = Brush.radialGradient(
            colors = listOf(orbColors[2].copy(alpha = alphaBoost * 0.72f), Color.Transparent),
            center = center,
            radius = radius
          )
          onDrawBehind {
            drawCircle(brush = brush, radius = radius, center = center)
          }
        }
    )
  }
}

@Composable
private fun GlassDisplayPanel(
  expression: String,
  resultText: String,
  preview: String?,
  justEvaluated: Boolean,
  evalPulse: Int,
  hasMemory: Boolean,
  memoryFormatted: String,
  onSwipeBackspace: () -> Unit,
  onOpenHistory: () -> Unit,
  onToggleAuroraBoost: () -> Unit,
  onSpectrumPulse: () -> Unit,
  onCopy: () -> Unit,
  onPaste: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val shape = RoundedCornerShape(palette.panelCornerRadius)
  val shimmerProgress = remember { Animatable(0f) }

  LaunchedEffect(evalPulse) {
    if (evalPulse > 0) {
      shimmerProgress.snapTo(0f)
      shimmerProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = AppMotion.EmphasizedEasing)
      )
    }
  }

  var horizAccum by remember { mutableFloatStateOf(0f) }
  var pullAccum by remember { mutableFloatStateOf(0f) }
  var lockedAxis by remember { mutableIntStateOf(0) } // 0=none, 1=horizontal, 2=vertical-down
  var historyTriggered by remember { mutableStateOf(false) }

  val pullVisualOffset by animateFloatAsState(
    targetValue = if (lockedAxis == 2) (pullAccum * 0.35f).coerceIn(0f, 52f) else 0f,
    animationSpec = AppMotion.spatialSpring(),
    label = "pull_history_offset"
  )
  val handleHighlight = (pullAccum / 140f).coerceIn(0f, 1f)

  Box(
    modifier = modifier
      .graphicsLayer {
        translationY = pullVisualOffset
      }
      .clip(shape)
      .drawWithCache {
        val fillBrush = Brush.linearGradient(
          colors = listOf(palette.panelFillTop, palette.panelFillBottom),
          start = Offset.Zero,
          end = Offset(size.width, size.height)
        )
        val sheenBrush = Brush.linearGradient(
          colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.30f),
            Color.Transparent
          ),
          start = Offset.Zero,
          end = Offset(size.width * 0.6f, size.height * 0.45f)
        )
        val borderBrush = Brush.linearGradient(
          colors = listOf(palette.panelBorderTop, palette.panelBorderBottom),
          start = Offset.Zero,
          end = Offset(size.width, size.height)
        )
        val cr = CornerRadius(palette.panelCornerRadius.toPx())
        val strokeW = palette.panelBorderWidth.toPx()

        onDrawBehind {
          drawRoundRect(brush = fillBrush, cornerRadius = cr)
          drawRoundRect(brush = sheenBrush, cornerRadius = cr)
          if (strokeW > 0f) {
            drawRoundRect(
              brush = borderBrush,
              cornerRadius = cr,
              style = Stroke(width = strokeW)
            )
          }
          val p = shimmerProgress.value
          if (p > 0f && p < 1f) {
            val sweepX = size.width * (p * 1.6f - 0.3f)
            val sweepAlpha = (1f - abs(p - 0.5f) * 2f) * (if (palette.isDark) 0.22f else 0.32f)
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(
                  Color.Transparent,
                  palette.accent.copy(alpha = sweepAlpha),
                  Color.Transparent
                ),
                start = Offset(sweepX - size.width * 0.25f, 0f),
                end = Offset(sweepX + size.width * 0.25f, size.height)
              )
            )
          }
        }
      }
      .pointerInput(Unit) {
        var tapCount = 0
        var lastTapTime = 0L
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          val now = System.currentTimeMillis()
          tapCount = if (now - lastTapTime < 550L) tapCount + 1 else 1
          lastTapTime = now
          if (tapCount >= 7) {
            tapCount = 0
            onSpectrumPulse()
          }
        }
      }
      .pointerInput(Unit) {
        var upAccum = 0f
        detectDragGestures(
          onDragStart = {
            horizAccum = 0f
            pullAccum = 0f
            upAccum = 0f
            lockedAxis = 0
            historyTriggered = false
          },
          onDragEnd = {
            if (lockedAxis == 2 && !historyTriggered && pullAccum > 130f) {
              onOpenHistory()
            } else if (lockedAxis == 3 && upAccum > 110f) {
              onToggleAuroraBoost()
            }
            horizAccum = 0f
            pullAccum = 0f
            upAccum = 0f
            lockedAxis = 0
            historyTriggered = false
          },
          onDragCancel = {
            horizAccum = 0f
            pullAccum = 0f
            upAccum = 0f
            lockedAxis = 0
            historyTriggered = false
          },
          onDrag = { _, dragAmount ->
            if (lockedAxis == 0) {
              when {
                abs(dragAmount.x) > abs(dragAmount.y) + 2f -> lockedAxis = 1
                dragAmount.y > abs(dragAmount.x) + 2f -> lockedAxis = 2
                dragAmount.y < -(abs(dragAmount.x) + 2f) -> lockedAxis = 3
              }
            }
            when (lockedAxis) {
              1 -> {
                horizAccum += dragAmount.x
                if (abs(horizAccum) > 72f) {
                  onSwipeBackspace()
                  horizAccum = 0f
                }
              }
              2 -> {
                pullAccum = (pullAccum + dragAmount.y).coerceAtLeast(0f)
                if (!historyTriggered && pullAccum > 180f) {
                  historyTriggered = true
                  onOpenHistory()
                }
              }
              3 -> {
                upAccum = (upAccum - dragAmount.y).coerceAtLeast(0f)
              }
            }
          }
        )
      }
      .padding(horizontal = 20.dp, vertical = 14.dp)
  ) {
    // Subtle top pull-down cue bar for History
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .width(36.dp + (18.dp * handleHighlight))
        .height(4.dp)
        .clip(CircleShape)
        .background(
          if (handleHighlight > 0.2f) palette.accent.copy(alpha = 0.4f + 0.6f * handleHighlight)
          else palette.textMuted.copy(alpha = 0.30f)
        )
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 12.dp)
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      AnimatedContent(
        targetState = hasMemory,
        transitionSpec = { fadeIn(AppMotion.quickFade()) togetherWith fadeOut(AppMotion.quickFade()) },
        label = "memory_badge"
      ) { mem ->
        if (mem) {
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
            text = if (pullAccum > 20f) "Release for history" else "Pull down for history",
            fontSize = 10.sp,
            color = if (pullAccum > 20f) palette.accent else palette.textMuted.copy(alpha = 0.68f)
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SmallDisplayIconBtn(icon = AppIcons.Copy, desc = "Copy result", onClick = onCopy)
        SmallDisplayIconBtn(icon = AppIcons.Paste, desc = "Paste number", onClick = onPaste)
      }
    }

    Column(
      horizontalAlignment = Alignment.End,
      verticalArrangement = Arrangement.Bottom,
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomEnd)
    ) {
      AnimatedVisibility(
        visible = expression.isNotEmpty() && expression != resultText,
        enter = fadeIn(AppMotion.quickFade()) + expandVertically(),
        exit = fadeOut(AppMotion.quickFade()) + shrinkVertically()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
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
      }

      val fontSize = when {
        resultText.length > 14 -> 30.sp
        resultText.length > 10 -> 38.sp
        resultText.length > 7 -> 46.sp
        else -> 54.sp
      }

      // Smooth animated result transitions (spring slide on '=' evaluate, crisp fade on typing)
      AnimatedContent(
        targetState = Triple(resultText, justEvaluated, evalPulse),
        transitionSpec = {
          if (targetState.second && targetState.third != initialState.third) {
            (slideInVertically(AppMotion.expressiveSpring()) { it / 3 } +
              scaleIn(AppMotion.expressiveSpring(), initialScale = 0.90f) +
              fadeIn(AppMotion.quickFade()))
              .togetherWith(fadeOut(AppMotion.quickFade()))
          } else {
            fadeIn(tween(90, easing = AppMotion.EmphasizedEasing))
              .togetherWith(fadeOut(tween(60, easing = AppMotion.EmphasizedEasing)))
          }
        },
        label = "result_text_anim"
      ) { (text, _, _) ->
        Text(
          text = text,
          color = palette.textPrimary,
          fontSize = fontSize,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.End,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          lineHeight = (fontSize.value + 4f).sp
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      AnimatedVisibility(
        visible = preview != null,
        enter = fadeIn(AppMotion.quickFade()) + slideInVertically { it / 2 },
        exit = fadeOut(AppMotion.quickFade())
      ) {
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
}

@Composable
private fun SmallDisplayIconBtn(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  desc: String,
  onClick: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.86f else 1f,
    animationSpec = AppMotion.tactileSpring(),
    label = "small_btn_scale"
  )
  Box(
    modifier = Modifier
      .size(30.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(CircleShape)
      .background(palette.pillTrack)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      )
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
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.92f else 1f,
    animationSpec = AppMotion.tactileSpring(),
    label = "chip_scale"
  )
  val bg by animateColorAsState(
    targetValue = if (active) palette.accentSoft else palette.pillTrack,
    animationSpec = AppMotion.colorTransition(),
    label = "chip_bg"
  )
  val fg = when {
    !enabled -> palette.textMuted.copy(alpha = 0.45f)
    active -> palette.accent
    else -> palette.textSecondary
  }
  Box(
    modifier = Modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(12.dp))
      .background(bg)
      .border(
        width = if (active) 1.dp else 0.7.dp,
        color = if (active) palette.accent else palette.divider,
        shape = RoundedCornerShape(12.dp)
      )
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        onClick = onClick
      )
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
  val scope = rememberCoroutineScope()
  val scaleAnim = remember { Animatable(1f) }
  val glowAnim = remember { Animatable(0f) }
  val currentOnClick by androidx.compose.runtime.rememberUpdatedState(onClick)
  val glowColor = if (palette.isDark) Color.White else palette.accent

  Box(
    modifier = modifier
      .height(38.dp)
      .graphicsLayer {
        val s = scaleAnim.value
        scaleX = s
        scaleY = s
      }
      .clip(RoundedCornerShape(14.dp))
      .background(if (active) palette.accentSoft else palette.pillTrack)
      .drawBehind {
        val g = glowAnim.value
        if (g > 0.01f) {
          drawRoundRect(
            color = glowColor.copy(alpha = g * (if (palette.isDark) 0.24f else 0.18f)),
            cornerRadius = CornerRadius(14.dp.toPx())
          )
        }
      }
      .border(
        width = 0.8.dp,
        color = if (active) palette.accent else palette.divider,
        shape = RoundedCornerShape(14.dp)
      )
      .pointerInput(Unit) {
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          scope.launch { glowAnim.snapTo(1f) }
          scope.launch { scaleAnim.animateTo(0.89f, AppMotion.tactileSpring()) }
          val up = waitForUpOrCancellation()
          scope.launch { scaleAnim.animateTo(1f, AppMotion.tactileSpring()) }
          scope.launch { glowAnim.animateTo(0f, tween(200, easing = AppMotion.EmphasizedEasing)) }
          if (up != null) currentOnClick()
        }
      }
      .semantics(mergeDescendants = true) {
        role = Role.Button
        onClick {
          currentOnClick()
          true
        }
      },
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

/**
 * High-efficiency Material Expressive key button with ZERO press delay.
 * Uses awaitEachGesture + awaitFirstDown so even ultra-rapid taps illuminate
 * immediately on frame 0 (ACTION_DOWN) alongside crisp haptic feedback.
 */
@Composable
private fun ExpressiveCalcButton(
  label: String,
  style: ButtonStyle,
  contentDesc: String,
  onPressHaptic: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val scope = rememberCoroutineScope()
  val scaleAnim = remember { Animatable(1f) }
  val glowAnim = remember { Animatable(0f) }
  val currentHaptic by androidx.compose.runtime.rememberUpdatedState(onPressHaptic)
  val currentOnClick by androidx.compose.runtime.rememberUpdatedState(onClick)

  val (topColor, bottomColor) = when (style) {
    ButtonStyle.Number -> palette.numberKeyFillTop to palette.numberKeyFillBottom
    ButtonStyle.Function -> palette.functionKeyFillTop to palette.functionKeyFillBottom
    ButtonStyle.Operator -> palette.operatorKeyFillTop to palette.operatorKeyFillBottom
    ButtonStyle.Equals -> palette.equalsKeyFillTop to palette.equalsKeyFillBottom
  }

  val textColor = when (style) {
    ButtonStyle.Equals -> palette.textOnEquals
    ButtonStyle.Operator -> palette.textOperator
    ButtonStyle.Function -> palette.textFunction
    ButtonStyle.Number -> palette.textPrimary
  }

  val cornerRadius = palette.keyCornerRadius
  val borderWidth = palette.keyBorderWidth
  val borderTop = palette.keyBorderTop
  val borderBottom = palette.keyBorderBottom
  val isDark = palette.isDark
  val glowColor = when {
    style == ButtonStyle.Equals -> Color.White
    isDark -> Color.White
    else -> palette.accent
  }
  val glowPeakAlpha = when {
    style == ButtonStyle.Equals -> 0.30f
    isDark -> 0.26f
    else -> 0.22f
  }

  Box(
    modifier = modifier
      .graphicsLayer {
        val s = scaleAnim.value
        scaleX = s
        scaleY = s
      }
      .drawWithCache {
        val cr = CornerRadius(cornerRadius.toPx())
        val fillBrush = Brush.linearGradient(
          colors = listOf(topColor, bottomColor),
          start = Offset.Zero,
          end = Offset(size.width, size.height)
        )
        val sheenBrush = Brush.linearGradient(
          colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.10f else 0.24f),
            Color.Transparent
          ),
          start = Offset.Zero,
          end = Offset(size.width * 0.7f, size.height * 0.55f)
        )
        val borderBrush = Brush.linearGradient(
          colors = listOf(borderTop, borderBottom),
          start = Offset.Zero,
          end = Offset(size.width, size.height)
        )
        val sw = borderWidth.toPx()

        onDrawBehind {
          drawRoundRect(brush = fillBrush, cornerRadius = cr)
          drawRoundRect(brush = sheenBrush, cornerRadius = cr)
          if (sw > 0f) {
            drawRoundRect(brush = borderBrush, cornerRadius = cr, style = Stroke(width = sw))
          }
        }
      }
      .drawBehind {
        val g = glowAnim.value
        if (g > 0.005f) {
          drawRoundRect(
            color = glowColor.copy(alpha = g * glowPeakAlpha),
            cornerRadius = CornerRadius(cornerRadius.toPx())
          )
        }
      }
      .clip(RoundedCornerShape(cornerRadius))
      .pointerInput(Unit) {
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          // Frame 0: Instant haptic + instant bright illumination + crisp spring press!
          currentHaptic()
          scope.launch { glowAnim.snapTo(1f) }
          scope.launch { scaleAnim.animateTo(0.91f, AppMotion.tactileSpring()) }
          val up = waitForUpOrCancellation()
          scope.launch { scaleAnim.animateTo(1f, AppMotion.tactileSpring()) }
          scope.launch { glowAnim.animateTo(0f, tween(210, easing = AppMotion.EmphasizedEasing)) }
          if (up != null) {
            currentOnClick()
          }
        }
      }
      .semantics(mergeDescendants = true) {
        contentDescription = contentDesc
        role = Role.Button
        onClick {
          currentOnClick()
          true
        }
      },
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
