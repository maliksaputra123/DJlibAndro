// Adapted from Sim-Radio-SwiftUI & AppleMusicStylePlayer (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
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
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.PlayerAnimMillis
import com.djlibandro.ui.theme.PlayerTranslucent
import com.djlibandro.ui.theme.MiniPlayerGap
import com.djlibandro.ui.theme.MiniPlayerHeight
import com.djlibandro.ui.theme.RadiusArtworkFull
import com.djlibandro.ui.theme.RadiusPill
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TabBarFadeHeight
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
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
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val progressAnim = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    var isOpen by remember { mutableStateOf(false) }

    val currentProgress: () -> Float = {
        if (isDragging) dragProgress else progressAnim.value
    }

    // Dominant colors extraction: retain previous colors across track changes to avoid pop (B6)
    var dominantColors by remember { mutableStateOf<List<Color>>(emptyList()) }
    LaunchedEffect(track.id, track.artworkUrl) {
        val extracted = DominantColors.extractDominantColors(
            context = context,
            imageUrl = track.artworkUrl?.toThumbnailUrl() ?: track.artworkUrl
        )
        if (extracted.isNotEmpty()) {
            dominantColors = extracted
        }
    }

    // Prefetch 500px large artwork for active track into Coil cache (B8)
    LaunchedEffect(track.id, track.artworkUrl) {
        val largeUrl = track.artworkUrl?.toLargeArtworkUrl()
        if (!largeUrl.isNullOrBlank()) {
            val request = coil.request.ImageRequest.Builder(context)
                .data(largeUrl)
                .build()
            coil.Coil.imageLoader(context).enqueue(request)
        }
    }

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
            try { context.registerReceiver(receiver, filter) } catch (_: Exception) {}
        }
        onDispose {
            try { context.unregisterReceiver(receiver) } catch (_: Exception) {}
        }
    }

    // Handle back button to collapse player when open (B1)
    BackHandler(enabled = isOpen) {
        coroutineScope.launch {
            progressAnim.animateTo(0f, tween(PlayerAnimMillis, easing = FastOutSlowInEasing))
            isOpen = false
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isOpen) {
                    Modifier.pointerInput(Unit) {
                        val velocityTracker = VelocityTracker()
                        var totalDragY = 0f
                        var startProgress = 1f
                        detectVerticalDragGestures(
                            onDragStart = {
                                val currentVal = currentProgress()
                                startProgress = currentVal
                                dragProgress = currentVal
                                isDragging = true
                                velocityTracker.resetTracking()
                                totalDragY = 0f
                                coroutineScope.launch {
                                    progressAnim.snapTo(currentVal)
                                }
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y
                                val heightPx = size.height.toFloat()
                                val shouldClose = shouldDismiss(totalDragY, velocityY, heightPx)
                                coroutineScope.launch {
                                    progressAnim.snapTo(dragProgress)
                                    isDragging = false
                                    if (shouldClose) {
                                        progressAnim.animateTo(
                                            0f,
                                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f),
                                            initialVelocity = -velocityY / heightPx
                                        )
                                        isOpen = false
                                    } else {
                                        progressAnim.animateTo(
                                            1f,
                                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f),
                                            initialVelocity = -velocityY / heightPx
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    progressAnim.snapTo(dragProgress)
                                    isDragging = false
                                    progressAnim.animateTo(
                                        1f,
                                        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f)
                                    )
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                totalDragY += dragAmount
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                dragProgress = dragToProgress(startProgress, totalDragY, size.height.toFloat())
                            }
                        )
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        val parentHeight = maxHeight
        val parentWidth = maxWidth

        // Card Box: sizes, positions, clips and colors during transition without recomposition (B3, B4, B5)
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val p = currentProgress()
                    val cardHeightDp = lerp(MiniPlayerHeight, parentHeight, p)
                    val cardWidthDp = lerp(parentWidth - 24.dp, parentWidth, p)

                    val cardHeightPx = cardHeightDp.roundToPx()
                    val cardWidthPx = cardWidthDp.roundToPx()

                    val placeable = measurable.measure(
                        Constraints(
                            minWidth = 0,
                            maxWidth = constraints.maxWidth,
                            minHeight = 0,
                            maxHeight = constraints.maxHeight
                        )
                    )

                    layout(cardWidthPx, cardHeightPx) {
                        placeable.place(0, 0)
                    }
                }
                .offset {
                    val p = currentProgress()
                    val bottomMarginPx = miniPlayerBottomMargin(bottomBarHeight, p).roundToPx()
                    IntOffset(0, -bottomMarginPx)
                }
                .graphicsLayer {
                    val p = currentProgress()
                    clip = true
                    shape = RoundedCornerShape(lerp(24.dp, 0.dp, p))
                }
                .drawBehind {
                    val p = currentProgress()
                    drawRect(colorLerp(SurfaceRaised, SurfaceDark, p))
                }
        ) {
            // Full screen content pre-composed early when track is present (FIX-5 P12)
            // When !isOpen: alpha = 0, no hit-test, GradientField idle, no marquee
            val isFullyExpanded by remember {
                derivedStateOf {
                    !isDragging && currentProgress() >= 0.999f && isOpen
                }
            }
            val frozenPlayerState = remember(track.id, isOpen) {
                if (!isOpen) playerState.copy(currentPositionMs = 0L) else null
            }
            val effectivePlayerState = if (isOpen) playerState else (frozenPlayerState ?: playerState)

            Box(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        // Tertutup: ikut disusun, tapi tidak menambah ukuran isi Card Box
                        if (isOpen) layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                        else layout(0, 0) { placeable.place(0, 0) }
                    }
                    .size(parentWidth, parentHeight)
                    .graphicsLayer {
                        alpha = if (isOpen) fullAlpha(currentProgress()) else 0f
                    }
            ) {
                // Background: GradientField (B6, B7)
                GradientField(
                    colors = dominantColors,
                    isPlaying = playerState.isPlaying,
                    isExpanded = isFullyExpanded,
                    modifier = Modifier.fillMaxSize()
                )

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
                    onVolumeChange = { vol ->
                        audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, vol.toInt(), 0)
                        currentVolume = vol
                    },
                    onCollapse = {
                        coroutineScope.launch {
                            progressAnim.animateTo(0f, tween(PlayerAnimMillis, easing = FastOutSlowInEasing))
                            isOpen = false
                        }
                    }
                )
            }

            // MiniPlayer content (visible when collapsed or in transition) (B2, B9)
            val showCapsule by remember {
                derivedStateOf { currentProgress() < 1f }
            }
            if (showCapsule) {
                Box(
                    modifier = Modifier
                        .width(parentWidth - 24.dp)
                        .height(MiniPlayerHeight)
                        .graphicsLayer {
                            alpha = miniAlpha(currentProgress())
                        }
                ) {
                    MiniPlayer(
                        playerState = playerState,
                        onTogglePlayPause = onTogglePlayPause,
                        onNextClick = onNextClick,
                        onExpandClick = {
                            coroutineScope.launch {
                                isOpen = true
                                withFrameNanos { }
                                progressAnim.animateTo(1f, tween(PlayerAnimMillis, easing = FastOutSlowInEasing))
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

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
    onVolumeChange: (Float) -> Unit,
    onCollapse: () -> Unit
) {
    val track = playerState.currentTrack ?: return
    val isPlaying = playerState.isPlaying
    val isSmallScreen = screenHeightDp < 700.dp

    val duration = (if (playerState.durationMs > 0) playerState.durationMs else track.durationMs).coerceAtLeast(0L)
    val position = playerState.currentPositionMs.coerceIn(0L, duration)

    // Paused artwork animation: inset 48dp on all sides, reduced shadow
    val artworkInset by animateDpAsState(
        targetValue = if (!isPlaying) 48.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "artworkInset"
    )
    val shadowElevation by animateDpAsState(
        targetValue = if (!isPlaying) 3.dp else 10.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "shadowElevation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Drag Grip (40x5 capsule, white 40%)
        Box(
            modifier = Modifier
                .padding(top = 10.dp, bottom = 6.dp)
                .size(width = 40.dp, height = 5.dp)
                .clip(RadiusPill)
                .background(Color.White.copy(alpha = 0.4f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isOpen,
                    onClick = onCollapse
                )
        )

        // Artwork Container
        val artworkPaddingVertical = if (isSmallScreen) 10.dp else 24.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = artworkPaddingVertical),
            contentAlignment = Alignment.Center
        ) {
            val baseArtworkWidth = screenWidthDp - 50.dp
            val effectiveSize = (baseArtworkWidth - artworkInset * 2).coerceAtLeast(120.dp)

            ArtworkView(
                artworkUrl = track.artworkUrl?.toLargeArtworkUrl(),
                placeholderMemoryCacheKey = track.artworkUrl?.toThumbnailUrl(),
                size = effectiveSize,
                cornerRadius = RadiusArtworkFull,
                contentDescription = track.title,
                modifier = Modifier
                    .shadow(
                        elevation = shadowElevation,
                        shape = RoundedCornerShape(RadiusArtworkFull),
                        ambientColor = Color.Black.copy(alpha = if (isPlaying) 0.33f else 0.13f),
                        spotColor = Color.Black.copy(alpha = if (isPlaying) 0.33f else 0.13f)
                    )
            )
        }

        // Upper block (track title, artist, duration slider)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            // Marquee Title with 32dp edge gradient fade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val fadePx = 32.dp.toPx()
                        if (size.width > fadePx * 2) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    (fadePx / size.width) to Color.Black,
                                    (1f - fadePx / size.width) to Color.Black,
                                    1f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            ) {
                Text(
                    text = track.title,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = if (isOpen) Modifier.basicMarquee() else Modifier
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Marquee Subtitle with 32dp edge gradient fade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val fadePx = 32.dp.toPx()
                        if (size.width > fadePx * 2) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    (fadePx / size.width) to Color.Black,
                                    (1f - fadePx / size.width) to Color.Black,
                                    1f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            ) {
                Text(
                    text = track.artist,
                    color = PlayerTranslucent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    modifier = if (isOpen) Modifier.basicMarquee() else Modifier
                )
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
                    text = playerState.snippetNotice ?: "30-sec preview from SoundCloud",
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

        Spacer(modifier = Modifier.weight(1f))

        // Center Buttons block (spacing: screenWidth * 0.14, icon 34dp)
        val buttonSpacing = screenWidthDp * 0.14f
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous
            PlayerIconButton(
                onClick = onPreviousClick,
                enabled = isOpen,
                size = 54.dp
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastRewind,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.width(buttonSpacing))

            // Play / Pause
            if (playerState.isBuffering) {
                Box(
                    modifier = Modifier.size(54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(30.dp),
                        color = Color.White,
                        strokeWidth = 3.dp
                    )
                }
            } else {
                PlayerIconButton(
                    onClick = onTogglePlayPause,
                    enabled = isOpen,
                    size = 54.dp
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(buttonSpacing))

            // Next
            PlayerIconButton(
                onClick = onNextClick,
                enabled = isOpen,
                size = 54.dp
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Lower block (Elastic Volume Slider)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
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


