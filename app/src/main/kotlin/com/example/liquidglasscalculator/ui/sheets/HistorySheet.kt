package com.example.liquidglasscalculator.ui.sheets

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.data.HistoryEntry
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
  entries: List<HistoryEntry>,
  haptics: AppHaptics,
  onRestore: (HistoryEntry) -> Unit,
  onDelete: (Long) -> Unit,
  onClearAll: () -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalCalcPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetBackground,
    contentColor = palette.textPrimary,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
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
            text = "History",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
          )
          Text(
            text = if (entries.isEmpty()) "No calculations yet" else "Tap to restore • Swipe to delete",
            fontSize = 12.sp,
            color = palette.textMuted
          )
        }
        if (entries.isNotEmpty()) {
          TextButton(
            onClick = {
              haptics.action()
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

      Spacer(modifier = Modifier.height(14.dp))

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
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
        ) {
          items(items = entries, key = { it.id }) { entry ->
            val dismissState = rememberSwipeToDismissBoxState()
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
              backgroundContent = {
                val bgColor by animateColorAsState(
                  targetValue = if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
                    palette.danger.copy(alpha = 0.25f)
                  } else {
                    Color.Transparent
                  },
                  label = "dismiss_bg"
                )
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                  contentAlignment = Alignment.CenterEnd
                ) {
                  Icon(
                    imageVector = AppIcons.Delete,
                    contentDescription = "Delete",
                    tint = palette.danger,
                    modifier = Modifier.size(20.dp)
                  )
                }
              }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(20.dp))
                  .background(palette.sheetSurface)
                  .border(1.dp, palette.divider, RoundedCornerShape(20.dp))
                  .clickable {
                    haptics.tap()
                    onRestore(entry)
                  }
                  .padding(horizontal = 16.dp, vertical = 14.dp)
                  .semantics {
                    contentDescription = "Restore ${entry.expression} equals ${entry.result}"
                  },
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = entry.expression,
                    fontSize = 14.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "= ${entry.result}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = formatTimestamp(entry.timestampMillis),
                    fontSize = 11.sp,
                    color = palette.textMuted
                  )
                  IconButton(
                    onClick = {
                      haptics.operator()
                      onDelete(entry.id)
                    },
                    modifier = Modifier.size(28.dp)
                  ) {
                    Icon(
                      imageVector = AppIcons.Delete,
                      contentDescription = "Delete entry",
                      tint = palette.textMuted,
                      modifier = Modifier.size(16.dp)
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
}

private fun formatTimestamp(millis: Long): String {
  val now = System.currentTimeMillis()
  val diffMin = ((now - millis) / 60_000L).coerceAtLeast(0)
  return when {
    diffMin < 1 -> "Just now"
    diffMin < 60 -> "${diffMin}m ago"
    diffMin < 24 * 60 -> "${diffMin / 60}h ago"
    else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))
  }
}
