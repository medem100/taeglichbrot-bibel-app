/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviewSurface
import dev.soltau.taeglichbrot.core.designsystem.preview.TbPreviews
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Varianten nach design/components/Button.md. Höchstens ein [Filled] pro Screen (D33). */
public enum class TbButtonVariant { Filled, Tonal, Outlined, Text, Quiet }

/** Small (40 dp) ist der Standard, Medium (56 dp) nur für die eine Hauptaktion eines großen Moments. */
public enum class TbButtonSize { Small, Medium }

private val MediumHeight = 56.dp
private val MediumHorizontalPadding = 24.dp
private val ButtonIconSize = 18.dp

/**
 * Button von Täglich Brot. Text in `label-large`, Satzanfang groß, höchstens drei Wörter.
 * Die Tippfläche ist immer mindestens 48 × 48 dp (M3 erzwingt das).
 */
@Composable
public fun TbButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: TbButtonVariant = TbButtonVariant.Filled,
    size: TbButtonSize = TbButtonSize.Small,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
) {
    val sized = when (size) {
        TbButtonSize.Small -> modifier
        TbButtonSize.Medium -> modifier.heightIn(min = MediumHeight)
    }
    val padding = when (size) {
        TbButtonSize.Small -> ButtonDefaults.ContentPadding
        TbButtonSize.Medium -> PaddingValues(horizontal = MediumHorizontalPadding)
    }
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(ButtonIconSize))
            Spacer(Modifier.size(TbTheme.spacing.space2))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
    when (variant) {
        TbButtonVariant.Filled ->
            Button(onClick, sized, enabled, contentPadding = padding, content = content)

        TbButtonVariant.Tonal ->
            FilledTonalButton(onClick, sized, enabled, contentPadding = padding, content = content)

        TbButtonVariant.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            border = BorderStroke(
                1.dp,
                if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant,
            ),
            // D49: Deaktivierter Text bleibt lesbar (Kontrast ≥ 4,5:1), z. B. »Notfall-Pause morgen wieder«.
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            contentPadding = padding,
            content = content,
        )

        TbButtonVariant.Text -> TextButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant),
            contentPadding = padding,
            content = content,
        )

        TbButtonVariant.Quiet -> TextButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            contentPadding = padding,
            content = content,
        )
    }
}

@TbPreviews
@Composable
internal fun TbButtonPreview() {
    TbPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space2)) {
            TbButton(stringResource(R.string.preview_read_now), {}, icon = TbIcons.menuBook)
            TbButton(stringResource(R.string.preview_continue), {}, variant = TbButtonVariant.Tonal)
            TbButton(stringResource(R.string.preview_turn_on), {}, variant = TbButtonVariant.Outlined)
            TbButton(stringResource(R.string.preview_continue), {}, variant = TbButtonVariant.Text)
            TbButton(stringResource(R.string.preview_cancel), {}, variant = TbButtonVariant.Quiet)
            TbButton(
                stringResource(R.string.preview_read_now),
                {},
                Modifier.fillMaxWidth().padding(top = TbTheme.spacing.space2),
                size = TbButtonSize.Medium,
            )
            TbButton(stringResource(R.string.preview_read_now), {}, enabled = false)
        }
    }
}
