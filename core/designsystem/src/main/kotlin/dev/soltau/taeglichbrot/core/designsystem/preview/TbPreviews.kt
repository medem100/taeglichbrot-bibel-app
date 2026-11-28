/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Jede Komponente und jeder Screen zeigt sich hell, dunkel und mit 200 % Systemschrift (T13, docs/07). */
@Preview(name = "Hell", showBackground = true)
@Preview(name = "Dunkel", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Schrift 200 %", showBackground = true, fontScale = 2f)
public annotation class TbPreviews

/** Hintergrund und Seitenrand für Previews. */
@Composable
public fun TbPreviewSurface(content: @Composable () -> Unit) {
    TaeglichBrotTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Box(Modifier.padding(TbTheme.spacing.space4)) {
                content()
            }
        }
    }
}
