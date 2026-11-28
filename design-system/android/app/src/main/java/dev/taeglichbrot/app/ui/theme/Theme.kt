package dev.taeglichbrot.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Theme »Täglich Brot · M3«. Dynamic Color bleibt bewusst aus: Sonst ersetzt Android
 * Gold und Waldgrün durch Farben aus dem Hintergrundbild.
 */
@Composable
fun TaeglichBrotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalVerseTypography provides VerseTypography()) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            // Ab material3 1.4: motionScheme = MotionScheme.standard(),
            content = content,
        )
    }
}

/** Zugriff: VerseStyle.current.body / .title / .hero */
object VerseStyle {
    val current: VerseTypography
        @Composable get() = LocalVerseTypography.current
}
