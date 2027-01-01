/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbChapterChooserSheet
import dev.soltau.taeglichbrot.core.designsystem.component.TbChapterEnd
import dev.soltau.taeglichbrot.core.designsystem.component.TbChooserBook
import dev.soltau.taeglichbrot.core.designsystem.component.TbDoneBanner
import dev.soltau.taeglichbrot.core.designsystem.component.TbReadingTimer
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusAction
import dev.soltau.taeglichbrot.core.designsystem.component.TbTopAppBar
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme
import dev.soltau.taeglichbrot.core.model.Testament
import dev.soltau.taeglichbrot.core.model.Verse
import kotlinx.coroutines.flow.distinctUntilChanged

/** Textspalte im Querformat höchstens 560 dp (docs/04, Layout). */
private val MaxTextWidth = 560.dp
private const val SECONDS_PER_MINUTE = 60
private const val HEADER_ITEMS = 1
private val FullLineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** Lese-Ansicht (F05). Zustandslos; die Lebenszyklus-Anbindung macht [ReaderRoute]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderScreen(
    state: ReaderUiState,
    onBack: () -> Unit,
    onNextChapter: () -> Unit,
    onChooseChapter: (bookId: Int, chapter: Int) -> Unit,
    onVisibleVerse: (Int) -> Unit,
    onDismissBanner: () -> Unit,
    onBackToApp: (BackToApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = state.content
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var chooserOpen by rememberSaveable { mutableStateOf(false) }
    val chapterTitle = content?.let { stringResource(DsR.string.chapter_title, it.book.name, it.chapter) }.orEmpty()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TbTopAppBar(
                title = chapterTitle,
                onBack = onBack,
                backContentDescription = stringResource(DsR.string.action_back),
                scrollBehavior = scrollBehavior,
                onTitleClick = { chooserOpen = true },
                titleClickLabel = stringResource(R.string.cd_choose_chapter),
            ) { Timer(state) }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            AnimatedVisibility(
                visible = state.showBanner,
                enter = fadeIn(TbMotion.defaultEffects()),
                exit = fadeOut(TbMotion.defaultEffects()),
            ) { Banner(state, onDismissBanner, onBackToApp) }
            if (content != null) {
                ChapterText(content, onNextChapter, onVisibleVerse)
            }
        }
    }
    if (chooserOpen && content != null) {
        TbChapterChooserSheet(
            books = state.books.map { TbChooserBook(it.id, it.name, it.chapterCount, it.testament == Testament.New) },
            currentBookId = content.book.id,
            currentChapter = content.chapter,
            onChoose = { book, chapter ->
                chooserOpen = false
                onChooseChapter(book, chapter)
            },
            onDismiss = { chooserOpen = false },
        )
    }
}

@Composable
private fun Timer(state: ReaderUiState) {
    val remaining = state.remainingSeconds
    // TalkBack meldet nur volle Minuten (aufgerundet) und »Geschafft« (F05).
    val minutes = (remaining + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE
    TbReadingTimer(
        progress = state.progress,
        remainingText = "%d:%02d".format(remaining / SECONDS_PER_MINUTE, remaining % SECONDS_PER_MINUTE),
        done = state.done,
        doneText = stringResource(R.string.reader_timer_done),
        contentDescription = pluralStringResource(R.plurals.reader_timer_a11y, minutes, minutes),
    )
}

@Composable
private fun Banner(state: ReaderUiState, onDismiss: () -> Unit, onBackToApp: (BackToApp) -> Unit) {
    val spacing = TbTheme.spacing
    Box(Modifier.padding(horizontal = spacing.screenEdge, vertical = spacing.space2)) {
        TbDoneBanner(
            title = stringResource(R.string.reader_done_title),
            body = state.freeMinutes?.let { pluralStringResource(R.plurals.reader_done_limit, it, it) }
                ?: stringResource(R.string.reader_done_body),
            action = state.backToApp?.let { app ->
                TbStatusAction(stringResource(R.string.reader_back_to_app, app.label)) { onBackToApp(app) }
            },
        )
        IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
            Icon(
                painterResource(TbIcons.close),
                contentDescription = stringResource(DsR.string.cd_dismiss_banner),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun ChapterText(content: ChapterContent, onNextChapter: () -> Unit, onVisibleVerse: (Int) -> Unit) {
    val listState = rememberLazyListState()
    val spacing = TbTheme.spacing
    // R23: Beim Öffnen und nach einem Kapitelwechsel ohne Animation zum gespeicherten Vers.
    LaunchedEffect(content.book.id, content.chapter) {
        val index = content.verses.indexOfFirst { it.ref.verse == content.initialVerse }
        listState.scrollToItem(if (index > 0) index + HEADER_ITEMS else 0)
    }
    TrackVisibleVerse(listState, content, onVisibleVerse)
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = spacing.screenEdge, vertical = spacing.space6),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "header") { ChapterHeader(content) }
        items(content.verses, key = { it.ref.verse }) { verse -> VerseText(verse) }
        item(key = "end") {
            val (nextBook, nextChapter) = content.next
            val nextTitle = stringResource(DsR.string.chapter_title, nextBook.name, nextChapter)
            TbChapterEnd(
                nextText = stringResource(R.string.reader_next, nextTitle),
                onNext = onNextChapter,
                modifier = Modifier
                    .widthIn(max = MaxTextWidth)
                    .padding(bottom = spacing.space8),
            )
        }
    }
}

@Composable
private fun TrackVisibleVerse(listState: LazyListState, content: ChapterContent, onVisibleVerse: (Int) -> Unit) {
    LaunchedEffect(listState, content.book.id, content.chapter) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                val verse =
                    content.verses.getOrNull(index - HEADER_ITEMS)?.ref?.verse ?: content.verses.first().ref.verse
                onVisibleVerse(verse)
            }
    }
}

@Composable
private fun ChapterHeader(content: ChapterContent) {
    val spacing = TbTheme.spacing
    Column(
        Modifier
            .widthIn(max = MaxTextWidth)
            .fillMaxWidth()
            .padding(bottom = spacing.space6),
    ) {
        Text(
            stringResource(DsR.string.chapter_title, content.book.name, content.chapter),
            style = TbTheme.verse.title,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(DsR.string.translation_name),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VerseText(verse: Verse) {
    val numberStyle = MaterialTheme.typography.labelSmall
    val primary = MaterialTheme.colorScheme.primary
    val text: AnnotatedString = remember(verse, numberStyle, primary) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = primary,
                    fontSize = numberStyle.fontSize,
                    fontWeight = numberStyle.fontWeight,
                    baselineShift = BaselineShift.Superscript,
                ),
            ) { append(verse.ref.verse.toString()) }
            append(' ')
            append(verse.text)
        }
    }
    Text(
        text,
        // Fließender Absatz: volle Zeilenhöhe auch an Vers-Anfang und -Ende, sonst kleben die Verse aneinander.
        style = TbTheme.verse.verse.copy(lineHeightStyle = FullLineHeight),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .widthIn(max = MaxTextWidth)
            .fillMaxWidth(),
    )
}
