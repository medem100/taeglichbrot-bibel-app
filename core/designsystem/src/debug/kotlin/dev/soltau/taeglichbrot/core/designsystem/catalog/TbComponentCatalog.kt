/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.component.TbAppRowPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbButtonPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbDisclosurePreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbListItemPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbReadingPartsPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbReadingTimerPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbSegmentedButtonPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusCardPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBarPreview
import dev.soltau.taeglichbrot.core.designsystem.component.TbVerseCardPreview
import dev.soltau.taeglichbrot.core.designsystem.theme.TaeglichBrotTheme
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Vollbild-Komponenten bekommen im Katalog eine feste Höhe. */
private val DisclosureHeight = 640.dp

/** Ein Abschnitt des Katalogs. Der Name ist Entwicklersprache und erscheint nur im Debug-Build. */
public class TbCatalogSection(public val name: String, public val content: @Composable () -> Unit)

/** Alle Komponenten des Design Systems (T13). Nur im Debug-Build. */
public val TbCatalogSections: List<TbCatalogSection> = listOf(
    TbCatalogSection("TbButton") { TbButtonPreview() },
    TbCatalogSection("TbTopAppBar") { TbTopAppBarPreview() },
    TbCatalogSection("TbSegmentedButton") { TbSegmentedButtonPreview() },
    TbCatalogSection("TbListItem") { TbListItemPreview() },
    TbCatalogSection("TbStatusCard") { TbStatusCardPreview() },
    TbCatalogSection("TbVerseCard") { TbVerseCardPreview() },
    TbCatalogSection("TbReadingTimer") { TbReadingTimerPreview() },
    TbCatalogSection("TbDoneBanner, TbStreak, TbChapterEnd") { TbReadingPartsPreview() },
    TbCatalogSection("TbAppRow") { TbAppRowPreview() },
    TbCatalogSection("TbDisclosure") { Box(Modifier.height(DisclosureHeight)) { TbDisclosurePreview() } },
)

/** Katalog-Screen: alle Abschnitte untereinander. */
@Composable
public fun TbComponentCatalog(modifier: Modifier = Modifier) {
    TaeglichBrotTheme {
        Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            LazyColumn(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
                items(TbCatalogSections, key = { it.name }) { section ->
                    Text(
                        section.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(TbTheme.spacing.space4)
                            .semantics { heading() },
                    )
                    section.content()
                }
            }
        }
    }
}
