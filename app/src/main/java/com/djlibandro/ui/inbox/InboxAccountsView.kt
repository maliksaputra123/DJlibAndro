// Adapted from Sim-Radio-SwiftUI NavigationLink.swift (MIT License, © 2025 Alexey Vorobyov)
package com.djlibandro.ui.inbox

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.djlibandro.ui.components.LocalListBottomInset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.ui.theme.ChevronMuted
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.djlibandro.ui.components.LargeTitle
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.SectionTitle

/**
 * Top-level Inbox account list styled after Apple Music / Sim-Radio (FIX-6 B3):
 * - LargeTitle("Inbox") as first item
 * - Leading icon: 22.dp accent (MusicRed) inside 36.dp container
 * - Title: 20.sp, subtitle: 13.sp TextTertiary
 * - Chevron: 14.dp, StrokeGray (#464549)
 * - Row height: 52.dp, spacing: 11.dp, separator inset: 60.dp
 * - Preserves totalInboxCount, accounts, and tap actions
 */
@Composable
fun InboxAccountsView(
    totalInboxCount: Int,
    accounts: List<InboxAccountItem>,
    onSelectAll: () -> Unit,
    onSelectAccount: (InboxAccountItem) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = LocalListBottomInset.current),
        modifier = modifier.fillMaxSize()
    ) {
        // Item 0: Large title
        item(key = "large_title") {
            LargeTitle(title = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.tab_inbox))
        }

        // Row 1: All sources (Combined Inbox)
        item {
            AccountRow(
                icon = Icons.Outlined.AllInclusive,
                title = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.chip_all),
                subtitle = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.inbox_all_accounts_subtitle),
                count = totalInboxCount,
                onClick = onSelectAll
            )
            HorizontalDivider(
                modifier = Modifier.padding(start = 60.dp),
                thickness = HairlineThickness,
                color = Hairline
            )
        }

        // Section header for individual accounts
        if (accounts.isNotEmpty()) {
            item {
                Text(
                    text = androidx.compose.ui.res.stringResource(com.djlibandro.R.string.inbox_accounts_playlists_header),
                    style = SectionTitle,
                    modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp)
                )
            }

            items(accounts, key = { it.key }) { account ->
                val subtitle = if (account.isPlaylist) {
                    androidx.compose.ui.res.stringResource(com.djlibandro.R.string.inbox_playlist_label)
                } else {
                    account.kinds.joinToString(" • ") { it.replaceFirstChar { c -> c.uppercase() } }
                }

                AccountRow(
                    icon = if (account.isPlaylist) Icons.AutoMirrored.Outlined.QueueMusic else Icons.Outlined.Person,
                    title = account.title.ifBlank {
                        androidx.compose.ui.res.stringResource(com.djlibandro.R.string.inbox_account_default)
                    },
                    subtitle = subtitle,
                    count = account.inboxCount,
                    onClick = { onSelectAccount(account) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 60.dp),
                    thickness = HairlineThickness,
                    color = Hairline
                )
            }
        }
    }
}

@Composable
private fun AccountRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    count: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Leading Icon 22dp in 36dp container
        Box(
            modifier = Modifier.width(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MusicRed,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(11.dp))

        // Titles
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = TextTertiary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Count badge
        if (count > 0) {
            Text(
                text = count.toString(),
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        // Chevron 16dp ChevronMuted (>= 4.1:1 contrast on BgBlack)
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = ChevronMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}
