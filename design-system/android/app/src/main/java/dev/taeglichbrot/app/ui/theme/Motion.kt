package dev.taeglichbrot.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Motion nach motion.md: M3 Standard-Motion-Schema (nicht Expressive, die App soll beruhigen).
 * Wenn material3 >= 1.4 genutzt wird, geht auch MaterialTheme.motionScheme (siehe Theme.kt).
 * Diese Werte funktionieren mit jeder Compose-Version.
 */
object Motion {
    // Federn: Spatial = Position/Größe, Effects = Farbe/Deckkraft (ohne Nachfedern)
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 1400f)
    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 700f)
    fun <T> slowSpatial(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 300f)
    fun <T> fastEffects(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 3800f)
    fun <T> defaultEffects(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)
    fun <T> slowEffects(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 800f)

    // Kurven
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StandardDecelerate = CubicBezierEasing(0f, 0f, 0f, 1f)
    val StandardAccelerate = CubicBezierEasing(0.3f, 0f, 1f, 1f)

    // Die sechs Dauern, die Täglich Brot nutzt (ms)
    const val Short3 = 150; const val Short4 = 200; const val Medium1 = 250
    const val Medium4 = 400; const val Long2 = 500

    /** Vers einblenden: 400 ms rein, 200 ms raus, Kurve standard. */
    fun <T> verseIn(): FiniteAnimationSpec<T> = tween(Medium4, easing = Standard)
    fun <T> verseOut(): FiniteAnimationSpec<T> = tween(Short4, easing = Standard)
    /** Screen-Wechsel: 500 ms, emphasized. */
    fun <T> screen(): FiniteAnimationSpec<T> = tween(Long2, easing = Emphasized)
}
