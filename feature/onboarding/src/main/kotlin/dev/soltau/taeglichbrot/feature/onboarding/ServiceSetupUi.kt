/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbButtonVariant
import dev.soltau.taeglichbrot.core.designsystem.component.TbDisclosure
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatus
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusCard
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBar
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Aktionen des Wegs zur Bedienungshilfe. Die Intents startet die Route. */
internal class ServiceSetupActions(
    val onAccept: () -> Unit,
    val onDismissHowto: () -> Unit,
    val onOpenAccessibilitySettings: () -> Unit,
    val onOpenAppInfo: () -> Unit,
)

/** Prominent Disclosure, wörtlich aus F01. */
@Composable
internal fun ServiceDisclosure(onAccept: () -> Unit, onDecline: () -> Unit, modifier: Modifier = Modifier) {
    TbDisclosure(
        title = stringResource(R.string.disclosure_title),
        paragraphs = listOf(
            stringResource(R.string.disclosure_body_1),
            stringResource(R.string.disclosure_body_2),
            stringResource(R.string.disclosure_body_3),
            stringResource(R.string.disclosure_body_4),
        ),
        acceptText = stringResource(R.string.disclosure_accept),
        declineText = stringResource(R.string.disclosure_decline),
        onAccept = onAccept,
        onDecline = onDecline,
        modifier = modifier,
    )
}

/** Kurze Anleitung vor der Systemeinstellung (F01); nach erfolgloser Rückkehr mit Hinweis auf D44. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HowtoSheet(state: ServiceSetupState, actions: ServiceSetupActions) {
    ModalBottomSheet(onDismissRequest = actions.onDismissHowto) {
        HowtoContent(state, actions)
    }
}

@Composable
internal fun HowtoContent(state: ServiceSetupState, actions: ServiceSetupActions) {
    val spacing = TbTheme.spacing
    Column(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = spacing.screenEdge, vertical = spacing.space4),
        verticalArrangement = Arrangement.spacedBy(spacing.space4),
    ) {
        if (state.restrictedHint) {
            Text(stringResource(R.string.restricted_settings), style = MaterialTheme.typography.bodyLarge)
            TbButton(
                stringResource(R.string.restricted_settings_cta),
                actions.onOpenAppInfo,
                Modifier.fillMaxWidth(),
                variant = TbButtonVariant.Outlined,
            )
        }
        Text(stringResource(R.string.a11y_howto), style = MaterialTheme.typography.bodyLarge)
        TbButton(stringResource(R.string.a11y_howto_cta), actions.onOpenAccessibilitySettings, Modifier.fillMaxWidth())
    }
}

/**
 * »Sperre einschalten« außerhalb des Onboardings (Startseite, Einstellungen): derselbe Hinweis vor der
 * Systemeinstellung. Bei erweitertem Schutz nur die Meldung.
 */
@Composable
internal fun EnableServiceScreen(
    state: ServiceSetupState,
    actions: ServiceSetupActions,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        if (state.advancedProtection) {
            Column {
                TbTopAppBar(
                    title = stringResource(R.string.disclosure_title),
                    onBack = onClose,
                    backContentDescription = stringResource(DsR.string.action_back),
                )
                TbStatusCard(
                    status = TbStatus.Error,
                    title = stringResource(R.string.advanced_protection),
                    modifier = Modifier.padding(TbTheme.spacing.screenEdge),
                )
            }
        } else {
            ServiceDisclosure(onAccept = actions.onAccept, onDecline = onClose)
        }
    }
    if (state.showHowto && !state.advancedProtection) HowtoSheet(state, actions)
}
