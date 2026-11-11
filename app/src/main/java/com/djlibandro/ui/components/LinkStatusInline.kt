package com.djlibandro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import android.content.res.Resources
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.db.entity.LinkEntity
import com.djlibandro.ui.theme.LinkAlive
import com.djlibandro.ui.theme.LinkChecking
import com.djlibandro.ui.theme.LinkDead
import com.djlibandro.ui.theme.LinkUnverified

enum class LinkDisplayState { ALIVE, DEAD, CHECKING, UNVERIFIED }
const val LinkInFlightWindowMs = 30_000L

fun linkDisplayState(status: String, checkedAt: Long?, nowMs: Long): LinkDisplayState = when (status) {
    "alive" -> LinkDisplayState.ALIVE
    "dead" -> LinkDisplayState.DEAD
    "unchecked" -> if (checkedAt != null && nowMs - checkedAt in 0..LinkInFlightWindowMs) LinkDisplayState.CHECKING else LinkDisplayState.UNVERIFIED
    else -> LinkDisplayState.UNVERIFIED     // blocked/error: pertahankan teks/warna yang ada sekarang untuk dua status ini
}

// Status colors backed by centralized Color.kt tokens
val LinkStatusAliveColor = LinkAlive
val LinkStatusDeadColor = LinkDead
val LinkStatusUnverifiedColor = LinkUnverified
val LinkStatusCheckingColor = LinkChecking
val LinkStatusNoneColor = LinkDead

fun resolveLinkStatusColor(state: String): Color {
    return when (state.lowercase()) {
        "alive" -> LinkStatusAliveColor
        "dead" -> LinkStatusDeadColor
        "unverified", "blocked", "error" -> LinkStatusUnverifiedColor
        "checking", "unchecked" -> LinkStatusCheckingColor
        else -> LinkStatusNoneColor
    }
}

fun resolveLinkStatusText(resources: Resources, state: String, count: Int): String {
    return when (state.lowercase()) {
        "checking", "unchecked" -> resources.getString(R.string.links_checking)
        "unverified", "blocked", "error" -> resources.getString(R.string.links_cant_verify)
        "dead", "alive" -> resources.getQuantityString(R.plurals.link_count, count, count)
        else -> if (count == 0) {
            resources.getString(R.string.links_no_link)
        } else {
            resources.getQuantityString(R.plurals.link_count, count, count)
        }
    }
}

/**
 * Compact inline link status indicator (FIX-6 B1, B2).
 * Dot 6dp + 12sp status-colored text + 12dp chevron if expandable.
 * Minimum touch target: 32dp width, without increasing the track row height.
 */
@Composable
fun LinkStatusInline(
    state: String,
    count: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    text: String? = null
) {
    val resources = LocalResources.current
    val statusColor = resolveLinkStatusColor(state)
    val label = text ?: resolveLinkStatusText(resources, state, count)
    val canOpen = count > 0 && onClick != null

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 32.dp)
            .clickable(
                role = Role.Button,
                enabled = canOpen,
                onClick = { onClick?.invoke() },
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 6dp status dot
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )

            Spacer(Modifier.width(4.dp))

            // 12sp status text
            Text(
                text = label,
                color = statusColor,
                fontSize = 12.sp,
                maxLines = 1
            )

            // 12dp chevron if can be opened
            if (count > 0) {
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(
                        if (isExpanded) R.string.links_collapse else R.string.links_expand
                    ),
                    tint = statusColor,
                    modifier = Modifier
                        .size(12.dp)
                        .graphicsLayer {
                            rotationZ = if (isExpanded) 180f else 0f
                        }
                )
            }
        }
    }
}

/**
 * Convenience helper to compute state and count from a list of LinkEntity.
 */
fun resolveLinkStateAndCount(links: List<LinkEntity>): Pair<String, Int> {
    if (links.isEmpty()) return Pair("none", 0)
    val hasChecking = links.any { it.status == "unchecked" }
    val aliveCount = links.count { it.status == "alive" }
    val allCantVerify = links.all { it.status == "blocked" || it.status == "error" }
    val allDead = links.all { it.status == "dead" }
    return when {
        hasChecking -> Pair("checking", links.size)
        aliveCount > 0 -> Pair("alive", links.size)
        allCantVerify -> Pair("unverified", links.size)
        allDead -> Pair("dead", links.size)
        else -> Pair("none", links.size)
    }
}

fun resolveLinkStateAndCount(links: List<LinkEntity>, nowMs: Long): Pair<String, Int> {
    if (links.isEmpty()) return Pair("none", 0)
    val hasChecking = links.any { linkDisplayState(it.status, it.checkedAt, nowMs) == LinkDisplayState.CHECKING }
    val aliveCount = links.count { linkDisplayState(it.status, it.checkedAt, nowMs) == LinkDisplayState.ALIVE }
    val allDead = links.all { linkDisplayState(it.status, it.checkedAt, nowMs) == LinkDisplayState.DEAD }
    val allCantVerify = links.all { it.status == "blocked" || it.status == "error" }
    return when {
        hasChecking -> Pair("checking", links.size)
        aliveCount > 0 -> Pair("alive", links.size)
        allDead -> Pair("dead", links.size)
        allCantVerify -> Pair("unverified", links.size)
        else -> Pair("unverified", links.size)
    }
}

@Composable
fun LinkStatusInline(
    links: List<LinkEntity>,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    nowMs: Long = System.currentTimeMillis()
) {
    val (state, count) = resolveLinkStateAndCount(links, nowMs)
    val allCantVerify = links.isNotEmpty() && links.all { it.status == "blocked" || it.status == "error" }
    val overrideText = if (state == "unverified" && !allCantVerify) {
        pluralStringResource(R.plurals.link_count, count, count)
    } else null

    LinkStatusInline(
        state = state,
        count = count,
        onClick = onClick,
        modifier = modifier,
        isExpanded = isExpanded,
        text = overrideText
    )
}
