/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBar
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Ein Block der Datenschutzerklärung. */
internal sealed interface LegalBlock {
    data class Heading(val level: Int, val text: String) : LegalBlock

    data class Paragraph(val text: String) : LegalBlock

    data class Bullet(val text: String) : LegalBlock
}

/**
 * Liest das kleine Markdown der Datenschutzerklärung (Überschriften, Absätze, Aufzählungen). Front Matter von
 * GitHub Pages wird übersprungen, `**fett**` als normaler Text gezeigt.
 */
internal object LegalMarkdown {
    fun parse(markdown: String): List<LegalBlock> {
        val lines = markdown.lines().let { if (it.firstOrNull()?.trim() == "---") skipFrontMatter(it) else it }
        val blocks = mutableListOf<LegalBlock>()
        val paragraph = StringBuilder()
        fun flush() {
            if (paragraph.isNotBlank()) blocks += LegalBlock.Paragraph(clean(paragraph.toString()))
            paragraph.clear()
        }
        for (raw in lines) {
            val line = raw.trim()
            when {
                line.isEmpty() -> flush()

                line.startsWith("#") -> {
                    flush()
                    val level = line.takeWhile { it == '#' }.length
                    blocks += LegalBlock.Heading(level, clean(line.drop(level)))
                }

                line.startsWith("- ") || line.startsWith("* ") -> {
                    flush()
                    blocks += LegalBlock.Bullet(clean(line.drop(2)))
                }

                else -> paragraph.append(if (paragraph.isEmpty()) line else " $line")
            }
        }
        flush()
        return blocks
    }

    private fun skipFrontMatter(lines: List<String>): List<String> {
        val end = lines.drop(1).indexOfFirst { it.trim() == "---" }
        return if (end < 0) lines else lines.drop(end + 2)
    }

    private fun clean(text: String): String = text.replace("**", "").replace("`", "").trim()
}

@Composable
internal fun PrivacyScreen(blocks: List<LegalBlock>, onBack: () -> Unit) {
    val spacing = TbTheme.spacing
    Scaffold(
        topBar = {
            TbTopAppBar(
                title = stringResource(R.string.privacy_title),
                onBack = onBack,
                backContentDescription = stringResource(DsR.string.action_back),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier
                    .widthIn(max = spacing.maxContentWidth)
                    .navigationBarsPadding()
                    .padding(horizontal = spacing.screenEdge, vertical = spacing.space4),
                verticalArrangement = Arrangement.spacedBy(spacing.space3),
            ) {
                blocks.forEach { LegalBlockText(it) }
            }
        }
    }
}

@Composable
private fun LegalBlockText(block: LegalBlock) {
    val type = MaterialTheme.typography
    when (block) {
        is LegalBlock.Heading -> Text(
            block.text,
            style = if (block.level == 1) type.headlineSmall else type.titleMedium,
            modifier = Modifier
                .padding(top = TbTheme.spacing.space2)
                .semantics { heading() },
        )

        is LegalBlock.Paragraph -> Text(block.text, style = type.bodyLarge)

        is LegalBlock.Bullet -> Row(horizontalArrangement = Arrangement.spacedBy(TbTheme.spacing.space2)) {
            Text("•", style = type.bodyLarge)
            Text(block.text, style = type.bodyLarge)
        }
    }
}

/** AboutLibraries im App-Stil (Theme-Farben und -Schriften kommen aus MaterialTheme). */
@Composable
internal fun LicensesScreen(onBack: () -> Unit) {
    val libraries by produceLibraries()
    Scaffold(
        topBar = {
            TbTopAppBar(
                title = stringResource(R.string.licenses_title),
                onBack = onBack,
                backContentDescription = stringResource(DsR.string.action_back),
            )
        },
    ) { padding ->
        LibrariesContainer(libraries, Modifier.padding(padding).fillMaxSize())
    }
}
