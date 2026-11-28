/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.soltau.taeglichbrot.core.designsystem.R as DsR
import dev.soltau.taeglichbrot.core.designsystem.component.TbButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbChapterChooserSheet
import dev.soltau.taeglichbrot.core.designsystem.component.TbChooserBook
import dev.soltau.taeglichbrot.core.designsystem.component.TbSegmentedButton
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatus
import dev.soltau.taeglichbrot.core.designsystem.component.TbStatusCard
import dev.soltau.taeglichbrot.core.designsystem.component.TbStepTopBar
import dev.soltau.taeglichbrot.core.designsystem.component.TbVerseCard
import dev.soltau.taeglichbrot.core.designsystem.component.TbVerseCardVariant
import dev.soltau.taeglichbrot.core.designsystem.icon.TbIcons
import dev.soltau.taeglichbrot.core.designsystem.theme.TbMotion
import dev.soltau.taeglichbrot.core.designsystem.theme.TbTheme
import dev.soltau.taeglichbrot.core.model.GoalMinutes
import dev.soltau.taeglichbrot.core.model.Testament

private val LogoMaxWidth = 280.dp
private val DoneIconSize = 48.dp
private val OptionMinHeight = 56.dp

/** Versatz für Shared Axis X (docs/04, Bewegung). */
private val AxisOffset = 30.dp

/** Was die Schritte nach außen auslösen. Systemeinstellungen öffnet die Route, nicht der Screen. */
internal class OnboardingActions(
    val onNext: () -> Unit,
    val onBack: () -> Unit,
    val onGoal: (Int) -> Unit,
    val onChooseStart: (StartPoint) -> Unit,
    val onFinish: () -> Unit,
    val setup: ServiceSetupActions,
)

@Composable
internal fun OnboardingScreen(
    state: OnboardingUiState,
    setup: ServiceSetupState,
    serviceEnabled: Boolean,
    actions: OnboardingActions,
    appsStep: @Composable (onBack: () -> Unit, onContinue: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!state.loaded) return
    BackHandler(enabled = state.step != OnboardingStep.Welcome) { actions.onBack() }
    val axisOffsetPx = with(LocalDensity.current) { AxisOffset.roundToPx() }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { sharedAxisX(state.forward, axisOffsetPx) },
            label = "onboarding",
        ) { step ->
            when (step) {
                OnboardingStep.Welcome -> WelcomeStep(state, actions.onNext)
                OnboardingStep.Apps -> appsStep(actions.onBack, actions.onNext)
                OnboardingStep.Goal -> GoalStep(state, actions)
                OnboardingStep.Start -> StartStep(state, actions)
                OnboardingStep.Lock -> LockStep(setup, actions)
                OnboardingStep.Done -> DoneStep(serviceEnabled, setup.advancedProtection, actions.onFinish)
            }
        }
    }
    if (state.step == OnboardingStep.Lock && setup.showHowto) HowtoSheet(setup, actions.setup)
}

private fun sharedAxisX(forward: Boolean, offset: Int): ContentTransform {
    val direction = if (forward) 1 else -1
    val spatial = TbMotion.defaultSpatial<IntOffset>()
    return (slideInHorizontally(spatial) { direction * offset } + fadeIn(TbMotion.defaultEffects()))
        .togetherWith(slideOutHorizontally(spatial) { -direction * offset } + fadeOut(TbMotion.fastEffects()))
}

/** Gerüst der Schritte: optional Zähler oben, scrollbarer Inhalt (auch im Querformat), Button unten. */
@Composable
private fun StepScaffold(
    step: OnboardingStep,
    onBack: () -> Unit,
    button: String,
    onButton: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = TbTheme.spacing
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        val counter = step.counter
        if (counter != null) {
            TbStepTopBar(step = counter, total = OnboardingStep.COUNTED_STEPS, onBack = onBack)
        } else {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        }
        Column(
            Modifier
                .weight(1f)
                .widthIn(max = spacing.maxContentWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenEdge, vertical = spacing.space6),
            verticalArrangement = Arrangement.spacedBy(spacing.space6),
            content = content,
        )
        TbButton(
            button,
            onButton,
            Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .widthIn(max = spacing.maxContentWidth)
                .fillMaxWidth()
                .padding(spacing.screenEdge),
        )
    }
}

@Composable
private fun Heading(text: String, style: TextStyle = MaterialTheme.typography.headlineMedium) {
    Text(text, style = style, modifier = Modifier.semantics { heading() })
}

@Composable
private fun WelcomeStep(state: OnboardingUiState, onNext: () -> Unit) {
    StepScaffold(OnboardingStep.Welcome, {}, stringResource(R.string.onb_welcome_cta), onNext) {
        Image(
            painterResource(R.drawable.onb_logo_plakette),
            contentDescription = stringResource(R.string.cd_logo),
            modifier = Modifier
                .widthIn(max = LogoMaxWidth)
                .fillMaxWidth(),
        )
        Heading(stringResource(R.string.slogan), MaterialTheme.typography.displaySmall)
        if (state.welcomeVerse.isNotEmpty()) {
            TbVerseCard(
                text = state.welcomeVerse,
                reference = stringResource(DsR.string.verse_reference, state.bookName(MATTHEW), 4, 4),
                variant = TbVerseCardVariant.Hero,
            )
        }
        Text(stringResource(R.string.onb_welcome_body), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun GoalStep(state: OnboardingUiState, actions: OnboardingActions) {
    StepScaffold(OnboardingStep.Goal, actions.onBack, stringResource(DsR.string.action_continue), actions.onNext) {
        Heading(stringResource(R.string.onb_goal_title))
        Column(verticalArrangement = Arrangement.spacedBy(TbTheme.spacing.space2)) {
            Text(
                stringResource(R.string.goal_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() },
            )
            TbSegmentedButton(
                labels = GoalMinutes.allowed.map(Int::toString),
                selectedIndex = GoalMinutes.allowed.indexOf(state.goalMinutes).coerceAtLeast(0),
                onSelect = { actions.onGoal(GoalMinutes.allowed[it]) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StartStep(state: OnboardingUiState, actions: OnboardingActions) {
    var choosing by remember { mutableStateOf(false) }
    StepScaffold(OnboardingStep.Start, actions.onBack, stringResource(DsR.string.action_continue), actions.onNext) {
        Heading(stringResource(R.string.onb_start_title))
        Column(Modifier.selectableGroup()) {
            StartOption(stringResource(R.string.onb_start_beginning), null, !state.start.custom) {
                actions.onChooseStart(StartPoint())
            }
            StartOption(
                stringResource(R.string.onb_start_choose),
                if (state.start.custom) {
                    stringResource(DsR.string.chapter_title, state.bookName(state.start.bookId), state.start.chapter)
                } else {
                    null
                },
                state.start.custom,
            ) { choosing = true }
        }
    }
    if (choosing) {
        TbChapterChooserSheet(
            books = state.books.map { TbChooserBook(it.id, it.name, it.chapterCount, it.testament == Testament.New) },
            currentBookId = state.start.bookId,
            currentChapter = state.start.chapter,
            onChoose = { book, chapter ->
                actions.onChooseStart(StartPoint(book, chapter, custom = true))
                choosing = false
            },
            onDismiss = { choosing = false },
        )
    }
}

@Composable
private fun StartOption(text: String, supporting: String?, selected: Boolean, onClick: () -> Unit) {
    val spacing = TbTheme.spacing
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = OptionMinHeight)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = spacing.space4)) {
            Text(text, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun LockStep(setup: ServiceSetupState, actions: OnboardingActions) {
    if (setup.advancedProtection) {
        StepScaffold(OnboardingStep.Lock, actions.onBack, stringResource(DsR.string.action_continue), actions.onNext) {
            TbStatusCard(status = TbStatus.Error, title = stringResource(R.string.advanced_protection))
        }
        return
    }
    Column(Modifier.fillMaxSize()) {
        TbStepTopBar(
            step = OnboardingStep.Lock.counter ?: 0,
            total = OnboardingStep.COUNTED_STEPS,
            onBack = actions.onBack,
        )
        ServiceDisclosure(
            onAccept = actions.setup.onAccept,
            onDecline = actions.onNext,
            modifier = Modifier
                .weight(1f)
                .consumeWindowInsets(WindowInsets.statusBars),
        )
    }
}

@Composable
private fun DoneStep(serviceEnabled: Boolean, advancedProtection: Boolean, onFinish: () -> Unit) {
    StepScaffold(OnboardingStep.Done, {}, stringResource(R.string.onb_done_cta), onFinish) {
        if (serviceEnabled) {
            Icon(
                painterResource(TbIcons.checkCircle),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(DoneIconSize),
            )
            Heading(stringResource(R.string.onb_done_title))
            Text(stringResource(R.string.onb_done_body), style = MaterialTheme.typography.bodyLarge)
        } else {
            Heading(stringResource(R.string.onb_done_title_off))
            TbStatusCard(
                status = TbStatus.Error,
                title = stringResource(
                    if (advancedProtection) R.string.advanced_protection else R.string.onb_done_later,
                ),
            )
        }
    }
}

private const val MATTHEW = 40
