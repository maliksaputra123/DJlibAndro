// Adapted from Sim-Radio-SwiftUI & AppleMusicStylePlayer (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.djlibandro.data.db.entity.LinkEntity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.djlibandro.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.djlibandro.data.soundcloud.toLargeArtworkUrl
import com.djlibandro.data.soundcloud.toThumbnailUrl
import com.djlibandro.player.PlayerState
import com.djlibandro.ui.theme.DjMotion
import com.djlibandro.ui.theme.LinkAlive
import com.djlibandro.ui.theme.LinkUnverified
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.PlayerAnimMillis
import com.djlibandro.ui.theme.PlayerDragCornerDp
import com.djlibandro.ui.theme.PlayerSpringDampingRatio
import com.djlibandro.ui.theme.PlayerSpringStiffness
import com.djlibandro.ui.theme.PlayerTranslucent
import com.djlibandro.ui.theme.PureBlack
import com.djlibandro.ui.theme.PureWhite
import com.djlibandro.ui.theme.MiniArtworkRadius
import com.djlibandro.ui.theme.MiniArtworkSize
import com.djlibandro.ui.theme.MiniPlayerGap
import com.djlibandro.ui.theme.MiniPlayerHeight
import com.djlibandro.ui.theme.RadiusArtworkFull
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TabBarFadeHeight
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Single ExpandablePlayer container combining capsule mini player and full-screen player:
 * - progress: Animatable 0..1 (0 = collapsed capsule, 1 = full screen)
 * - Capsule: height 48.dp, radius 24.dp, margin 12.dp, sits above tab bar
 * - Full-screen: 0.3s smooth spring/tween animation, drag down gesture to dismiss
 * - Dynamic multicolor gradient background from DominantColors
 * - Paused artwork shrinks by 48dp inset with shadow elevation adjustment
 * - Marquee title & artist with 32dp edge fade gradient
 * - Elastic playback and volume sliders
 */
@Composable
fun ExpandablePlayer(
    playerState: PlayerState,
    onTogglePlayPause: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    bottomBarHeight: Dp = 86.dp, // 56dp bottom bar + navigation bar padding
    downloadLinks: List<LinkEntity> = emptyList(),
    onDownloadLinkClick: (LinkEntity) -> Unit = {},
    isShuffleEnabled: Boolean = false,
    onToggleShuffle: () -> Unit = {},
    onExpandedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val progress = remember { Animatable(0f) }
    val dragY = remember { mutableFloatStateOf(0f) }
    var isOpen by remember { mutableStateOf(false) }
    var dragAnimJob by remember { mutableStateOf<Job?>(null) }

    val isExpandedForA11y by remember {
        derivedStateOf { isOpen || progress.value > 0.01f }
    }
    LaunchedEffect(isExpandedForA11y) {
        onExpandedChange?.invoke(isExpandedForA11y)
    }
    DisposableEffect(Unit) {
        onDispose { onExpandedChange?.invoke(false) }
    }

    // Dominant colors extraction: retain previous colors across track changes to avoid pop (B6)
    var dominantColors by remember { mutableStateOf<List<Color>>(emptyList()) }
    LaunchedEffect(track.id, track.artworkUrl) {
        val thumbUrl = track.artworkUrl?.toThumbnailUrl() ?: track.artworkUrl
        val extracted = DominantColors.extractDominantColors(
            context = context,
            imageUrl = thumbUrl
        )
        if (extracted.isNotEmpty()) {
            dominantColors = extracted.map(::playerBackgroundTone)
        }
    }

    // Prefetch 500px large artwork for active track into Coil cache (B8, F7-P3)
    LaunchedEffect(track.id, track.artworkUrl) {
        val largeUrl = track.artworkUrl?.toLargeArtworkUrl()
        if (!largeUrl.isNullOrBlank()) {
            val thumbKey = track.artworkUrl.toThumbnailUrl()
            val request = artworkLargeRequest(context, largeUrl, thumbKey)
            coil.Coil.imageLoader(context).enqueue(request)
        }
    }

    val reducedMotion = LocalReducedMotion.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val haptic = LocalHapticFeedback.current

    // Artwork inset & shadow elevation: depends only on isPlaying (without isOpen)
    val isPlaying = playerState.isPlaying
    val artworkInset by animateDpAsState(
        targetValue = if (!isPlaying) 48.dp else 0.dp,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessLow),
        label = "artworkInset"
    )
    val shadowElevation by animateDpAsState(
        targetValue = if (!isPlaying) 3.dp else 10.dp,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessLow),
        label = "shadowElevation"
    )

    // System volume synchronization
    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVolume = remember(audioManager) { (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }
    var currentVolume by remember {
        mutableFloatStateOf(audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC)?.toFloat() ?: 0f)
    }

    DisposableEffect(context, audioManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent?.action == "android.media.VOLUME_CHANGED_ACTION") {
                    val vol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: return
                    currentVolume = vol.toFloat()
                }
            }
        }
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        try {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (_: Exception) {
            try {
                context.registerReceiver(receiver, filter)
            } catch (e: Exception) {
                android.util.Log.w("ExpandablePlayer", "Volume receiver registration skipped: ${e.message}")
            }
        }
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {
                android.util.Log.w("ExpandablePlayer", "Volume receiver unregister skipped: ${e.message}")
            }
        }
    }

    // Handle back button to collapse player when open (B1)
    BackHandler(enabled = isOpen) {
        coroutineScope.launch {
            isOpen = false
            if (reducedMotion) {
                dragY.floatValue = 0f
                progress.snapTo(0f)
            } else {
                if (dragY.floatValue != 0f) {
                    launch {
                        animate(
                            initialValue = dragY.floatValue,
                            targetValue = 0f,
                            animationSpec = playerSpring()
                        ) { v, _ ->
                            dragY.floatValue = v
                        }
                    }
                }
                progress.animateTo(0f, playerSpring())
            }
        }
    }

    var isSettled by remember { mutableStateOf(false) }
    LaunchedEffect(track.id) {
        snapshotFlow { progress.value >= 0.999f && dragY.floatValue == 0f && isOpen }
            .collectLatest { settledTarget ->
                if (settledTarget) {
                    delay(150)
                    isSettled = true
                } else {
                    isSettled = false
                }
            }
    }
    val isGradientExpanded by remember {
        derivedStateOf { isSettled }
    }
    val isDragEnabled by remember {
        derivedStateOf { isOpen && progress.value >= 0.99f }
    }

    var fullReady by remember { mutableStateOf(false) }
    LaunchedEffect(track.id) {
        delay(600)
        withFrameNanos { }
        fullReady = true
    }

    val frozenPlayerState = remember(track.id, isOpen) {
        if (!isOpen) playerState.copy(currentPositionMs = 0L) else null
    }
    val effectivePlayerState = if (isOpen) playerState else (frozenPlayerState ?: playerState)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isDragEnabled) {
                    Modifier.pointerInput(hapticsEnabled) {
                        val velocityTracker = VelocityTracker()
                        val hPx = size.height.toFloat()
                        var crossedDismissThreshold = false
                        detectVerticalDragGestures(
                            onDragStart = {
                                crossedDismissThreshold = false
                                dragAnimJob?.cancel()
                                coroutineScope.launch {
                                    progress.stop()
                                }
                                velocityTracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                dragY.floatValue = (dragY.floatValue + dragAmount).coerceAtLeast(0f)
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val pastThreshold = shouldDismissPlayer(dragY.floatValue, 0f, hPx)
                                if (pastThreshold && !crossedDismissThreshold) {
                                    crossedDismissThreshold = true
                                    if (hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                } else if (!pastThreshold && crossedDismissThreshold) {
                                    crossedDismissThreshold = false
                                }
                            },
                            onDragEnd = {
                                val vY = velocityTracker.calculateVelocity().y
                                val dismiss = shouldDismissPlayer(dragY.floatValue, vY, hPx)
                                dragAnimJob = coroutineScope.launch {
                                    if (dismiss) {
                                        isOpen = false
                                        launch {
                                            animate(
                                                initialValue = dragY.floatValue,
                                                targetValue = 0f,
                                                initialVelocity = vY,
                                                animationSpec = playerSpring()
                                            ) { v, _ ->
                                                dragY.floatValue = v
                                            }
                                        }
                                        launch {
                                            progress.animateTo(
                                                targetValue = 0f,
                                                animationSpec = playerSpring(),
                                                initialVelocity = -vY / hPx
                                            )
                                        }
                                    } else {
                                        animate(
                                            initialValue = dragY.floatValue,
                                            targetValue = 0f,
                                            initialVelocity = vY,
                                            animationSpec = playerSpring()
                                        ) { v, _ ->
                                            dragY.floatValue = v
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                dragAnimJob = coroutineScope.launch {
                                    animate(
                                        initialValue = dragY.floatValue,
                                        targetValue = 0f,
                                        animationSpec = playerSpring()
                                    ) { v, _ ->
                                        dragY.floatValue = v
                                    }
                                }
                            }
                        )
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.TopStart
    ) {
        val parentHeight = maxHeight
        val parentWidth = maxWidth
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        val adaptiveMiniHeightDp = adaptiveMiniPlayerHeightDp(density.fontScale, MiniPlayerHeight.value).dp
        val miniHeightPx = with(density) { adaptiveMiniHeightDp.toPx() }
        val miniSideMarginPx = with(density) { 12.dp.toPx() }
        val miniCornerPx = miniHeightPx / 2f
        val dragCornerPx = with(density) { PlayerDragCornerDp.toPx() }
        val rampPx = with(density) { 48.dp.toPx() }

        val isSmallScreen = parentHeight < 700.dp
        val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()

        val miniArtX = with(density) { (12.dp + 16.dp).toPx() }
        val miniArtSize = with(density) { MiniArtworkSize.toPx() }
        val miniBottomMarginPx0 = with(density) { miniPlayerBottomMargin(bottomBarHeight, 0f).toPx() }
        val topKapsulPx = hPx - miniBottomMarginPx0 - miniHeightPx
        val miniArtY = topKapsulPx + (miniHeightPx - miniArtSize) / 2f
        val miniRect = PlayerArtworkRect(miniArtX, miniArtY, miniArtSize, miniArtSize)

        val miniRadiusPx = with(density) { MiniArtworkRadius.toPx() }
        val fullRadiusPx = with(density) { RadiusArtworkFull.toPx() }

        val baseFullRaw = fullArtworkRect(
            screenW = wPx,
            statusTopPx = statusTopPx,
            density = density.density,
            isSmallScreen = isSmallScreen
        )
        val adaptiveArtSizePx = with(density) {
            adaptiveFullArtworkSizeDp(parentWidth.value, parentHeight.value, density.fontScale).dp.toPx()
        }
        val baseFull = if (adaptiveArtSizePx < baseFullRaw.width) {
            PlayerArtworkRect(
                x = (wPx - adaptiveArtSizePx) / 2f,
                y = baseFullRaw.y,
                width = adaptiveArtSizePx,
                height = adaptiveArtSizePx
            )
        } else {
            baseFullRaw
        }

        fun frame(): PlayerFrame {
            val p = progress.value
            val bottomMarginPx = with(density) { miniPlayerBottomMargin(bottomBarHeight, p).toPx() }
            return playerFrame(
                progress = p,
                parentW = wPx,
                parentH = hPx,
                miniHeight = miniHeightPx,
                miniSideMargin = miniSideMarginPx,
                miniCorner = miniCornerPx,
                bottomMargin = bottomMarginPx
            )
        }

        Box(
            modifier = Modifier
                .offset { frame().let { IntOffset(it.left.roundToInt(), it.top.roundToInt()) } }
                .graphicsLayer {
                    translationY = dragY.floatValue
                    val f = frame()
                    val r = cardClipCorner(playerCardCorner(f.cornerRadius, dragY.floatValue, dragCornerPx, rampPx))
                    shape = if (r == 0f) RectangleShape else RoundedCornerShape(r)
                    clip = true
                }
                .drawBehind {
                    drawRect(colorLerp(SurfaceRaised, SurfaceDark, progress.value))
                }
                .layout { m, _ ->
                    val f = frame()
                    val w = f.width.roundToInt()
                    val h = f.height.roundToInt()
                    val pl = m.measure(Constraints.fixed(w, h))
                    layout(w, h) { pl.place(0, 0) }
                }
        ) {
            // (0) Alas opak kartu pemutar (F7-P1a): menjamin tidak pernah tembus ke daftar di belakang kartu
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceDark)
            )

            // (1) GradientField: composed only when player sheet is open/expanding (zero collapsed mini-player overdraw)
            if (fullReady || isOpen) {
                GradientField(
                    colors = dominantColors,
                    isPlaying = playerState.isPlaying,
                    isExpanded = isGradientExpanded && !reducedMotion,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = playerFullContentAlpha(progress.value)
                            compositingStrategy = CompositingStrategy.Auto
                        }
                )
            }

            // (2) Lapisan layar penuh: tetap di KOORDINAT LAYAR
            if (fullReady || isOpen) {
                Box(
                    modifier = Modifier
                        .layout { m, c ->
                            val f = frame()
                            val pl = m.measure(Constraints.fixed(wPx.roundToInt(), hPx.roundToInt()))
                            layout(c.maxWidth, c.maxHeight) {
                                pl.place(-f.left.roundToInt(), -f.top.roundToInt())
                            }
                        }
                        .graphicsLayer {
                            alpha = playerFullContentAlpha(progress.value)
                            compositingStrategy = CompositingStrategy.Auto
                        }
                ) {
                    RegularNowPlayingContent(
                        playerState = effectivePlayerState,
                        currentVolume = currentVolume,
                        maxVolume = maxVolume,
                        screenHeightDp = parentHeight,
                        screenWidthDp = parentWidth,
                        isOpen = isOpen,
                        onTogglePlayPause = onTogglePlayPause,
                        onNextClick = onNextClick,
                        onPreviousClick = onPreviousClick,
                        onSeekTo = onSeekTo,
                        downloadLinks = downloadLinks,
                        onDownloadLinkClick = onDownloadLinkClick,
                        isShuffleEnabled = isShuffleEnabled,
                        onToggleShuffle = onToggleShuffle,
                        onVolumeChange = { vol ->
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, vol.toInt(), 0)
                            currentVolume = vol
                        },
                        onCollapse = {
                            coroutineScope.launch {
                                isOpen = false
                                if (reducedMotion) {
                                    dragY.floatValue = 0f
                                    progress.snapTo(0f)
                                } else {
                                    if (dragY.floatValue != 0f) {
                                        launch {
                                            animate(
                                                initialValue = dragY.floatValue,
                                                targetValue = 0f,
                                                animationSpec = playerSpring()
                                            ) { v, _ ->
                                                dragY.floatValue = v
                                            }
                                        }
                                    }
                                    progress.animateTo(0f, playerSpring())
                                }
                            }
                        }
                    )
                }
            }

            // Lapisan Artwork Terbang (antara lapisan 2 dan 3, koordinat layar)
            Box(
                modifier = Modifier
                    .layout { m, c ->
                        val f = frame()
                        val pl = m.measure(Constraints.fixed(wPx.roundToInt(), hPx.roundToInt()))
                        layout(c.maxWidth, c.maxHeight) {
                            pl.place(-f.left.roundToInt(), -f.top.roundToInt())
                        }
                    }
            ) {
                MorphingArtwork(
                    url = track.artworkUrl?.toLargeArtworkUrl() ?: track.artworkUrl,
                    placeholderKey = track.artworkUrl?.toThumbnailUrl(),
                    rect = {
                        val p = progress.value
                        val insetPx = with(density) { artworkInset.toPx() }
                        val full = PlayerArtworkRect(
                            x = baseFull.x + insetPx,
                            y = baseFull.y + insetPx,
                            width = baseFull.width - insetPx * 2f,
                            height = baseFull.height - insetPx * 2f
                        )
                        playerArtworkRect(p, miniRect, full)
                    },
                    radius = {
                        lerpF(miniRadiusPx, fullRadiusPx, progress.value)
                    },
                    shadowElevation = {
                        lerpF(0f, with(density) { shadowElevation.toPx() }, progress.value)
                    }
                )
            }

            // (3) Lapisan kapsul: lebar (parentWidth − 24.dp) × 48dp, di (0,0) kartu
            Box(
                modifier = Modifier
                    .width(parentWidth - 24.dp)
                    .height(adaptiveMiniHeightDp)
                    .graphicsLayer {
                        alpha = playerMiniContentAlpha(progress.value)
                        compositingStrategy = CompositingStrategy.Auto
                    }
            ) {
                MiniPlayer(
                    playerState = playerState,
                    onTogglePlayPause = onTogglePlayPause,
                    onNextClick = onNextClick,
                    onPreviousClick = onPreviousClick,
                    isSwipeEnabled = !isOpen && progress.value <= 0.01f,
                    onExpandClick = if (!isOpen) {
                        {
                            isOpen = true
                            coroutineScope.launch {
                                if (!fullReady) {
                                    fullReady = true
                                    withFrameNanos { }
                                }
                                if (reducedMotion) {
                                    progress.snapTo(1f)
                                } else {
                                    progress.animateTo(1f, playerSpring())
                                }
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private fun playerSpring() = spring<Float>(
    dampingRatio = PlayerSpringDampingRatio,
    stiffness = PlayerSpringStiffness
)

/**
 * Full-screen player content following Sim-Radio RegularNowPlaying.swift & PlayerControls.swift:
 * - Inset status bar & navigation bar
 * - 40x5 capsule grip at top
 * - Artwork: width = screenWidth - 50.dp, vertical padding 30.dp (10.dp if height < 700.dp)
 * - Paused: shrinks by 48dp inset, shadow alpha 0.13, radius 3, y 3
 * - Playing: inset 0, shadow alpha 0.33, radius 8, y 10
 * - Title & artist with basicMarquee and 32dp edge gradient fade
 * - Elastic playback slider (7dp -> 17dp)
 * - Buttons with spacing width * 0.14, 34dp icons
 * - Elastic volume slider
 */
@Composable
private fun RegularNowPlayingContent(
    playerState: PlayerState,
    currentVolume: Float,
    maxVolume: Int,
    screenHeightDp: Dp,
    screenWidthDp: Dp,
    isOpen: Boolean,
    onTogglePlayPause: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    downloadLinks: List<LinkEntity> = emptyList(),
    onDownloadLinkClick: (LinkEntity) -> Unit = {},
    isShuffleEnabled: Boolean = false,
    onToggleShuffle: () -> Unit = {},
    onVolumeChange: (Float) -> Unit,
    onCollapse: () -> Unit
) {
    val track = playerState.currentTrack ?: return
    val isPlaying = playerState.isPlaying
    val isSmallScreen = screenHeightDp < 700.dp
    val reducedMotion = LocalReducedMotion.current

    val duration = (if (playerState.durationMs > 0) playerState.durationMs else track.durationMs).coerceAtLeast(0L)
    val position = playerState.currentPositionMs.coerceIn(0L, duration)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = PlayerContentHorizontalPaddingDp.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Drag Grip (40x5 capsule, white 40%)
        Box(
            modifier = Modifier
                .padding(top = DragGripPaddingTopDp.dp, bottom = DragGripPaddingBottomDp.dp)
                .size(width = 40.dp, height = DragGripHeightDp.dp)
                .clip(RadiusPill)
                .background(PureWhite.copy(alpha = 0.4f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isOpen,
                    onClick = onCollapse
                )
        )

        // Fixed slot for morphing artwork (capped adaptively for 360x640dp & font scale up to 2.0x)
        val density = LocalDensity.current
        val artworkPaddingVertical = if (isSmallScreen || density.fontScale >= 1.5f) ArtworkPaddingVerticalSmallDp.dp else ArtworkPaddingVerticalNormalDp.dp
        val adaptiveArtworkSize = adaptiveFullArtworkSizeDp(screenWidthDp.value, screenHeightDp.value, density.fontScale).dp
        Spacer(
            modifier = Modifier.size(
                width = adaptiveArtworkSize,
                height = adaptiveArtworkSize + artworkPaddingVertical * 2
            )
        )

        // Upper block (track title, artist, duration slider)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            val filteredLinks = remember(downloadLinks) { playerDownloadLinks(downloadLinks) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Crossfade(
                    targetState = Triple(track.id, track.title, track.artist),
                    animationSpec = DjMotion.quickTween(DjMotion.TabSwitchMs, reducedMotion),
                    label = "player_metadata_crossfade",
                    modifier = Modifier.weight(1f)
                ) { (trackId, titleText, artistText) ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val supportsOffscreenBlend = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q
                        var titleOverflows by remember(trackId) { mutableStateOf(false) }
                        var artistOverflows by remember(trackId) { mutableStateOf(false) }

                        val titleModifier = if (supportsOffscreenBlend && titleOverflows) {
                            Modifier
                                .fillMaxWidth()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    val fadePx = 28.dp.toPx()
                                    if (size.width > fadePx * 2) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                0f to Color.Transparent,
                                                (fadePx / size.width) to PureBlack,
                                                (1f - fadePx / size.width) to PureBlack,
                                                1f to Color.Transparent
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                }
                        } else {
                            Modifier.fillMaxWidth()
                        }

                        // Marquee Title: fade edge ONLY when text actually overflows
                        Box(modifier = titleModifier) {
                            Text(
                                text = titleText,
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                onTextLayout = { titleOverflows = it.hasVisualOverflow || it.didOverflowWidth },
                                modifier = if (isOpen && titleOverflows) Modifier.basicMarquee() else Modifier
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        val subtitleModifier = if (supportsOffscreenBlend && artistOverflows) {
                            Modifier
                                .fillMaxWidth()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    val fadePx = 28.dp.toPx()
                                    if (size.width > fadePx * 2) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                0f to Color.Transparent,
                                                (fadePx / size.width) to PureBlack,
                                                (1f - fadePx / size.width) to PureBlack,
                                                1f to Color.Transparent
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                }
                        } else {
                            Modifier.fillMaxWidth()
                        }

                        // Marquee Subtitle: fade edge ONLY when artist actually overflows
                        Box(modifier = subtitleModifier) {
                            Text(
                                text = artistText,
                                color = PureWhite.copy(alpha = 0.78f),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                onTextLayout = { artistOverflows = it.hasVisualOverflow || it.didOverflowWidth },
                                modifier = if (isOpen && artistOverflows) Modifier.basicMarquee() else Modifier
                            )
                        }
                    }
                }

                if (filteredLinks.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    var menuExpanded by remember(track.id) { mutableStateOf(false) }

                    Box(contentAlignment = Alignment.Center) {
                        PlayerIconButton(
                            onClick = {
                                if (filteredLinks.size == 1) {
                                    onDownloadLinkClick(filteredLinks.first())
                                } else {
                                    menuExpanded = true
                                }
                            },
                            enabled = isOpen,
                            size = 48.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = stringResource(R.string.player_download),
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        if (filteredLinks.size >= 2) {
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = SurfaceRaised
                            ) {
                                filteredLinks.forEach { link ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (link.status == "alive") LinkAlive else LinkUnverified
                                                        )
                                                )
                                                Text(
                                                    text = link.host,
                                                    fontSize = 15.sp,
                                                    color = PureWhite
                                                )
                                            }
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onDownloadLinkClick(link)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error or 30-sec snippet disclaimer
            if (playerState.errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = playerState.errorMessage,
                    color = MusicRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            } else if (playerState.isSnippet || playerState.snippetNotice != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = playerState.snippetNotice ?: stringResource(R.string.player_snippet_notice),
                    color = PlayerTranslucent.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Elastic Duration Scrubber
            ElasticPlaybackSlider(
                positionMs = position,
                durationMs = duration,
                onSeekTo = onSeekTo,
                enabled = isOpen
            )
        }

        Spacer(modifier = Modifier.weight(0.55f))

        // Center Buttons block (Shuffle, Previous, Play/Pause, Next, and visual balance spacer)
        val buttonSpacing = playerControlButtonSpacingDp(screenWidthDp.value).dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (isSmallScreen) 4.dp else 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Toggle (S1: >= 48dp, token accent MusicRed when ON + dot indicator, Role.Switch semantics)
            val shuffleTint by animateColorAsState(
                targetValue = if (isShuffleEnabled) MusicRed else PureWhite.copy(alpha = 0.65f),
                animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion),
                label = "shuffle_tint"
            )
            PlayerIconButton(
                onClick = onToggleShuffle,
                enabled = isOpen,
                size = 48.dp,
                role = Role.Switch
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = if (isShuffleEnabled) stringResource(R.string.player_shuffle_on) else stringResource(R.string.player_shuffle_off),
                        tint = shuffleTint,
                        modifier = Modifier.size(26.dp)
                    )
                    AnimatedVisibility(
                        visible = isShuffleEnabled,
                        enter = scaleIn(animationSpec = DjMotion.bounceCheckSpring(reducedMotion)) +
                            fadeIn(animationSpec = DjMotion.quickTween(DjMotion.ControlColorMs, reducedMotion)),
                        exit = scaleOut(animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion)) +
                            fadeOut(animationSpec = DjMotion.quickTween(DjMotion.InstantPressMs, reducedMotion))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(MusicRed)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(buttonSpacing))

            // Previous
            PlayerIconButton(
                onClick = onPreviousClick,
                enabled = isOpen,
                size = 56.dp
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastRewind,
                    contentDescription = stringResource(R.string.player_previous),
                    tint = PureWhite,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.width(buttonSpacing))

            // Play / Pause
            if (playerState.isBuffering) {
                Box(
                    modifier = Modifier.size(68.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(38.dp),
                        color = PureWhite,
                        strokeWidth = 3.dp
                    )
                }
            } else {
                PlayerIconButton(
                    onClick = onTogglePlayPause,
                    enabled = isOpen,
                    size = 68.dp
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) stringResource(R.string.player_pause) else stringResource(R.string.player_play),
                        tint = PureWhite,
                        modifier = Modifier.size(58.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(buttonSpacing))

            // Next
            PlayerIconButton(
                onClick = onNextClick,
                enabled = isOpen,
                size = 56.dp
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = stringResource(R.string.player_next),
                    tint = PureWhite,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(buttonSpacing))

            // Visual balance spacer (48dp)
            Box(
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Lower block (Elastic Volume Slider)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (isSmallScreen) 8.dp else 16.dp)
        ) {
            ElasticVolumeSlider(
                currentVolume = currentVolume,
                maxVolume = maxVolume,
                onVolumeChange = onVolumeChange,
                enabled = isOpen
            )
        }
    }
}

/**
 * Calculates bottom margin for mini player capsule (FIX-5 P3).
 * lerp(bottomBarHeight - TabBarFadeHeight + MiniPlayerGap, 0.dp, progress)
 */
fun miniPlayerBottomMargin(bottomBarHeight: Dp, progress: Float): Dp {
    return lerp(bottomBarHeight - TabBarFadeHeight + MiniPlayerGap, 0.dp, progress)
}

/**
 * Maps drag distance in pixels to progress (0f..1f) starting from startProgress (FIX-5 P9c).
 * (startProgress - totalDragPx / screenHeightPx).coerceIn(0f, 1f)
 */
fun dragToProgress(startProgress: Float, totalDragPx: Float, screenHeightPx: Float): Float {
    if (screenHeightPx <= 0f) return startProgress.coerceIn(0f, 1f)
    return (startProgress - totalDragPx / screenHeightPx).coerceIn(0f, 1f)
}

fun dragToProgress(totalDragPx: Float, screenHeightPx: Float): Float =
    dragToProgress(1f, totalDragPx, screenHeightPx)

/**
 * Determines whether the player should dismiss upon release.
 * (totalDragPx + velocityPxPerSec / 5f) > (screenHeightPx * 0.3f)
 */
fun shouldDismiss(totalDragPx: Float, velocityPxPerSec: Float, screenHeightPx: Float): Boolean {
    val velocityMetric = velocityPxPerSec / 5f
    return (totalDragPx + velocityMetric) > (screenHeightPx * 0.3f)
}

/**
 * Capsule alpha curve: 1 -> 0 completed at p = 0.35 (B9).
 */
fun miniAlpha(progress: Float): Float {
    return ((0.35f - progress) / 0.35f).coerceIn(0f, 1f)
}

/**
 * Full screen alpha curve: 0 -> 1 begins at p = 0.15 (B9).
 */
fun fullAlpha(progress: Float): Float {
    return ((progress - 0.15f) / 0.85f).coerceIn(0f, 1f)
}


