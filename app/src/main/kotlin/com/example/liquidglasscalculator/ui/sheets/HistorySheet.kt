package com.example.liquidglasscalculator.ui.sheets

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.data.HistoryEntry
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal fun filterHistoryEntries(
  entries: List<HistoryEntry>,
  query: String,
  favoritesOnly: Boolean
): List<HistoryEntry> {
  val trimmed = query.trim().lowercase()
  return entries.filter { entry ->
    val matchesFav = !favoritesOnly || entry.isFavorite
    val matchesQuery = trimmed.isEmpty() ||
      entry.expression.lowercase().contains(trimmed) ||
      entry.result.lowercase().contains(trimmed)
    matchesFav && matchesQuery
  }
}

@Composable
fun HistorySheet(
  visible: Boolean,
  entries: List<HistoryEntry>,
  haptics: AppHaptics,
  onInsertResult: (HistoryEntry) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onShareEntry: (HistoryEntry) -> Unit,
  onDelete: (Long) -> Unit,
  onClearAll: () -> Unit,
  onToast: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalCalcPalette.current
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current

  var searchQuery by remember { mutableStateOf("") }
  var favoritesOnly by remember { mutableStateOf(false) }

  val favCount = remember(entries) { entries.count { it.isFavorite } }
  val filteredEntries = remember(entries, searchQuery, favoritesOnly) {
    filterHistoryEntries(entries, searchQuery, favoritesOnly)
  }

  ExpressiveOverlaySheet(visible = visible, onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(
            text = "Smart History",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
          )
          Text(
            text = if (entries.isEmpty()) "No calculations yet" else "Tap to reuse answer • Star to favourite",
            fontSize = 12.sp,
            color = palette.textMuted
          )
        }
        if (entries.isNotEmpty()) {
          TextButton(
            onClick = {
              haptics.action()
              searchQuery = ""
              favoritesOnly = false
              onClearAll()
            }
          ) {
            Text(
              text = "Clear all",
              color = palette.danger,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }

      if (entries.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Search Bar
          Row(
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(palette.sheetSurface)
              .border(1.dp, palette.divider, RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = AppIcons.Search,
              contentDescription = "Search history",
              tint = palette.textMuted,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier.weight(1f),
              contentAlignment = Alignment.CenterStart
            ) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = "Search expressions or results",
                  fontSize = 12.5.sp,
                  color = palette.textMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                textStyle = TextStyle(
                  color = palette.textPrimary,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Normal
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth()
              )
            }
            if (searchQuery.isNotEmpty()) {
              Icon(
                imageVector = AppIcons.Close,
                contentDescription = "Clear search",
                tint = palette.textMuted,
                modifier = Modifier
                  .size(16.dp)
                  .clickable {
                    haptics.tap()
                    searchQuery = ""
                  }
              )
            }
          }

          // Starred Filter Pill
          val favBg by animateColorAsState(
            targetValue = if (favoritesOnly) palette.accentSoft else palette.pillTrack,
            animationSpec = AppMotion.colorTransition(),
            label = "fav_filter_bg"
          )
          Row(
            modifier = Modifier
              .height(40.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(favBg)
              .border(
                width = 1.dp,
                color = if (favoritesOnly) palette.accent else palette.divider,
                shape = RoundedCornerShape(14.dp)
              )
              .clickable {
                haptics.tap()
                favoritesOnly = !favoritesOnly
              }
              .padding(horizontal = 12.dp)
              .semantics { contentDescription = "Filter favourites" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Icon(
              imageVector = if (favoritesOnly) AppIcons.StarFilled else AppIcons.StarOutline,
              contentDescription = null,
              tint = if (favoritesOnly) palette.accent else palette.textSecondary,
              modifier = Modifier.size(15.dp)
            )
            Text(
              text = "$favCount",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (favoritesOnly) palette.accent else palette.textSecondary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (entries.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(palette.sheetSurface),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = AppIcons.History,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(26.dp)
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Your recent calculations appear here",
              fontSize = 14.sp,
              color = palette.textMuted
            )
          }
        }
      } else if (filteredEntries.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = if (favoritesOnly && favCount == 0) {
              "No favourite calculations yet"
            } else {
              "No matching calculations found"
            },
            fontSize = 13.5.sp,
            color = palette.textMuted
          )
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
        ) {
          items(items = filteredEntries, key = { it.id }) { entry ->
            val dismissState = rememberSwipeToDismissBoxState()
            val formattedTime = remember(entry.timestampMillis) {
              formatTimestamp(entry.timestampMillis)
            }

            LaunchedEffect(dismissState.currentValue) {
              if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart ||
                dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd
              ) {
                haptics.action()
                onDelete(entry.id)
              }
            }

            SwipeToDismissBox(
              modifier = Modifier.animateItem(),
              state = dismissState,
              enableDismissFromStartToEnd = false,
              backgroundContent = {
                val isDragging = dismissState.targetValue != SwipeToDismissBoxValue.Settled
                val bgColor by animateColorAsState(
                  targetValue = if (isDragging) palette.danger.copy(alpha = 0.22f) else Color.Transparent,
                  label = "dismiss_bg"
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                  contentAlignment = Alignment.CenterEnd
                ) {
                  if (isDragging) {
                    Icon(
                      imageVector = AppIcons.Delete,
                      contentDescription = "Delete",
                      tint = palette.danger,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(20.dp))
                  .background(palette.sheetSurface)
                  .border(
                    width = 1.dp,
                    color = if (entry.isFavorite) palette.accent.copy(alpha = 0.45f) else palette.divider,
                    shape = RoundedCornerShape(20.dp)
                  )
                  .clickable {
                    haptics.tap()
                    onInsertResult(entry)
                  }
                  .padding(start = 15.dp, end = 8.dp, top = 11.dp, bottom = 11.dp)
                  .semantics {
                    contentDescription = "Insert result ${entry.result} from ${entry.expression}"
                  },
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = entry.expression,
                    fontSize = 13.5.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "= ${entry.result}",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = formattedTime,
                    fontSize = 11.sp,
                    color = palette.textMuted
                  )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  HistoryMiniActionBtn(
                    icon = if (entry.isFavorite) AppIcons.StarFilled else AppIcons.StarOutline,
                    tint = if (entry.isFavorite) palette.accent else palette.textSecondary,
                    desc = if (entry.isFavorite) "Remove favourite" else "Favourite calculation",
                    onClick = {
                      haptics.tap()
                      onToggleFavorite(entry.id)
                    }
                  )
                  HistoryMiniActionBtn(
                    icon = AppIcons.Copy,
                    tint = palette.textSecondary,
                    desc = "Copy result ${entry.result}",
                    onClick = {
                      haptics.tap()
                      clipboard.setText(AnnotatedString(entry.result))
                      onToast("Copied ${entry.result}")
                    }
                  )
                  HistoryMiniActionBtn(
                    icon = AppIcons.Share,
                    tint = palette.textSecondary,
                    desc = "Share ${entry.expression}",
                    onClick = {
                      haptics.operator()
                      onShareEntry(entry)
                    }
                  )
                  HistoryMiniActionBtn(
                    icon = AppIcons.Delete,
                    tint = palette.danger,
                    desc = "Delete history item ${entry.expression}",
                    onClick = {
                      haptics.action()
                      onDelete(entry.id)
                    }
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HistoryMiniActionBtn(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  desc: String,
  onClick: () -> Unit
) {
  val palette = LocalCalcPalette.current
  Box(
    modifier = Modifier
      .size(32.dp)
      .clip(CircleShape)
      .background(palette.pillTrack)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick
      )
      .semantics { contentDescription = desc },
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(15.dp)
    )
  }
}

private val timeFmt = ThreadLocal.withInitial { SimpleDateFormat("h:mm a", Locale.getDefault()) }
private val dayFmt = ThreadLocal.withInitial { SimpleDateFormat("d MMM", Locale.getDefault()) }
private val fullFmt = ThreadLocal.withInitial { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

private fun formatTimestamp(millis: Long): String {
  if (millis <= 0L) return "Unknown time"
  val date = Date(millis)
  val nowCal = Calendar.getInstance()
  val itemCal = Calendar.getInstance().apply { time = date }
  val timeStr = timeFmt.get()?.format(date).orEmpty()

  return when {
    nowCal.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) &&
      nowCal.get(Calendar.DAY_OF_YEAR) == itemCal.get(Calendar.DAY_OF_YEAR) -> {
      "Today, $timeStr"
    }
    nowCal.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) &&
      nowCal.get(Calendar.DAY_OF_YEAR) - itemCal.get(Calendar.DAY_OF_YEAR) == 1 -> {
      "Yesterday, $timeStr"
    }
    nowCal.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) -> {
      "${dayFmt.get()?.format(date).orEmpty()}, $timeStr"
    }
    else -> {
      "${fullFmt.get()?.format(date).orEmpty()}, $timeStr"
    }
  }
}
