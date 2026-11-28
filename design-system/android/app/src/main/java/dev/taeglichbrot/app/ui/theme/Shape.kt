package dev.taeglichbrot.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** M3-Formskala. Volle Rundung (Pill) über CircleShape bzw. RoundedCornerShape(50). */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Abstände im 4-dp-Raster. */
object Spacing {
    val s1 = 4.dp  // space-1
    val s2 = 8.dp  // space-2
    val s3 = 12.dp  // space-3
    val s4 = 16.dp  // space-4
    val s6 = 24.dp  // space-6
    val s8 = 32.dp  // space-8
    val s12 = 48.dp  // space-12
}
