/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

private const val SPATIAL_DAMPING = 0.9f
private const val EFFECTS_DAMPING = 1f
private const val STIFFNESS_FAST_SPATIAL = 1400f
private const val STIFFNESS_DEFAULT_SPATIAL = 700f
private const val STIFFNESS_SLOW_SPATIAL = 300f
private const val STIFFNESS_FAST_EFFECTS = 3800f
private const val STIFFNESS_DEFAULT_EFFECTS = 1600f
private const val STIFFNESS_SLOW_EFFECTS = 800f

/**
 * Federn aus design/motion.md (M3 Standard-Motion-Schema, nicht Expressive). Spatial bewegt Position und Größe,
 * Effects ändert Farbe und Deckkraft (Dämpfung 1, ohne Nachfedern). Dieselben Werte setzt [TaeglichBrotTheme]
 * über MotionScheme.standard() für die M3-Komponenten.
 */
public object TbMotion {
    public fun <T> fastSpatial(): SpringSpec<T> = spring(SPATIAL_DAMPING, STIFFNESS_FAST_SPATIAL)

    public fun <T> defaultSpatial(): SpringSpec<T> = spring(SPATIAL_DAMPING, STIFFNESS_DEFAULT_SPATIAL)

    public fun <T> slowSpatial(): SpringSpec<T> = spring(SPATIAL_DAMPING, STIFFNESS_SLOW_SPATIAL)

    public fun <T> fastEffects(): SpringSpec<T> = spring(EFFECTS_DAMPING, STIFFNESS_FAST_EFFECTS)

    public fun <T> defaultEffects(): SpringSpec<T> = spring(EFFECTS_DAMPING, STIFFNESS_DEFAULT_EFFECTS)

    public fun <T> slowEffects(): SpringSpec<T> = spring(EFFECTS_DAMPING, STIFFNESS_SLOW_EFFECTS)
}
