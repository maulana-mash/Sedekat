package com.sedekat.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Pure vector icon system for Sedekat (1.8dp uniform rounded stroke, zero emojis).
 */
object SedekatIcons {

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.85f,
        block: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }.build()

    val HomePulse: ImageVector by lazy {
        strokeIcon("HomePulse") {
            // Clean heart-pulse silhouette
            moveTo(3f, 12f)
            lineTo(7f, 12f)
            lineTo(9.5f, 6.5f)
            lineTo(13.5f, 17.5f)
            lineTo(16.5f, 12f)
            lineTo(21f, 12f)
        }
    }

    val MapPin: ImageVector by lazy {
        strokeIcon("MapPin") {
            moveTo(12f, 21f)
            curveTo(12f, 21f, 18.5f, 15.4f, 18.5f, 10f)
            arcTo(6.5f, 6.5f, 0f, true, false, 5.5f, 10f)
            curveTo(5.5f, 15.4f, 12f, 21f, 12f, 21f)
            close()
            moveTo(14.5f, 10f)
            arcTo(2.5f, 2.5f, 0f, true, true, 9.5f, 10f)
            arcTo(2.5f, 2.5f, 0f, true, true, 14.5f, 10f)
        }
    }

    val ChatBubble: ImageVector by lazy {
        strokeIcon("ChatBubble") {
            moveTo(20f, 11.5f)
            curveTo(20f, 15.6f, 16.4f, 19f, 12f, 19f)
            curveTo(10.7f, 19f, 9.5f, 18.7f, 8.4f, 18.2f)
            lineTo(4f, 19.5f)
            lineTo(5.2f, 15.6f)
            curveTo(4.4f, 14.4f, 4f, 13f, 4f, 11.5f)
            curveTo(4f, 7.4f, 7.6f, 4f, 12f, 4f)
            curveTo(16.4f, 4f, 20f, 7.4f, 20f, 11.5f)
            close()
        }
    }

    val CameraMoment: ImageVector by lazy {
        strokeIcon("CameraMoment") {
            moveTo(5f, 7f)
            lineTo(7.5f, 7f)
            lineTo(9.2f, 4.8f)
            lineTo(14.8f, 4.8f)
            lineTo(16.5f, 7f)
            lineTo(19f, 7f)
            curveTo(20.1f, 7f, 21f, 7.9f, 21f, 9f)
            lineTo(21f, 18f)
            curveTo(21f, 19.1f, 20.1f, 20f, 19f, 20f)
            lineTo(5f, 20f)
            curveTo(3.9f, 20f, 3f, 19.1f, 3f, 18f)
            lineTo(3f, 9f)
            curveTo(3f, 7.9f, 3.9f, 7f, 5f, 7f)
            close()
            moveTo(15.5f, 13.5f)
            arcTo(3.5f, 3.5f, 0f, true, true, 8.5f, 13.5f)
            arcTo(3.5f, 3.5f, 0f, true, true, 15.5f, 13.5f)
        }
    }

    val SettingsGear: ImageVector by lazy {
        strokeIcon("SettingsGear") {
            // Clean symmetrical tuning sliders
            moveTo(4f, 7f)
            lineTo(10f, 7f)
            moveTo(14f, 7f)
            lineTo(20f, 7f)
            moveTo(14f, 7f)
            arcTo(2f, 2f, 0f, true, true, 10f, 7f)
            arcTo(2f, 2f, 0f, true, true, 14f, 7f)

            moveTo(4f, 17f)
            lineTo(14f, 17f)
            moveTo(18f, 17f)
            lineTo(20f, 17f)
            moveTo(18f, 17f)
            arcTo(2f, 2f, 0f, true, true, 14f, 17f)
            arcTo(2f, 2f, 0f, true, true, 18f, 17f)
        }
    }

    val SendArrow: ImageVector by lazy {
        strokeIcon("SendArrow") {
            moveTo(21f, 3f)
            lineTo(10f, 14f)
            moveTo(21f, 3f)
            lineTo(14.5f, 21f)
            lineTo(10f, 14f)
            lineTo(3f, 9.5f)
            lineTo(21f, 3f)
            close()
        }
    }

    val SparkNudge: ImageVector by lazy {
        strokeIcon("SparkNudge") {
            moveTo(12f, 20.5f)
            curveTo(12f, 20.5f, 4f, 15.2f, 4f, 9.5f)
            curveTo(4f, 6.7f, 6.2f, 4.5f, 8.8f, 4.5f)
            curveTo(10.4f, 4.5f, 11.4f, 5.4f, 12f, 6.4f)
            curveTo(12.6f, 5.4f, 13.6f, 4.5f, 15.2f, 4.5f)
            curveTo(17.8f, 4.5f, 20f, 6.7f, 20f, 9.5f)
            curveTo(20f, 15.2f, 12f, 20.5f, 12f, 20.5f)
            close()
        }
    }

    val Battery: ImageVector by lazy {
        strokeIcon("Battery") {
            moveTo(4f, 8f)
            lineTo(17f, 8f)
            curveTo(18.1f, 8f, 19f, 8.9f, 19f, 10f)
            lineTo(19f, 14f)
            curveTo(19f, 15.1f, 18.1f, 16f, 17f, 16f)
            lineTo(4f, 16f)
            curveTo(2.9f, 16f, 2f, 15.1f, 2f, 14f)
            lineTo(2f, 10f)
            curveTo(2f, 8.9f, 2.9f, 8f, 4f, 8f)
            close()
            moveTo(22f, 10.5f)
            lineTo(22f, 13.5f)
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, true, true, 17.6f, 6.3f)
            moveTo(20f, 4f)
            lineTo(20f, 8f)
            lineTo(16f, 8f)
        }
    }

    val CompassRoute: ImageVector by lazy {
        strokeIcon("CompassRoute") {
            moveTo(3f, 11f)
            lineTo(21f, 3f)
            lineTo(13f, 21f)
            lineTo(11f, 13f)
            lineTo(3f, 11f)
            close()
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            moveTo(12f, 4f)
            lineTo(12f, 15f)
            moveTo(7.5f, 10.5f)
            lineTo(12f, 15f)
            lineTo(16.5f, 10.5f)
            moveTo(4f, 19f)
            lineTo(20f, 19f)
        }
    }

    val Copy: ImageVector by lazy {
        strokeIcon("Copy") {
            moveTo(9f, 9f)
            lineTo(19f, 9f)
            curveTo(20.1f, 9f, 21f, 9.9f, 21f, 11f)
            lineTo(21f, 19f)
            curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
            lineTo(9f, 21f)
            curveTo(7.9f, 21f, 7f, 20.1f, 7f, 19f)
            lineTo(7f, 11f)
            curveTo(7f, 9.9f, 7.9f, 9f, 9f, 9f)
            close()
            moveTo(5f, 15f)
            lineTo(4f, 15f)
            curveTo(3.4f, 15f, 3f, 14.6f, 3f, 14f)
            lineTo(3f, 5f)
            curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
            lineTo(14f, 3f)
            curveTo(14.6f, 3f, 15f, 3.4f, 15f, 4f)
            lineTo(15f, 5f)
        }
    }

    val Share: ImageVector by lazy {
        strokeIcon("Share") {
            moveTo(18f, 6f)
            arcTo(2.5f, 2.5f, 0f, true, true, 13f, 6f)
            arcTo(2.5f, 2.5f, 0f, true, true, 18f, 6f)
            moveTo(9f, 12f)
            arcTo(2.5f, 2.5f, 0f, true, true, 4f, 12f)
            arcTo(2.5f, 2.5f, 0f, true, true, 9f, 12f)
            moveTo(18f, 18f)
            arcTo(2.5f, 2.5f, 0f, true, true, 13f, 18f)
            arcTo(2.5f, 2.5f, 0f, true, true, 18f, 18f)
            moveTo(8.7f, 10.7f)
            lineTo(13.3f, 7.3f)
            moveTo(8.7f, 13.3f)
            lineTo(13.3f, 16.7f)
        }
    }

    val SwitchCamera: ImageVector by lazy {
        strokeIcon("SwitchCamera") {
            moveTo(17f, 3f)
            lineTo(20f, 6f)
            lineTo(17f, 9f)
            moveTo(4f, 11f)
            lineTo(4f, 9f)
            curveTo(4f, 7.3f, 5.3f, 6f, 7f, 6f)
            lineTo(20f, 6f)
            moveTo(7f, 21f)
            lineTo(4f, 18f)
            lineTo(7f, 15f)
            moveTo(20f, 13f)
            lineTo(20f, 15f)
            curveTo(20f, 16.7f, 18.7f, 18f, 17f, 18f)
            lineTo(4f, 18f)
        }
    }

    val BackArrow: ImageVector by lazy {
        strokeIcon("BackArrow") {
            moveTo(19f, 12f)
            lineTo(5f, 12f)
            moveTo(11f, 6f)
            lineTo(5f, 12f)
            lineTo(11f, 18f)
        }
    }

    val CloseX: ImageVector by lazy {
        strokeIcon("CloseX") {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            moveTo(5f, 12.5f)
            lineTo(9.5f, 17f)
            lineTo(19f, 7.5f)
        }
    }

    val MoonQuiet: ImageVector by lazy {
        strokeIcon("MoonQuiet") {
            moveTo(20f, 14.5f)
            arcTo(8f, 8f, 0f, true, true, 9.5f, 4f)
            arcTo(6.2f, 6.2f, 0f, false, false, 20f, 14.5f)
            close()
        }
    }

    val ShieldBattery: ImageVector by lazy {
        strokeIcon("ShieldBattery") {
            moveTo(12f, 3f)
            lineTo(19f, 6f)
            lineTo(19f, 11.5f)
            curveTo(19f, 16f, 15.8f, 19.6f, 12f, 21f)
            curveTo(8.2f, 19.6f, 5f, 16f, 5f, 11.5f)
            lineTo(5f, 6f)
            lineTo(12f, 3f)
            close()
            moveTo(12.5f, 8.5f)
            lineTo(10f, 12.5f)
            lineTo(12.5f, 12.5f)
            lineTo(11.5f, 16f)
            lineTo(14.5f, 11.5f)
            lineTo(12f, 11.5f)
            close()
        }
    }

    val DiceShuffle: ImageVector by lazy {
        strokeIcon("DiceShuffle") {
            moveTo(16f, 3f)
            lineTo(21f, 3f)
            lineTo(21f, 8f)
            moveTo(4f, 20f)
            lineTo(21f, 3f)
            moveTo(21f, 16f)
            lineTo(21f, 21f)
            lineTo(16f, 21f)
            moveTo(15f, 15f)
            lineTo(21f, 21f)
            moveTo(4f, 4f)
            lineTo(9f, 9f)
        }
    }
}
