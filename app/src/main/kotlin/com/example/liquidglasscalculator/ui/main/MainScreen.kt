package com.example.liquidglasscalculator.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.AngleUnit
import com.example.liquidglasscalculator.CalculatorEngine
import com.example.liquidglasscalculator.data.AppPreferences
import com.example.liquidglasscalculator.data.HistoryEntry
import com.example.liquidglasscalculator.ui.components.AnimatedHistoryClockIcon
import com.example.liquidglasscalculator.ui.components.AnimatedSettingsTuneIcon
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.components.ExpressiveKeyGlyph
import com.example.liquidglasscalculator.ui.components.ShareCalculationSheet
import com.example.liquidglasscalculator.ui.components.ShareableCalculation
import com.example.liquidglasscalculator.ui.components.rememberAppHaptics
import com.example.liquidglasscalculator.ui.components.supportsExpressiveKeyGlyph
import com.example.liquidglasscalculator.ui.emi.EmiScreen
import com.example.liquidglasscalculator.ui.sheets.HistorySheet
import com.example.liquidglasscalculator.ui.sheets.SettingsSheet
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ButtonStyle {
  Number,
  Function,
  Clear,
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
  onToggleFavoriteHistory: (Long) -> Unit,
  onDeleteHistory: (Long) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val haptics = rememberAppHaptics(preferences.hapticsEnabled)
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
  var tabScrollJob by remember { mutableStateOf<Job?>(null) }

  var showHistorySheet by remember { mutableStateOf(false) }
  var showSettingsSheet by remember { mutableStateOf(false) }
  var shareTarget by remember { mutableStateOf<ShareableCalculation?>(null) }
  var toastMessage by remember { mutableStateOf<String?>(null) }
  var pendingRestore by remember { mutableStateOf<HistoryEntry?>(null) }
  var auroraBoost by remember { mutableStateOf(false) }

  val isOverlayOpen = showHistorySheet || showSettingsSheet || shareTarget != null

  // Smooth root background transition in drawBehind — 0 child recompositions!
  val animatedBg by animateColorAsState(
    targetValue = palette.background,
    animationSpec = AppMotion.colorTransition(),
    label = "root_bg"
  )

  // Coordinated layered depth scale driven strictly inside graphicsLayer
  val depthProgress by animateFloatAsState(
    targetValue = if (isOverlayOpen) 1f else 0f,
    animationSpec = AppMotion.sheetSpring(),
    label = "depth_progress"
  )

  LaunchedEffect(toastMessage) {
    if (toastMessage != null) {
      delay(2000)
      toastMessage = null
    }
  }

  val currentHaptics by rememberUpdatedState(haptics)
  val onSelectTab = remember(scope, pagerState) {
    { index: Int ->
      currentHaptics.tap()
      tabScrollJob?.cancel()
      tabScrollJob = scope.launch {
        pagerState.animateScrollToPage(
          page = index,
          animationSpec = AppMotion.pagerSnapSpring()
        )
      }
      Unit
    }
  }
  val onOpenHistory = remember {
    {
      currentHaptics.tap()
      showSettingsSheet = false
      shareTarget = null
      showHistorySheet = true
    }
  }
  val onOpenSettings = remember {
    {
      currentHaptics.tap()
      showHistorySheet = false
      shareTarget = null
      showSettingsSheet = true
    }
  }
  val onConsumeRestore = remember { { pendingRestore = null } }
  val onToggleAuroraBoost = remember {
    {
      currentHaptics.action()
      auroraBoost = !auroraBoost
      toastMessage = if (auroraBoost) "Aurora Boost ON" else "Aurora Boost OFF"
    }
  }
  val onToast = remember { { msg: String -> toastMessage = msg } }
  val onShareCalculation = remember {
    { calc: ShareableCalculation ->
      showHistorySheet = false
      showSettingsSheet = false
      shareTarget = calc
    }
  }

  // Low-resistance, responsive EMI <-> Calculator swipe fling behavior
  val pagerFlingBehavior = PagerDefaults.flingBehavior(
    state = pagerState,
    pagerSnapDistance = PagerSnapDistance.atMost(1),
    snapPositionalThreshold = 0.16f,
    snapAnimationSpec = AppMotion.pagerSnapSpring()
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .drawBehind {
        drawRect(color = animatedBg)
      }
  ) {
    // Ultra-lightweight GPU orb background (paused during overlays to save GPU budget)
    if (palette.showAmbientOrbs && palette.orbColors.size >= 3) {
      LiquidAmbientBackground(
        orbColors = palette.orbColors,
        isDark = palette.isDark,
        boosted = auroraBoost,
        paused = isOverlayOpen
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val p = depthProgress
          val s = 1f - 0.036f * p
          scaleX = s
          scaleY = s
          alpha = 1f - 0.12f * p
        }
        .systemBarsPadding()
    ) {
      TopHeaderBar(
        currentPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
        selectedTab = pagerState.currentPage,
        hasHistory = history.isNotEmpty(),
        historyOpen = showHistorySheet,
        settingsOpen = showSettingsSheet,
        onSelectTab = onSelectTab,
        onOpenHistory = onOpenHistory,
        onOpenSettings = onOpenSettings
      )

      HorizontalPager(
        state = pagerState,
        flingBehavior = pagerFlingBehavior,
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
            onConsumeRestore = onConsumeRestore,
            onUpdatePreferences = onUpdatePreferences,
            onAddHistory = onAddHistory,
            onOpenHistory = onOpenHistory,
            onShareCalculation = onShareCalculation,
            onToggleAuroraBoost = onToggleAuroraBoost,
            onToast = onToast
          )
          1 -> EmiScreen(
            currencySymbol = preferences.currencySymbol,
            haptics = haptics,
            onToast = onToast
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

    // In-window spring sheets (zero Dialog window creation lag & zero dismiss lockup!)
    HistorySheet(
      visible = showHistorySheet,
      entries = history,
      haptics = haptics,
      onInsertResult = remember(scope, pagerState) {
        { entry ->
          pendingRestore = entry
          showHistorySheet = false
          if (pagerState.currentPage != 0) {
            tabScrollJob?.cancel()
            tabScrollJob = scope.launch {
              pagerState.animateScrollToPage(0, animationSpec = AppMotion.pagerSnapSpring())
            }
          }
        }
      },
      onToggleFavorite = onToggleFavoriteHistory,
      onShareEntry = remember(preferences.angleUnit) {
        { entry ->
          onShareCalculation(
            ShareableCalculation(
              expression = entry.expression,
              result = entry.result,
              badge = preferences.angleUnit.name
            )
          )
        }
      },
      onDelete = onDeleteHistory,
      onClearAll = onClearHistory,
      onToast = onToast,
      onDismiss = remember { { showHistorySheet = false } }
    )

    SettingsSheet(
      visible = showSettingsSheet,
      preferences = preferences,
      haptics = haptics,
      onUpdatePreferences = onUpdatePreferences,
      onDismiss = remember { { showSettingsSheet = false } }
    )

    ShareCalculationSheet(
      calculation = shareTarget,
      haptics = haptics,
      onToast = onToast,
      onDismiss = remember { { shareTarget = null } }
    )
  }
}

@Composable
private fun TopHeaderBar(
  currentPosition: () -> Float,
  selectedTab: Int,
  hasHistory: Boolean,
  historyOpen: Boolean,
  settingsOpen: Boolean,
  onSelectTab: (Int) -> Unit,
  onOpenHistory: () -> Unit,
  onOpenSettings: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val tabWidth = 92.dp
  val tabHeight = 32.dp
  val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
  val showChromeBorder = palette.keyBorderWidth > 0.dp || palette.panelBorderWidth > 0.dp

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Live-tracking sliding capsule switcher (runs purely on RenderThread graphicsLayer)
    Box(
      modifier = Modifier
        .height(tabHeight + 8.dp)
        .clip(CircleShape)
        .background(palette.pillTrack)
        .then(if (showChromeBorder) Modifier.border(0.8.dp, palette.divider, CircleShape) else Modifier)
        .padding(4.dp)
    ) {
      Box(
        modifier = Modifier
          .width(tabWidth)
          .fillMaxHeight()
          .graphicsLayer {
            translationX = currentPosition().coerceIn(0f, 1f) * tabWidthPx
          }
          .clip(CircleShape)
          .background(palette.pillActive)
          .then(
            if (showChromeBorder && palette.panelBorderTop.alpha > 0.01f) {
              Modifier.border(0.6.dp, palette.panelBorderTop.copy(alpha = 0.45f), CircleShape)
            } else {
              Modifier
            }
          )
      )

      Row(modifier = Modifier.fillMaxHeight()) {
        listOf(0 to "Calculator", 1 to "EMI").forEach { (index, title) ->
          val selected = selectedTab == index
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
              color = if (selected) palette.pillTextActive else palette.pillTextInactive
            )
          }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      HeaderCircleButton(
        contentDesc = "Open calculation history",
        showBadge = hasHistory,
        onClick = onOpenHistory
      ) {
        if (palette.usesExpressiveIcons) {
          AnimatedHistoryClockIcon(tint = palette.textPrimary, active = historyOpen)
        } else {
          Icon(
            imageVector = AppIcons.History,
            contentDescription = null,
            tint = palette.textPrimary,
            modifier = Modifier.size(19.dp)
          )
        }
      }
      HeaderCircleButton(
        contentDesc = "Open CALIX settings and themes",
        showBadge = false,
        onClick = onOpenSettings
      ) {
        if (palette.usesExpressiveIcons) {
          AnimatedSettingsTuneIcon(tint = palette.textPrimary, active = settingsOpen)
        } else {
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
}

@Composable
private fun HeaderCircleButton(
  contentDesc: String,
  showBadge: Boolean,
  onClick: () -> Unit,
  iconContent: @Composable () -> Unit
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
    iconContent()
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

private data class CalcSnapshot(
  val expression: String,
  val resultText: String,
  val justEvaluated: Boolean
)

@Composable
private fun CalculatorTab(
  preferences: AppPreferences,
  haptics: AppHaptics,
  pendingRestore: HistoryEntry?,
  onConsumeRestore: () -> Unit,
  onUpdatePreferences: (AppPreferences) -> Unit,
  onAddHistory: (HistoryEntry) -> Unit,
  onOpenHistory: () -> Unit,
  onShareCalculation: (ShareableCalculation) -> Unit,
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

  var undoStack by remember { mutableStateOf<List<CalcSnapshot>>(emptyList()) }
  var redoStack by remember { mutableStateOf<List<CalcSnapshot>>(emptyList()) }
  var lastEvaluatedExpr by remember { mutableStateOf("") }

  val currentPrefs by rememberUpdatedState(preferences)
  val currentHaptics by rememberUpdatedState(haptics)
  val currentOnAddHistory by rememberUpdatedState(onAddHistory)
  val currentOnToast by rememberUpdatedState(onToast)
  val currentOnShare by rememberUpdatedState(onShareCalculation)

  fun mutateState(action: () -> Unit) {
    val before = CalcSnapshot(expression, resultText, justEvaluated)
    action()
    val after = CalcSnapshot(expression, resultText, justEvaluated)
    if (after != before) {
      undoStack = (undoStack + before).takeLast(60)
      redoStack = emptyList()
    }
  }

  fun handleUndo() {
    val prev = undoStack.lastOrNull() ?: return
    val current = CalcSnapshot(expression, resultText, justEvaluated)
    undoStack = undoStack.dropLast(1)
    redoStack = (redoStack + current).takeLast(60)
    expression = prev.expression
    resultText = prev.resultText
    justEvaluated = prev.justEvaluated
  }

  fun handleRedo() {
    val next = redoStack.lastOrNull() ?: return
    val current = CalcSnapshot(expression, resultText, justEvaluated)
    redoStack = redoStack.dropLast(1)
    undoStack = (undoStack + current).takeLast(60)
    expression = next.expression
    resultText = next.resultText
    justEvaluated = next.justEvaluated
  }

  // Dedicated Animatable read ONLY in layout/graphicsLayer so f(x) causes ZERO recompositions!
  val sciAnim = remember { Animatable(0f) }
  LaunchedEffect(showScientific) {
    sciAnim.animateTo(
      targetValue = if (showScientific) 1f else 0f,
      animationSpec = AppMotion.spatialSpring()
    )
  }

  LaunchedEffect(pendingRestore) {
    if (pendingRestore != null) {
      val rawResult = pendingRestore.result.trim()
      mutateState {
        if (justEvaluated || expression.isBlank() || expression == "0") {
          expression = rawResult
        } else {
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
      }
      onConsumeRestore()
      currentOnToast("Inserted $rawResult")
    }
  }

  val preview = remember(expression, preferences.angleUnit, preferences.livePreviewEnabled, justEvaluated) {
    if (preferences.livePreviewEnabled && !justEvaluated) {
      CalculatorEngine.evaluatePreview(expression, preferences.angleUnit)
    } else {
      null
    }
  }

  fun currentNumericValue(): Double? {
    val target = if (expression.isNotBlank()) expression else resultText
    return CalculatorEngine.evaluateToDouble(target, currentPrefs.angleUnit)
  }

  fun appendToken(token: String, replaceAfterEquals: Boolean = false) {
    mutateState {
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
  }

  fun handleBackspace() {
    mutateState {
      if (justEvaluated) {
        expression = ""
        resultText = "0"
        justEvaluated = false
      } else if (expression.isNotEmpty()) {
        val funcSuffixes = listOf(
          " mod ", "asin(", "acos(", "atan(", "sqrt(", "log₂(",
          "sin(", "cos(", "tan(", "abs(", "exp(", "log(", "ln(", "√(", "∛("
        )
        val matchedFunc = funcSuffixes.firstOrNull { expression.endsWith(it) }
        expression = if (matchedFunc != null) {
          expression.dropLast(matchedFunc.length)
        } else {
          expression.dropLast(1)
        }
        resultText = if (expression.isEmpty()) "0" else expression
      }
    }
  }

  // Stable key-press handler wrapped in rememberUpdatedState so buttons NEVER recompose on digit taps!
  val handleKeyAction: (String) -> Unit = { label ->
    when (label) {
      "AC" -> mutateState {
        expression = ""
        resultText = "0"
        justEvaluated = false
        lastEvaluatedExpr = ""
      }
      "⌫" -> handleBackspace()
      "=" -> {
        if (expression.isNotEmpty()) {
          mutateState {
            val prevExpr = expression
            val evaluated = CalculatorEngine.evaluate(prevExpr, currentPrefs.angleUnit)
            if (evaluated != "Error" && evaluated != prevExpr) {
              lastEvaluatedExpr = prevExpr
              currentOnAddHistory(
                HistoryEntry(
                  id = System.nanoTime(),
                  expression = prevExpr,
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
              "42" -> currentOnToast("The answer to everything")
              "777" -> currentOnToast("Lucky calix!")
              "1337" -> currentOnToast("Elite math unlocked")
              "314159" -> currentOnToast("Pi vibes")
            }
          }
        }
      }
      "( )" -> mutateState {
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
      "%" -> mutateState {
        if (expression.isNotEmpty()) {
          val last = expression.last()
          if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
            expression += "%"
            justEvaluated = false
            resultText = expression
          }
        }
      }
      "+", "−", "×", "÷" -> mutateState {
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
      "." -> mutateState {
        if (justEvaluated) {
          expression = "0."
          justEvaluated = false
        } else {
          val lastSegment = expression.split('+', '−', '×', '÷', '(', '^', ' ').lastOrNull() ?: ""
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
      "log₂" -> appendToken("log₂(", replaceAfterEquals = true)
      "eˣ" -> appendToken("exp(", replaceAfterEquals = true)
      "10ˣ" -> appendToken("10^", replaceAfterEquals = true)
      "|x|" -> appendToken("abs(", replaceAfterEquals = true)
      "√" -> appendToken("√(", replaceAfterEquals = true)
      "³√" -> appendToken("∛(", replaceAfterEquals = true)
      "x²" -> mutateState {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "^2"
          resultText = expression
        }
      }
      "x³" -> mutateState {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "^3"
          resultText = expression
        }
      }
      "1/x" -> mutateState {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "^(-1)"
          resultText = expression
        }
      }
      "xʸ" -> mutateState {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "^"
          resultText = expression
        }
      }
      "x!" -> mutateState {
        if (expression.isNotEmpty()) {
          justEvaluated = false
          expression += "!"
          resultText = expression
        }
      }
      "mod" -> mutateState {
        if (expression.isNotEmpty() && !expression.endsWith(" mod ")) {
          val last = expression.trimEnd().lastOrNull()
          if (last != null && (last.isDigit() || last in listOf(')', 'π', 'e', '!', '%'))) {
            justEvaluated = false
            expression += " mod "
            resultText = expression
          }
        }
      }
      "π" -> appendToken("π", replaceAfterEquals = true)
      "e" -> appendToken("e", replaceAfterEquals = true)
      else -> appendToken(label, replaceAfterEquals = true)
    }
  }
  val latestKeyAction by rememberUpdatedState(handleKeyAction)
  val stableKeyClick = remember { { lbl: String -> latestKeyAction(lbl) } }
  val stableKeyHaptic = remember {
    { _: String, style: ButtonStyle ->
      when (style) {
        ButtonStyle.Number -> currentHaptics.tap()
        ButtonStyle.Operator, ButtonStyle.Function -> currentHaptics.operator()
        ButtonStyle.Clear, ButtonStyle.Equals -> currentHaptics.action()
      }
    }
  }

  val mainRows = remember {
    listOf(
      listOf(
        CalcButton("AC", ButtonStyle.Clear, "All Clear"),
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
    if (isSecondSci) listOf("sin⁻¹", "cos⁻¹", "tan⁻¹", "eˣ", "10ˣ")
    else listOf("sin", "cos", "tan", "ln", "log")
  }
  val sciRow2 = remember(isSecondSci) {
    if (isSecondSci) listOf("³√", "x³", "1/x", "|x|", "log₂", "mod")
    else listOf("√", "x²", "xʸ", "π", "e", "x!")
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .padding(bottom = 14.dp, top = 4.dp)
  ) {
    val compactHeight = maxHeight < 640.dp
    val keyGap = if (compactHeight) 8.dp else 11.dp
    // Constant ergonomic key height: 0 button re-measurement or drawWithCache invalidation on f(x) toggle!
    val buttonHeight = if (compactHeight) 56.dp else 66.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Bottom
    ) {
      GlassDisplayPanel(
        expression = expression,
        resultText = resultText,
        preview = preview,
        evalPulse = evalPulse,
        hasMemory = preferences.hasMemory,
        memoryFormatted = CalculatorEngine.formatNumber(preferences.memoryValue),
        angleLabel = if (showScientific) preferences.angleUnit.name else null,
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
        onUndo = {
          if (undoStack.isNotEmpty()) {
            currentHaptics.tap()
            handleUndo()
          }
        },
        onRedo = {
          if (redoStack.isNotEmpty()) {
            currentHaptics.tap()
            handleRedo()
          }
        },
        onOpenHistory = onOpenHistory,
        onToggleAuroraBoost = onToggleAuroraBoost,
        onSpectrumPulse = remember {
          {
            currentHaptics.action()
            evalPulse++
            currentOnToast("CALIX Mode: Spectrum Pulse")
          }
        },
        onCopy = remember {
          {
            val toCopy = if (justEvaluated || preview == null) resultText else preview
            currentHaptics.operator()
            clipboard.setText(AnnotatedString(toCopy))
            currentOnToast("Copied $toCopy")
          }
        },
        onPaste = remember {
          {
            val raw = clipboard.getText()?.text?.trim().orEmpty()
            val sanitized = raw.filter { it.isDigit() || it in "+-*/.()×÷−^%πe" }
            if (sanitized.isNotEmpty()) {
              currentHaptics.operator()
              mutateState {
                expression = if (justEvaluated) sanitized else expression + sanitized
                justEvaluated = false
                resultText = expression
              }
              currentOnToast("Pasted")
            } else {
              currentOnToast("Nothing numeric to paste")
            }
          }
        },
        onShare = remember {
          {
            currentHaptics.operator()
            val shareExpr = if (justEvaluated && lastEvaluatedExpr.isNotBlank()) lastEvaluatedExpr else expression.ifBlank { resultText }
            val shareRes = if (justEvaluated || preview == null) resultText else preview
            currentOnShare(
              ShareableCalculation(
                expression = shareExpr,
                result = shareRes,
                badge = currentPrefs.angleUnit.name
              )
            )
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
              mutateState {
                expression = if (justEvaluated) memText else expression + memText
                justEvaluated = false
                resultText = expression
              }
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
        // Pre-composed DEG/RAD chip revealed via graphicsLayer/layout with zero mount lag
        Box(
          modifier = Modifier
            .layout { measurable, constraints ->
              val p = sciAnim.value.coerceIn(0f, 1f)
              val placeable = measurable.measure(constraints)
              val w = (placeable.width * p).roundToInt()
              layout(w, placeable.height) {
                if (w > 0) placeable.placeRelative(0, 0)
              }
            }
            .graphicsLayer {
              val p = sciAnim.value.coerceIn(0f, 1f)
              alpha = p
              val s = 0.85f + 0.15f * p
              scaleX = s
              scaleY = s
            }
        ) {
          UtilityChip(
            label = preferences.angleUnit.name,
            active = true,
            enabled = showScientific,
            onClick = {
              haptics.tap()
              val next = if (preferences.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
              onUpdatePreferences(preferences.copy(angleUnit = next))
              onToast("Angle mode: ${next.name}")
            }
          )
        }
      }

      // Pre-composed scientific panel driven solely in layout/graphicsLayer (0 recompositions!)
      Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clipToBounds()
          .layout { measurable, constraints ->
            val progress = sciAnim.value.coerceIn(0f, 1f)
            val placeable = measurable.measure(constraints)
            val currentHeight = (placeable.height * progress).roundToInt()
            layout(placeable.width, currentHeight) {
              if (currentHeight > 0) {
                placeable.placeRelative(0, 0)
              }
            }
          }
          .graphicsLayer {
            val p = sciAnim.value.coerceIn(0f, 1f)
            alpha = p
            translationY = (1f - p) * -16f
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
            onPressHaptic = { currentHaptics.tap() },
            onClick = { isSecondSci = !isSecondSci },
            modifier = Modifier.weight(1f)
          )
          sciRow1.forEach { sci ->
            SciKeyButton(
              label = sci,
              active = false,
              onPressHaptic = { currentHaptics.operator() },
              onClick = { stableKeyClick(sci) },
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
              onPressHaptic = { currentHaptics.operator() },
              onClick = { stableKeyClick(sci) },
              modifier = Modifier.weight(1f)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Pull-down-to-open-History on the keypad; horizontal swipes yield early for EMI tab!
      val density = LocalDensity.current
      val triggerPx = with(density) { 64.dp.toPx() }
      var keypadDragY by remember { mutableFloatStateOf(0f) }
      val keypadSpringBack = remember { Animatable(0f) }
      var isDraggingKeypad by remember { mutableStateOf(false) }
      val keypadScope = rememberCoroutineScope()
      val currentOnOpenHistory by rememberUpdatedState(onOpenHistory)

      Column(
        verticalArrangement = Arrangement.spacedBy(keyGap),
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            translationY = if (isDraggingKeypad) keypadDragY else keypadSpringBack.value
          }
          .pointerInput(Unit) {
            val touchSlop = viewConfiguration.touchSlop
            awaitEachGesture {
              val down = awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial
              )
              val startPos = down.position
              var gestureMode = 0 // 0=undecided, 1=vertical pull-to-History, 2=horizontal/pager
              var maxPull = 0f
              var triggered = false

              while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                  if (gestureMode == 1) {
                    if (!triggered && maxPull > triggerPx * 0.72f) {
                      currentOnOpenHistory()
                    }
                    val releaseY = keypadDragY
                    isDraggingKeypad = false
                    keypadDragY = 0f
                    if (releaseY > 0.5f) {
                      keypadScope.launch {
                        keypadSpringBack.snapTo(releaseY)
                        keypadSpringBack.animateTo(0f, AppMotion.pagerSnapSpring())
                      }
                    }
                  }
                  break
                }

                val dx = change.position.x - startPos.x
                val dy = change.position.y - startPos.y

                if (gestureMode == 0) {
                  if (abs(dx) > touchSlop * 0.55f && abs(dx) > abs(dy) * 0.85f) {
                    gestureMode = 2
                  } else if (dy > touchSlop * 1.15f && dy > abs(dx) * 1.45f) {
                    gestureMode = 1
                    isDraggingKeypad = true
                  }
                }

                if (gestureMode == 1) {
                  change.consume()
                  val pull = dy.coerceAtLeast(0f)
                  maxPull = maxOf(maxPull, pull)
                  keypadDragY = (pull * 0.34f).coerceAtMost(44f)
                  if (!triggered && pull > triggerPx * 1.32f) {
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
                onKeyDown = stableKeyHaptic,
                onKeyTap = stableKeyClick,
                modifier = Modifier
                  .weight(1f)
                  .height(buttonHeight)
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
  isDark: Boolean,
  boosted: Boolean = false,
  paused: Boolean = false
) {
  val phaseAnim = remember { Animatable(0f) }
  val cycleMs = if (boosted) 7000 else 20000

  LaunchedEffect(paused, cycleMs) {
    if (!paused) {
      while (true) {
        val start = phaseAnim.value % (2f * PI.toFloat())
        phaseAnim.snapTo(start)
        phaseAnim.animateTo(
          targetValue = start + (2f * PI.toFloat()),
          animationSpec = tween(durationMillis = cycleMs, easing = LinearEasing)
        )
      }
    }
  }

  val alphaBoost = when {
    boosted && isDark -> 0.62f
    boosted -> 0.44f
    isDark -> 0.44f
    else -> 0.28f
  }

  val orbBitmaps = remember(orbColors, alphaBoost) {
    listOf(
      createOrbBitmap(orbColors[0].copy(alpha = alphaBoost)),
      createOrbBitmap(orbColors[1].copy(alpha = alphaBoost * 0.88f)),
      createOrbBitmap(orbColors[2].copy(alpha = alphaBoost * 0.72f))
    )
  }

  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val p = phaseAnim.value

    val d1 = (w * 1.36f).roundToInt().coerceAtLeast(1)
    val x1 = (w * (0.20f + 0.06f * cos(p)) - d1 / 2f).roundToInt()
    val y1 = (h * (0.16f + 0.045f * sin(p)) - d1 / 2f).roundToInt()
    drawImage(orbBitmaps[0], dstOffset = IntOffset(x1, y1), dstSize = IntSize(d1, d1))

    val d2 = (w * 1.44f).roundToInt().coerceAtLeast(1)
    val x2 = (w * (0.84f + 0.055f * sin(p * 1.1f)) - d2 / 2f).roundToInt()
    val y2 = (h * (0.46f + 0.06f * cos(p * 0.8f)) - d2 / 2f).roundToInt()
    drawImage(orbBitmaps[1], dstOffset = IntOffset(x2, y2), dstSize = IntSize(d2, d2))

    val d3 = (w * 1.32f).roundToInt().coerceAtLeast(1)
    val x3 = (w * (0.26f + 0.065f * sin(p * 0.9f)) - d3 / 2f).roundToInt()
    val y3 = (h * (0.85f + 0.04f * cos(p * 1.1f)) - d3 / 2f).roundToInt()
    drawImage(orbBitmaps[2], dstOffset = IntOffset(x3, y3), dstSize = IntSize(d3, d3))
  }
}

private fun createOrbBitmap(centerColor: Color): ImageBitmap {
  val size = 192
  val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
  val canvas = android.graphics.Canvas(bmp)
  val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
  val half = size / 2f
  paint.shader = android.graphics.RadialGradient(
    half,
    half,
    half,
    centerColor.toArgb(),
    android.graphics.Color.TRANSPARENT,
    android.graphics.Shader.TileMode.CLAMP
  )
  canvas.drawCircle(half, half, half, paint)
  return bmp.asImageBitmap()
}

@Composable
private fun GlassDisplayPanel(
  expression: String,
  resultText: String,
  preview: String?,
  evalPulse: Int,
  hasMemory: Boolean,
  memoryFormatted: String,
  angleLabel: String?,
  canUndo: Boolean,
  canRedo: Boolean,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onOpenHistory: () -> Unit,
  onToggleAuroraBoost: () -> Unit,
  onSpectrumPulse: () -> Unit,
  onCopy: () -> Unit,
  onPaste: () -> Unit,
  onShare: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val shape = RoundedCornerShape(palette.panelCornerRadius)
  val shimmerProgress = remember { Animatable(0f) }
  val evalScale = remember { Animatable(1f) }

  LaunchedEffect(evalPulse) {
    if (evalPulse > 0) {
      launch {
        shimmerProgress.snapTo(0f)
        shimmerProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 360, easing = AppMotion.EmphasizedEasing)
        )
      }
      launch {
        evalScale.snapTo(0.96f)
        evalScale.animateTo(1f, AppMotion.expressiveSpring())
      }
    }
  }

  var pullAccum by remember { mutableFloatStateOf(0f) }
  var isPullingDown by remember { mutableStateOf(false) }

  val pullVisualOffset by animateFloatAsState(
    targetValue = if (isPullingDown) (pullAccum * 0.34f).coerceIn(0f, 48f) else 0f,
    animationSpec = AppMotion.pagerSnapSpring(),
    label = "pull_history_offset"
  )

  Box(
    modifier = modifier
      .graphicsLayer {
        translationY = pullVisualOffset
      }
      .clip(shape)
      .drawWithCache {
        val fillBrush = if (palette.panelFillTop == palette.panelFillBottom) {
          SolidColor(palette.panelFillTop)
        } else {
          Brush.linearGradient(
            colors = listOf(palette.panelFillTop, palette.panelFillBottom),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
          )
        }
        val sheenBrush = Brush.linearGradient(
          colors = listOf(
            Color.White.copy(alpha = palette.sheenAlpha),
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
          if (palette.sheenAlpha > 0.001f) {
            drawRoundRect(brush = sheenBrush, cornerRadius = cr)
          }
          if (strokeW > 0f && (palette.panelBorderTop.alpha > 0.01f || palette.panelBorderBottom.alpha > 0.01f)) {
            drawRoundRect(
              brush = borderBrush,
              cornerRadius = cr,
              style = Stroke(width = strokeW)
            )
          }
          val p = shimmerProgress.value
          if (p > 0f && p < 1f) {
            val sweepX = size.width * (p * 1.6f - 0.3f)
            val sweepAlpha = (1f - abs(p - 0.5f) * 2f) * (if (palette.isDark) 0.20f else 0.24f)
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
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val startPos = down.position
          var lockedAxis = 0 // 0=undecided, 1=horizontal (yield to HorizontalPager), 2=pull-down, 3=pull-up
          var historyTriggered = false
          var maxPull = 0f
          var maxUp = 0f

          while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
              if (lockedAxis == 2 && !historyTriggered && maxPull > 110f) {
                onOpenHistory()
              } else if (lockedAxis == 3 && maxUp > 105f) {
                onToggleAuroraBoost()
              }
              isPullingDown = false
              pullAccum = 0f
              break
            }

            val dx = change.position.x - startPos.x
            val dy = change.position.y - startPos.y

            if (lockedAxis == 0) {
              when {
                abs(dx) > touchSlop * 0.55f && abs(dx) > abs(dy) * 0.85f -> {
                  // Yield immediately so horizontal drags swipe Calculator <-> EMI with zero resistance
                  lockedAxis = 1
                  break
                }
                dy > touchSlop * 0.85f && dy > abs(dx) * 1.25f -> {
                  lockedAxis = 2
                  isPullingDown = true
                }
                -dy > touchSlop * 1.1f && -dy > abs(dx) * 1.25f -> {
                  lockedAxis = 3
                }
              }
            }

            if (lockedAxis == 2) {
              change.consume()
              val pull = dy.coerceAtLeast(0f)
              pullAccum = pull
              maxPull = maxOf(maxPull, pull)
              if (!historyTriggered && pull > 165f) {
                historyTriggered = true
                onOpenHistory()
              }
            } else if (lockedAxis == 3) {
              change.consume()
              maxUp = maxOf(maxUp, -dy)
            }
          }
          isPullingDown = false
          pullAccum = 0f
        }
      }
      .padding(horizontal = 20.dp, vertical = 14.dp)
  ) {
    // Subtle top pull-down cue bar for History
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .width(40.dp)
        .height(4.dp)
        .clip(CircleShape)
        .background(palette.textMuted.copy(alpha = 0.56f))
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 12.dp)
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.weight(1f)
      ) {
        if (angleLabel != null) {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(palette.accentSoft)
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = angleLabel,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = palette.accent
            )
          }
        }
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
                .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
              Text(
                text = "M  $memoryFormatted",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          } else if (angleLabel == null) {
            Text(
              text = "Pull for history",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Medium,
              color = palette.textMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        SmallDisplayIconBtn(icon = AppIcons.Undo, desc = "Undo", enabled = canUndo, onClick = onUndo)
        SmallDisplayIconBtn(icon = AppIcons.Redo, desc = "Redo", enabled = canRedo, onClick = onRedo)
        SmallDisplayIconBtn(icon = AppIcons.Copy, desc = "Copy result", enabled = true, onClick = onCopy)
        SmallDisplayIconBtn(icon = AppIcons.Paste, desc = "Paste number", enabled = true, onClick = onPaste)
        SmallDisplayIconBtn(icon = AppIcons.Share, desc = "Share calculation", enabled = true, onClick = onShare)
      }
    }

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

      // Single Text node with GPU spring pop on '=' — zero overlapping AnimatedContent jitter during rapid typing!
      Text(
        text = resultText,
        color = palette.textPrimary,
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.End,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = (fontSize.value + 4f).sp,
        modifier = Modifier.graphicsLayer {
          val s = evalScale.value
          scaleX = s
          scaleY = s
        }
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
  enabled: Boolean = true,
  onClick: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.86f else 1f,
    animationSpec = AppMotion.tactileSpring(),
    label = "small_btn_scale"
  )
  Box(
    modifier = Modifier
      .size(28.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(CircleShape)
      .background(palette.pillTrack)
      .border(0.7.dp, palette.divider, CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        onClick = onClick
      )
      .semantics { contentDescription = desc },
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (enabled) palette.textSecondary else palette.textMuted.copy(alpha = 0.42f),
      modifier = Modifier.size(14.dp)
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
  val bg = if (active) palette.accentSoft else palette.pillTrack
  val fg = when {
    !enabled -> palette.textMuted.copy(alpha = 0.62f)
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
  onPressHaptic: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val scope = rememberCoroutineScope()
  val scaleAnim = remember { Animatable(1f) }
  val glowAnim = remember { Animatable(0f) }
  val currentHaptic by rememberUpdatedState(onPressHaptic)
  val currentOnClick by rememberUpdatedState(onClick)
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
      .then(
        if (palette.keyBorderWidth > 0.dp || active) {
          Modifier.border(
            width = 0.8.dp,
            color = if (active) palette.accent else palette.divider,
            shape = RoundedCornerShape(14.dp)
          )
        } else {
          Modifier
        }
      )
      .pointerInput(Unit) {
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val startPos = down.position
          var dragged = false
          currentHaptic()
          scope.launch { glowAnim.snapTo(1f) }
          scope.launch { scaleAnim.animateTo(0.90f, AppMotion.tactileSpring()) }
          while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
              scope.launch { scaleAnim.animateTo(1f, AppMotion.tactileSpring()) }
              scope.launch { glowAnim.animateTo(0f, AppMotion.quickFade()) }
              if (!dragged) currentOnClick()
              break
            }
            if (hypot(change.position.x - startPos.x, change.position.y - startPos.y) > touchSlop) {
              dragged = true
              scope.launch { scaleAnim.animateTo(1f, AppMotion.tactileSpring()) }
              scope.launch { glowAnim.animateTo(0f, AppMotion.quickFade()) }
              break
            }
          }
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
 * High-efficiency Material Expressive key button.
 * - Stable parameters -> 0 recompositions when expression/display changes.
 * - Zero-delay frame-0 illumination & independent haptic feedback on ACTION_DOWN.
 * - Never drops rapid taps during active scroll/sheet settle animations while cleanly yielding on drags.
 */
@Composable
private fun ExpressiveCalcButton(
  label: String,
  style: ButtonStyle,
  contentDesc: String,
  onKeyDown: (String, ButtonStyle) -> Unit,
  onKeyTap: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val scope = rememberCoroutineScope()
  val scaleAnim = remember { Animatable(1f) }
  val glowAnim = remember { Animatable(0f) }

  val (topColor, bottomColor) = when (style) {
    ButtonStyle.Number -> palette.numberKeyFillTop to palette.numberKeyFillBottom
    ButtonStyle.Function -> palette.functionKeyFillTop to palette.functionKeyFillBottom
    ButtonStyle.Clear -> palette.acKeyFillTop to palette.acKeyFillBottom
    ButtonStyle.Operator -> palette.operatorKeyFillTop to palette.operatorKeyFillBottom
    ButtonStyle.Equals -> palette.equalsKeyFillTop to palette.equalsKeyFillBottom
  }

  val textColor = when (style) {
    ButtonStyle.Equals -> palette.textOnEquals
    ButtonStyle.Clear -> palette.textOnAc
    ButtonStyle.Operator -> palette.textOperator
    ButtonStyle.Function -> palette.textFunction
    ButtonStyle.Number -> palette.textPrimary
  }

  val cornerRadius = palette.keyCornerRadius
  val borderWidth = palette.keyBorderWidth
  val borderTop = palette.keyBorderTop
  val borderBottom = palette.keyBorderBottom
  val isDark = palette.isDark
  val keySheenAlpha = palette.sheenAlpha
  val isFlatMaterial = borderWidth == 0.dp
  val glowColor = when {
    style == ButtonStyle.Equals -> if (textColor.luminance() > 0.5f) Color.White else Color.Black
    isDark -> Color.White
    else -> palette.accent
  }
  val glowPeakAlpha = when {
    style == ButtonStyle.Equals -> 0.24f
    isDark -> 0.22f
    else -> 0.18f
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
        val fillBrush = if (topColor == bottomColor) {
          SolidColor(topColor)
        } else {
          Brush.linearGradient(
            colors = listOf(topColor, bottomColor),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
          )
        }
        val sheenBrush = Brush.linearGradient(
          colors = listOf(
            Color.White.copy(alpha = keySheenAlpha),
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
          if (keySheenAlpha > 0.001f) {
            drawRoundRect(brush = sheenBrush, cornerRadius = cr)
          }
          if (sw > 0f && (borderTop.alpha > 0.01f || borderBottom.alpha > 0.01f)) {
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
      .pointerInput(label, style) {
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val startPos = down.position
          var cancelledByDrag = false

          onKeyDown(label, style)
          scope.launch { glowAnim.snapTo(1f) }
          scope.launch { scaleAnim.animateTo(0.93f, AppMotion.tactileSpring()) }

          while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
              scope.launch { scaleAnim.animateTo(1f, AppMotion.tactileSpring()) }
              scope.launch { glowAnim.animateTo(0f, tween(160, easing = AppMotion.EmphasizedEasing)) }
              if (!cancelledByDrag) {
                onKeyTap(label)
              }
              break
            }
            val drift = hypot(change.position.x - startPos.x, change.position.y - startPos.y)
            if (drift > touchSlop) {
              cancelledByDrag = true
              scope.launch { scaleAnim.animateTo(1f, AppMotion.tactileSpring()) }
              scope.launch { glowAnim.animateTo(0f, AppMotion.quickFade()) }
              break
            }
          }
        }
      }
      .semantics(mergeDescendants = true) {
        contentDescription = contentDesc
        role = Role.Button
        onClick {
          onKeyTap(label)
          true
        }
      },
    contentAlignment = Alignment.Center
  ) {
    if (palette.usesExpressiveIcons && supportsExpressiveKeyGlyph(label)) {
      ExpressiveKeyGlyph(
        label = label,
        tint = textColor,
        pressAnim = glowAnim
      )
    } else {
      Text(
        text = label,
        color = textColor,
        fontSize = when {
          label.length >= 3 -> 19.sp
          style == ButtonStyle.Operator || style == ButtonStyle.Equals -> 28.sp
          else -> 26.sp
        },
        fontWeight = when {
          style == ButtonStyle.Equals || style == ButtonStyle.Operator -> FontWeight.SemiBold
          style == ButtonStyle.Function || style == ButtonStyle.Clear -> FontWeight.Medium
          isFlatMaterial -> FontWeight.Medium
          else -> FontWeight.Normal
        }
      )
    }
  }
}
