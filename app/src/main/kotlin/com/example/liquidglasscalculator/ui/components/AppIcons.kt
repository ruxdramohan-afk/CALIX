package com.example.liquidglasscalculator.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {

  val History: ImageVector by lazy {
    ImageVector.Builder(
      name = "History",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(3f, 12f)
        arcToRelative(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 2.64f, 6.36f)
        moveTo(3f, 12f)
        lineTo(3f, 7f)
        moveTo(3f, 12f)
        lineTo(8f, 12f)
        moveTo(12f, 7f)
        lineTo(12f, 12f)
        lineTo(15.5f, 14f)
      }
    }.build()
  }

  val Settings: ImageVector by lazy {
    ImageVector.Builder(
      name = "Settings",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        // Minimal slider/tune icon (distinctive, super crisp at 22dp)
        moveTo(4f, 7f)
        lineTo(20f, 7f)
        moveTo(4f, 17f)
        lineTo(20f, 17f)
        moveTo(4f, 12f)
        lineTo(20f, 12f)
      }
      path(
        fill = SolidColor(Color.Black),
        stroke = null
      ) {
        moveTo(9f, 7f)
        moveToRelative(-2.1f, 0f)
        arcToRelative(2.1f, 2.1f, 0f, true, true, 4.2f, 0f)
        arcToRelative(2.1f, 2.1f, 0f, true, true, -4.2f, 0f)
        moveTo(15f, 12f)
        moveToRelative(-2.1f, 0f)
        arcToRelative(2.1f, 2.1f, 0f, true, true, 4.2f, 0f)
        arcToRelative(2.1f, 2.1f, 0f, true, true, -4.2f, 0f)
        moveTo(10f, 17f)
        moveToRelative(-2.1f, 0f)
        arcToRelative(2.1f, 2.1f, 0f, true, true, 4.2f, 0f)
        arcToRelative(2.1f, 2.1f, 0f, true, true, -4.2f, 0f)
      }
    }.build()
  }

  val Copy: ImageVector by lazy {
    ImageVector.Builder(
      name = "Copy",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(9f, 9f)
        lineTo(19f, 9f)
        arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
        lineTo(21f, 19f)
        arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
        lineTo(9f, 21f)
        arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
        lineTo(7f, 11f)
        arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
        close()
        moveTo(15f, 9f)
        lineTo(15f, 5f)
        arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
        lineTo(5f, 3f)
        arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
        lineTo(3f, 13f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
        lineTo(7f, 15f)
      }
    }.build()
  }

  val Paste: ImageVector by lazy {
    ImageVector.Builder(
      name = "Paste",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(9f, 5f)
        lineTo(7f, 5f)
        arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
        lineTo(5f, 19f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
        lineTo(17f, 21f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
        lineTo(19f, 7f)
        arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
        lineTo(15f, 5f)
        moveTo(9f, 3f)
        lineTo(15f, 3f)
        arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
        lineTo(16f, 6f)
        arcToRelative(1f, 1f, 0f, false, true, -1f, 1f)
        lineTo(9f, 7f)
        arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
        lineTo(8f, 4f)
        arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
        close()
      }
    }.build()
  }

  val Share: ImageVector by lazy {
    ImageVector.Builder(
      name = "Share",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(18f, 5f)
        moveToRelative(-2.5f, 0f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        moveTo(6f, 12f)
        moveToRelative(-2.5f, 0f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        moveTo(18f, 19f)
        moveToRelative(-2.5f, 0f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
        arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        moveTo(8.2f, 10.7f)
        lineTo(15.8f, 6.3f)
        moveTo(8.2f, 13.3f)
        lineTo(15.8f, 17.7f)
      }
    }.build()
  }

  val Delete: ImageVector by lazy {
    ImageVector.Builder(
      name = "Delete",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(4f, 7f)
        lineTo(20f, 7f)
        moveTo(10f, 11f)
        lineTo(10f, 17f)
        moveTo(14f, 11f)
        lineTo(14f, 17f)
        moveTo(5f, 7f)
        lineTo(6f, 19f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
        lineTo(16f, 21f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
        lineTo(19f, 7f)
        moveTo(9f, 7f)
        lineTo(9f, 4f)
        arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
        lineTo(14f, 3f)
        arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
        lineTo(15f, 7f)
      }
    }.build()
  }

  val Reset: ImageVector by lazy {
    ImageVector.Builder(
      name = "Reset",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(3f, 12f)
        arcToRelative(9f, 9f, 0f, true, false, 3f, -6.7f)
        lineTo(3f, 8f)
        moveTo(3f, 3f)
        lineTo(3f, 8f)
        lineTo(8f, 8f)
      }
    }.build()
  }

  val Check: ImageVector by lazy {
    ImageVector.Builder(
      name = "Check",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.4f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(5f, 12.5f)
        lineTo(9.5f, 17f)
        lineTo(19f, 7f)
      }
    }.build()
  }

  val Close: ImageVector by lazy {
    ImageVector.Builder(
      name = "Close",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(6f, 6f)
        lineTo(18f, 18f)
        moveTo(18f, 6f)
        lineTo(6f, 18f)
      }
    }.build()
  }

  val Search: ImageVector by lazy {
    ImageVector.Builder(
      name = "Search",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(11f, 4f)
        arcToRelative(7f, 7f, 0f, true, true, -0.01f, 0f)
        moveTo(20f, 20f)
        lineTo(16f, 16f)
      }
    }.build()
  }

  val StarFilled: ImageVector by lazy {
    ImageVector.Builder(
      name = "StarFilled",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        stroke = null
      ) {
        moveTo(12f, 2.6f)
        lineTo(14.9f, 8.5f)
        lineTo(21.4f, 9.4f)
        lineTo(16.7f, 14f)
        lineTo(17.8f, 20.5f)
        lineTo(12f, 17.4f)
        lineTo(6.2f, 20.5f)
        lineTo(7.3f, 14f)
        lineTo(2.6f, 9.4f)
        lineTo(9.1f, 8.5f)
        close()
      }
    }.build()
  }

  val StarOutline: ImageVector by lazy {
    ImageVector.Builder(
      name = "StarOutline",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.85f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(12f, 2.8f)
        lineTo(14.8f, 8.6f)
        lineTo(21.2f, 9.5f)
        lineTo(16.6f, 14f)
        lineTo(17.7f, 20.3f)
        lineTo(12f, 17.3f)
        lineTo(6.3f, 20.3f)
        lineTo(7.4f, 14f)
        lineTo(2.8f, 9.5f)
        lineTo(9.2f, 8.6f)
        close()
      }
    }.build()
  }

  val Undo: ImageVector by lazy {
    ImageVector.Builder(
      name = "Undo",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(9f, 14f)
        lineTo(4f, 9f)
        lineTo(9f, 4f)
        moveTo(4f, 9f)
        lineTo(14.5f, 9f)
        arcToRelative(5.5f, 5.5f, 0f, true, true, 0f, 11f)
        lineTo(11f, 20f)
      }
    }.build()
  }

  val Redo: ImageVector by lazy {
    ImageVector.Builder(
      name = "Redo",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(15f, 14f)
        lineTo(20f, 9f)
        lineTo(15f, 4f)
        moveTo(20f, 9f)
        lineTo(9.5f, 9f)
        arcToRelative(5.5f, 5.5f, 0f, true, false, 0f, 11f)
        lineTo(13f, 20f)
      }
    }.build()
  }

  val ImageCard: ImageVector by lazy {
    ImageVector.Builder(
      name = "ImageCard",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f
    ).apply {
      path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(4f, 5f)
        lineTo(20f, 5f)
        arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
        lineTo(22f, 17f)
        arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
        lineTo(4f, 19f)
        arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
        lineTo(2f, 7f)
        arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
        close()
        moveTo(3.5f, 17f)
        lineTo(9f, 11.5f)
        lineTo(13f, 15.5f)
        lineTo(16f, 12.5f)
        lineTo(20.5f, 17f)
        moveTo(15.5f, 9f)
        moveToRelative(-1.2f, 0f)
        arcToRelative(1.2f, 1.2f, 0f, true, true, 2.4f, 0f)
        arcToRelative(1.2f, 1.2f, 0f, true, true, -2.4f, 0f)
      }
    }.build()
  }
}
