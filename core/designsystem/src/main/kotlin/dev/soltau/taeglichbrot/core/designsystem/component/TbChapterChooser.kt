/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme

/** Ein Buch für die Kapitelwahl. [newTestament] steuert die Gruppen-Überschrift. */
public data class TbChooserBook(val id: Int, val name: String, val chapterCount: Int, val newTestament: Boolean)

private val ChapterCellSize = 48.dp

/**
 * Bottom-Sheet »Buch und Kapitel« (F05, F07 »Leseposition«): erst das Buch, dann das Kapitel als Raster.
 * Ein Tipp auf ein Kapitel ruft [onChoose] auf.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun TbChapterChooserSheet(
    books: List<TbChooserBook>,
    currentBookId: Int,
    currentChapter: Int,
    onChoose: (bookId: Int, chapter: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var openBookId by rememberSaveable { mutableStateOf<Int?>(currentBookId) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        val spacing = TbTheme.spacing
        Text(
            stringResource(R.string.reader_choose_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(horizontal = spacing.screenEdge)
                .semantics { heading() },
        )
        LazyColumn(Modifier.navigationBarsPadding()) {
            val (old, new) = books.partition { !it.newTestament }
            listOf(R.string.testament_ot to old, R.string.testament_nt to new).forEach { (header, group) ->
                item(key = "header-$header") { TbListHeader(stringResource(header)) }
                items(group, key = { it.id }) { book ->
                    val open = book.id == openBookId
                    TbListItem(
                        headline = book.name,
                        onClick = { openBookId = if (open) null else book.id },
                        below = if (open) {
                            {
                                ChapterGrid(book, currentBookId, currentChapter) { onChoose(book.id, it) }
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterGrid(book: TbChooserBook, currentBookId: Int, currentChapter: Int, onChapter: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TbTheme.spacing.space1),
        verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space1),
    ) {
        for (chapter in 1..book.chapterCount) {
            val selected = book.id == currentBookId && chapter == currentChapter
            Surface(
                onClick = { onChapter(chapter) },
                shape = CircleShape,
                color = if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
                contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
                modifier = Modifier
                    .size(ChapterCellSize)
                    .semantics {
                        this.selected = selected
                        role = Role.Button
                    },
            ) {
                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(chapter.toString(), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
