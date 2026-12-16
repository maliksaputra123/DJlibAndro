package com.djlibandro.ui.mytag

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.db.entity.TrackEntity
import com.djlibandro.mytag.EnergyOption
import com.djlibandro.mytag.GenreWizard
import com.djlibandro.mytag.MyTagDescriptions
import com.djlibandro.mytag.MyTagValues
import com.djlibandro.mytag.TrackTags
import com.djlibandro.mytag.VocalWizard
import com.djlibandro.mytag.rememberGenreWizard
import com.djlibandro.mytag.rememberVocalWizard
import com.djlibandro.ui.components.LocalReducedMotion
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.EnergyCardSelectedBg
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.OnAccent
import com.djlibandro.ui.theme.RadiusCard
import com.djlibandro.ui.theme.RadiusItem
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.RadiusSm
import com.djlibandro.ui.theme.StrokeGray
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

/**
 * Per-step tap debounce (Charter C16): first tap on any stepId is accepted immediately;
 * duplicate taps on the SAME stepId within [windowMs] are ignored, and rapid double-tap
 * bounces within [crossStepBounceMs] are ignored even if Compose recomposes to the next
 * stepId on the next 16ms frame.
 */
internal class StepTapDebouncer(
    private val windowMs: Long = 200L,
    private val crossStepBounceMs: Long = 140L,
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) {
    private var lastStepKey: Any? = null
    private var lastAcceptedAtMs: Long = 0L

    fun allow(stepKey: Any): Boolean {
        val now = nowMs()
        val elapsed = now - lastAcceptedAtMs
        if (lastStepKey == stepKey && elapsed < windowMs) {
            return false
        }
        if (lastStepKey != null && lastStepKey != stepKey && elapsed < crossStepBounceMs) {
            return false
        }
        lastStepKey = stepKey
        lastAcceptedAtMs = now
        return true
    }
}

enum class MyTagStep(@param:androidx.annotation.StringRes val titleRes: Int) {
    GENRE(R.string.mytag_step_genre),
    ENERGY(R.string.mytag_step_energy),
    VOCAL(R.string.mytag_step_vocal),
    STATUS(R.string.mytag_step_status),
    SUMMARY(R.string.mytag_step_summary)
}

internal fun myTagStepProgress(step: MyTagStep): Float =
    (step.ordinal + 1f) / MyTagStep.entries.size.toFloat()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTagSheet(
    track: TrackEntity,
    onDismiss: () -> Unit,
    onSave: (TrackTags) -> Unit,
    modifier: Modifier = Modifier
) {
    MyTagSheet(
        title = track.title,
        artist = track.artist,
        initialTags = TrackTags(
            genre = track.tagGenre,
            energy = track.tagEnergy,
            vocal = track.tagVocal,
            status = track.tagStatus
        ),
        onDismiss = onDismiss,
        onSave = onSave,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MyTagSheet(
    title: String,
    artist: String,
    initialTags: TrackTags,
    onDismiss: () -> Unit,
    onSave: (TrackTags) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isAlreadyTagged = remember(initialTags) {
        initialTags.genre != null ||
            initialTags.energy != null ||
            initialTags.vocal != null ||
            (initialTags.status.isNotBlank() && initialTags.status != "Untested")
    }

    var currentStep by rememberSaveable {
        mutableStateOf(if (isAlreadyTagged) MyTagStep.SUMMARY else MyTagStep.GENRE)
    }

    var returnToSummaryAfterEdit by rememberSaveable {
        mutableStateOf(isAlreadyTagged)
    }

    // Working tag values preserved across configuration changes / rotation
    var selectedGenre by rememberSaveable { mutableStateOf(initialTags.genre) }
    var selectedEnergy by rememberSaveable { mutableStateOf(initialTags.energy) }
    var selectedVocal by rememberSaveable { mutableStateOf(initialTags.vocal) }
    var selectedStatus by rememberSaveable { mutableStateOf(initialTags.status.ifBlank { "Untested" }) }

    // Per-step debounce guard (Charter C16)
    val debouncer = remember { StepTapDebouncer() }

    // Wizards backed by Compose Snapshot State
    val genreWizard = rememberGenreWizard()
    val vocalWizard = rememberVocalWizard()
    var genreOverrideMode by rememberSaveable { mutableStateOf(false) }
    var vocalDetermined by rememberSaveable { mutableStateOf(initialTags.vocal != null) }
    var vocalOverrideMode by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = StrokeGray) },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            val reducedMotion = LocalReducedMotion.current
            val targetProgress = myTagStepProgress(currentStep)
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = DjMotion.decelTween(DjMotion.WizardStepMs, reducedMotion),
                label = "mytag_progress"
            )
            // Thin 3dp wizard progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RadiusPill)
                    .background(SurfaceRaised)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(RadiusPill)
                        .background(MusicRed)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Track Info Header
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = artist,
                fontSize = 14.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Step Indicator Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(currentStep.titleRes),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MusicRed,
                    letterSpacing = 1.sp
                )
                if (currentStep != MyTagStep.SUMMARY && (isAlreadyTagged || returnToSummaryAfterEdit)) {
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RadiusPill)
                            .clickable(role = Role.Button) {
                                currentStep = MyTagStep.SUMMARY
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.wizard_summary_title),
                            fontSize = 13.sp,
                            color = MusicRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step Content with directional slide transition (180 ms)
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val enterOffset: (Int) -> Int = { if (forward) it / 4 else -it / 4 }
                        val exitOffset: (Int) -> Int = { if (forward) -it / 6 else it / 6 }
                        (slideInHorizontally(DjMotion.decelTween(DjMotion.WizardStepMs, false), enterOffset) +
                            fadeIn(DjMotion.quickTween(DjMotion.WizardStepMs, false))) togetherWith
                            (slideOutHorizontally(DjMotion.decelTween(DjMotion.WizardStepMs, false), exitOffset) +
                                fadeOut(DjMotion.quickTween(DjMotion.RowStateMs, false)))
                    }
                },
                label = "mytag_step_content"
            ) { step ->
            Column(modifier = Modifier.fillMaxWidth()) {
            when (step) {
                MyTagStep.GENRE -> {
                    val genreDone = selectedGenre != null || genreWizard.result != null
                    if (!genreDone && !genreOverrideMode) {
                        // Answering genre wizard questions
                        val currentQ = genreWizard.current
                        if (currentQ != null) {
                            val genreStepKey = Triple(MyTagStep.GENRE, currentQ.ruleName, currentQ.questionIndex)
                            Text(
                                text = MyTagValues.GENRE_NOTE,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Question Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RadiusCard)
                                    .background(SurfaceRaised)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${currentQ.ruleName} · ${currentQ.questionNumber}/${currentQ.totalQuestions}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MusicRed
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentQ.text,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Action buttons: Ya, Tidak, Kembali
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Tombol Tidak
                                SheetSecondaryButton(
                                    text = stringResource(R.string.wizard_action_no),
                                    onClick = {
                                        if (debouncer.allow(genreStepKey)) {
                                            genreWizard.answer(false)
                                            if (genreWizard.result != null) {
                                                selectedGenre = genreWizard.result
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                // Tombol Ya
                                SheetPrimaryButton(
                                    text = stringResource(R.string.wizard_action_yes),
                                    onClick = {
                                        if (debouncer.allow(genreStepKey)) {
                                            genreWizard.answer(true)
                                            if (genreWizard.result != null) {
                                                selectedGenre = genreWizard.result
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SheetTextButton(
                                    text = stringResource(R.string.action_back),
                                    onClick = {
                                        if (debouncer.allow(genreStepKey)) {
                                            genreWizard.back()
                                        }
                                    }
                                )

                                SheetTextButton(
                                    text = stringResource(R.string.wizard_action_select_manually),
                                    onClick = { genreOverrideMode = true }
                                )

                            }
                        }
                    } else {
                        // Genre determined or manual selection
                        val activeGenre = selectedGenre ?: genreWizard.result ?: MyTagValues.GENRE_FALLBACK
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RadiusCard)
                                .background(SurfaceRaised)
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = stringResource(R.string.mytag_step_genre),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = activeGenre,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }

                                    SheetSecondaryButton(
                                        text = if (genreOverrideMode) stringResource(R.string.action_done) else stringResource(R.string.wizard_action_change),
                                        onClick = { genreOverrideMode = !genreOverrideMode }
                                    )
                                }

                                if (genreOverrideMode) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = Hairline, thickness = HairlineThickness)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MyTagValues.GENRES.forEach { g ->
                                            TagFilterChip(
                                                label = g,
                                                isSelected = (selectedGenre ?: activeGenre) == g,
                                                onClick = {
                                                    selectedGenre = g
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (returnToSummaryAfterEdit) {
                                SheetPrimaryButton(
                                    text = stringResource(R.string.wizard_action_save_to_summary),
                                    onClick = {
                                        if (selectedGenre == null) selectedGenre = activeGenre
                                        currentStep = MyTagStep.SUMMARY
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                SheetPrimaryButton(
                                    text = stringResource(R.string.wizard_action_continue_energy),
                                    onClick = {
                                        if (selectedGenre == null) selectedGenre = activeGenre
                                        currentStep = MyTagStep.ENERGY
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                MyTagStep.ENERGY -> {
                    // 4 Energy Cards
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MyTagDescriptions.ENERGIES.forEach { option ->
                            EnergyCard(
                                option = option,
                                isSelected = selectedEnergy == option.level,
                                onClick = { selectedEnergy = option.level }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SheetSecondaryButton(
                            text = stringResource(R.string.action_back),
                            onClick = {
                                if (returnToSummaryAfterEdit) {
                                    currentStep = MyTagStep.SUMMARY
                                } else {
                                    currentStep = MyTagStep.GENRE
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )

                        SheetPrimaryButton(
                            text = if (returnToSummaryAfterEdit) stringResource(R.string.wizard_action_save_to_summary) else stringResource(R.string.wizard_action_continue_vocal),
                            onClick = {
                                if (returnToSummaryAfterEdit) {
                                    currentStep = MyTagStep.SUMMARY
                                } else {
                                    currentStep = MyTagStep.VOCAL
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )

                    }
                }

                MyTagStep.VOCAL -> {
                    val vocalDone = vocalDetermined || selectedVocal != null
                    if (!vocalDone && !vocalOverrideMode) {
                        val currentQ = vocalWizard.current
                        if (currentQ != null) {
                            val vocalStepKey = Pair(MyTagStep.VOCAL, currentQ.questionIndex)
                            // Vocal Question Card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RadiusCard)
                                    .background(SurfaceRaised)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${currentQ.ruleName} · ${currentQ.questionNumber}/${currentQ.totalQuestions}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MusicRed
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentQ.text,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SheetSecondaryButton(
                                    text = stringResource(R.string.wizard_action_no),
                                    onClick = {
                                        if (debouncer.allow(vocalStepKey)) {
                                            vocalWizard.answer(false)
                                            if (vocalWizard.current == null) {
                                                selectedVocal = vocalWizard.result
                                                vocalDetermined = true
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                SheetPrimaryButton(
                                    text = stringResource(R.string.wizard_action_yes),
                                    onClick = {
                                        if (debouncer.allow(vocalStepKey)) {
                                            vocalWizard.answer(true)
                                            selectedVocal = vocalWizard.result
                                            vocalDetermined = true
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SheetTextButton(
                                    text = stringResource(R.string.action_back),
                                    onClick = {
                                        if (debouncer.allow(vocalStepKey)) {
                                            if (currentQ.questionIndex == 0) {
                                                currentStep = MyTagStep.ENERGY
                                            } else {
                                                vocalWizard.back()
                                            }
                                        }
                                    }
                                )


                                SheetTextButton(
                                    text = stringResource(R.string.wizard_action_clear),
                                    onClick = {
                                        selectedVocal = null
                                        vocalDetermined = true
                                    }
                                )
                            }
                        }
                    } else {
                        // Vocal Determined or Chip Selection View
                        val displayVocal = selectedVocal ?: stringResource(R.string.wizard_vocal_none)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RadiusCard)
                                .background(SurfaceRaised)
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = stringResource(R.string.mytag_step_vocal),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = displayVocal,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }

                                    SheetSecondaryButton(
                                        text = if (vocalOverrideMode) stringResource(R.string.action_done) else stringResource(R.string.wizard_action_change),
                                        onClick = { vocalOverrideMode = !vocalOverrideMode }
                                    )
                                }

                                if (vocalOverrideMode) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = Hairline, thickness = HairlineThickness)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TagFilterChip(
                                            label = stringResource(R.string.wizard_vocal_none),
                                            isSelected = selectedVocal == null,
                                            onClick = { selectedVocal = null }
                                        )
                                        MyTagValues.VOCALS.forEach { v ->
                                            TagFilterChip(
                                                label = v,
                                                isSelected = selectedVocal == v,
                                                onClick = { selectedVocal = v }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SheetSecondaryButton(
                                text = stringResource(R.string.action_back),
                                onClick = {
                                    if (returnToSummaryAfterEdit) {
                                        currentStep = MyTagStep.SUMMARY
                                    } else {
                                        currentStep = MyTagStep.ENERGY
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            SheetPrimaryButton(
                                text = if (returnToSummaryAfterEdit) stringResource(R.string.wizard_action_save_to_summary) else stringResource(R.string.wizard_action_continue_status),
                                onClick = {
                                    if (returnToSummaryAfterEdit) {
                                        currentStep = MyTagStep.SUMMARY
                                    } else {
                                        currentStep = MyTagStep.STATUS
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                MyTagStep.STATUS -> {
                    // Status Chips
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RadiusCard)
                            .background(SurfaceRaised)
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.wizard_status_prompt),
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MyTagValues.STATUSES.forEach { s ->
                                    TagFilterChip(
                                        label = s,
                                        isSelected = selectedStatus == s,
                                        onClick = { selectedStatus = s }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SheetSecondaryButton(
                            text = stringResource(R.string.action_back),
                            onClick = {
                                if (returnToSummaryAfterEdit) {
                                    currentStep = MyTagStep.SUMMARY
                                } else {
                                    currentStep = MyTagStep.VOCAL
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )

                        SheetPrimaryButton(
                            text = if (returnToSummaryAfterEdit) stringResource(R.string.wizard_action_save_to_summary) else stringResource(R.string.wizard_action_continue_summary),
                            onClick = {
                                currentStep = MyTagStep.SUMMARY
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                }

                MyTagStep.SUMMARY -> {
                    // 4-line summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RadiusCard)
                            .background(SurfaceRaised)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column {
                            SummaryLineRow(
                                label = stringResource(R.string.mytag_step_genre),
                                value = selectedGenre ?: MyTagValues.GENRE_FALLBACK,
                                onUbahClick = {
                                    returnToSummaryAfterEdit = true
                                    genreOverrideMode = true
                                    currentStep = MyTagStep.GENRE
                                }
                            )
                            HorizontalDivider(color = Hairline, thickness = HairlineThickness)

                            SummaryLineRow(
                                label = stringResource(R.string.mytag_step_energy),
                                value = selectedEnergy ?: "-",
                                onUbahClick = {
                                    returnToSummaryAfterEdit = true
                                    currentStep = MyTagStep.ENERGY
                                }
                            )
                            HorizontalDivider(color = Hairline, thickness = HairlineThickness)

                            SummaryLineRow(
                                label = stringResource(R.string.mytag_step_vocal),
                                value = selectedVocal ?: stringResource(R.string.wizard_vocal_none),
                                onUbahClick = {
                                    returnToSummaryAfterEdit = true
                                    vocalOverrideMode = true
                                    currentStep = MyTagStep.VOCAL
                                }
                            )
                            HorizontalDivider(color = Hairline, thickness = HairlineThickness)

                            SummaryLineRow(
                                label = stringResource(R.string.mytag_step_status),
                                value = selectedStatus,
                                onUbahClick = {
                                    returnToSummaryAfterEdit = true
                                    currentStep = MyTagStep.STATUS
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Final Action Buttons: Simpan & Batal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SheetSecondaryButton(
                            text = stringResource(R.string.action_cancel),
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )

                        SheetPrimaryButton(
                            text = stringResource(R.string.action_save),
                            onClick = {
                                val finalTags = TrackTags(
                                    genre = selectedGenre ?: MyTagValues.GENRE_FALLBACK,
                                    energy = selectedEnergy,
                                    vocal = selectedVocal,
                                    status = selectedStatus.ifBlank { "Untested" }
                                )
                                onSave(finalTags)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SummaryLineRow(
    label: String,
    value: String,
    onUbahClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }

        Box(
            modifier = Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RadiusPill)
                .background(OnAccent.copy(alpha = 0.08f))
                .clickable(role = Role.Button, onClick = onUbahClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.wizard_action_change),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MusicRed
            )
        }
    }
}


@Composable
private fun EnergyCard(
    option: EnergyOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MusicRed else StrokeGray,
        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
        label = "energy_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) EnergyCardSelectedBg else SurfaceRaised,
        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
        label = "energy_bg"
    )
    val titleColor by animateColorAsState(
        targetValue = if (isSelected) MusicRed else TextPrimary,
        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
        label = "energy_title"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.98f else 1f,
        animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
        label = "energy_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RadiusSm)
            .background(bgColor)
            .border(
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                shape = RadiusSm
            )
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.level,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "\"${option.feel}\" · ${option.fit}",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = scaleIn(initialScale = 0.6f, animationSpec = DjMotion.bounceCheckSpring(reducedMotion)) +
                    fadeIn(animationSpec = DjMotion.quickTween(DjMotion.RowStateMs, reducedMotion)),
                exit = scaleOut(targetScale = 0.6f, animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion)) +
                    fadeOut(animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = stringResource(R.string.action_selected),
                    tint = MusicRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TagFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (isSelected) MusicRed else SurfaceRaised,
        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = if (isSelected) MusicRed else StrokeGray,
        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
        label = "chip_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) TextPrimary else TextSecondary,
        animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
        label = "chip_text"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.95f else 1f,
        animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion),
        label = "chip_scale"
    )

    Box(
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RadiusPill)
            .background(bg)
            .border(BorderStroke(1.dp, border), RadiusPill)
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}

@Composable
private fun SheetPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RadiusItem)
            .background(MusicRed)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = OnAccent
        )
    }
}

@Composable
private fun SheetSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RadiusItem)
            .background(SurfaceRaised)
            .border(BorderStroke(1.dp, StrokeGray), RadiusItem)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

@Composable
private fun SheetTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RadiusItem)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MusicRed
        )
    }
}
