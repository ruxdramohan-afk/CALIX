package com.example.liquidglasscalculator.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.liquidglasscalculator.data.AppPreferences
import com.example.liquidglasscalculator.ui.theme.LiquidGlassCalculatorTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setup() {
    composeTestRule.setContent {
      LiquidGlassCalculatorTheme {
        MainScreen(
          preferences = AppPreferences(),
          history = emptyList(),
          onUpdatePreferences = {},
          onAddHistory = {},
          onDeleteHistory = {},
          onClearHistory = {}
        )
      }
    }
  }

  @Test
  fun calixCalculatorAndEmiTabsRender() {
    composeTestRule.onNodeWithText("Calculator").assertExists()
    composeTestRule.onNodeWithText("EMI").assertExists()
    composeTestRule.onNodeWithContentDescription("Open CALIX settings and themes").assertExists()
    composeTestRule.onNodeWithText("EMI").performClick()
    composeTestRule.onNodeWithText("Monthly EMI").assertExists()
  }
}
