package com.example.liquidglasscalculator

import androidx.compose.runtime.Composable
import com.example.liquidglasscalculator.data.AppPreferences
import com.example.liquidglasscalculator.data.HistoryEntry
import com.example.liquidglasscalculator.ui.main.MainScreen

@Composable
fun MainNavigation(
  preferences: AppPreferences = AppPreferences(),
  history: List<HistoryEntry> = emptyList(),
  onUpdatePreferences: (AppPreferences) -> Unit = {},
  onAddHistory: (HistoryEntry) -> Unit = {},
  onDeleteHistory: (Long) -> Unit = {},
  onClearHistory: () -> Unit = {}
) {
  MainScreen(
    preferences = preferences,
    history = history,
    onUpdatePreferences = onUpdatePreferences,
    onAddHistory = onAddHistory,
    onDeleteHistory = onDeleteHistory,
    onClearHistory = onClearHistory
  )
}
