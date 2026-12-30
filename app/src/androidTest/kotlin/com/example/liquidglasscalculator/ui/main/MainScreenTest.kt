package com.example.liquidglasscalculator.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.liquidglasscalculator.data.AppPreferences
import com.example.liquidglasscalculator.data.AppThemeStyle
import com.example.liquidglasscalculator.data.ThemeMode
import com.example.liquidglasscalculator.ui.theme.LiquidGlassCalculatorTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private var prefsState by mutableStateOf(
    AppPreferences(
      themeStyle = AppThemeStyle.MATERIAL_YOU,
      themeMode = ThemeMode.DARK
    )
  )

  @Before
  fun setup() {
    composeTestRule.setContent {
      LiquidGlassCalculatorTheme(
        themeStyle = prefsState.themeStyle,
        themeMode = prefsState.themeMode,
        accentPreset = prefsState.accentPreset
      ) {
        MainScreen(
          preferences = prefsState,
          history = emptyList(),
          onUpdatePreferences = { prefsState = it },
          onAddHistory = {},
          onToggleFavoriteHistory = {},
          onDeleteHistory = {},
          onClearHistory = {}
        )
      }
    }
  }

  @Test
  fun calixRapidTapsUndoRedoTabSwitchAndMaterialThemeWork() {
    composeTestRule.onNodeWithText("7").performClick()
    composeTestRule.onNodeWithContentDescription("Add").performClick()
    composeTestRule.onNodeWithText("3").performClick()
    composeTestRule.onNodeWithContentDescription("Equals").performClick()
    composeTestRule.onNodeWithText("10").assertExists()

    composeTestRule.onNodeWithContentDescription("Undo").performClick()
    composeTestRule.onNodeWithText("7+3").assertExists()
    composeTestRule.onNodeWithContentDescription("Redo").performClick()
    composeTestRule.onNodeWithText("10").assertExists()

    composeTestRule.onNodeWithText("EMI").performClick()
    composeTestRule.onNodeWithText("Monthly EMI").assertExists()

    composeTestRule.onNodeWithText("Calculator").performClick()
    composeTestRule.onNodeWithContentDescription("All Clear").performClick()
    composeTestRule.onNodeWithText("0").assertExists()
  }
}
