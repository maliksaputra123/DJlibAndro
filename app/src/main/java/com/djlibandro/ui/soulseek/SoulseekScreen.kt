package com.djlibandro.ui.soulseek

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.soulseek.SoulseekResult
import com.djlibandro.ui.components.AppleMusicButton
import com.djlibandro.ui.components.EmptyState
import com.djlibandro.ui.components.LocalListBottomInset
import com.djlibandro.ui.components.NavBar
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.SurfaceRaised
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoulseekScreen(
    viewModel: SoulseekViewModel,
    initialQuery: String = "",
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showHostSheet by remember { mutableStateOf(false) }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            viewModel.setInitialQuery(initialQuery)
        }
    }

    LaunchedEffect(uiState.statusMessage, uiState.errorMessage) {
        val msg = uiState.errorMessage ?: uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = LocalListBottomInset.current)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = BgBlack,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            NavBar(
                title = stringResource(R.string.soulseek_title),
                titleAlpha = { 1f },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MusicRed
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showHostSheet = true },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.soulseek_host_settings),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = { viewModel.setQuery(it) },
                    placeholder = { Text(stringResource(R.string.soulseek_search_hint), color = TextTertiary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = MusicRed,
                        unfocusedBorderColor = Hairline,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = { viewModel.search() },
                    enabled = !uiState.isSearching && uiState.query.isNotBlank(),
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    if (uiState.isSearching) {
                        CircularProgressIndicator(color = MusicRed, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.soulseek_search_action),
                            tint = MusicRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Text(
                text = if (uiState.hasApiKey) {
                    stringResource(R.string.soulseek_host_ready, uiState.hostUrl)
                } else {
                    stringResource(R.string.soulseek_host_not_configured)
                },
                color = if (uiState.hasApiKey) TextTertiary else MusicRed,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            when {
                uiState.isSearching && uiState.results.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MusicRed)
                    }
                }
                uiState.results.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        EmptyState(
                            icon = Icons.Outlined.CloudDownload,
                            title = stringResource(R.string.soulseek_empty_title),
                            subtitle = stringResource(R.string.soulseek_empty_subtitle)
                        )
                        if (!uiState.hasApiKey) {
                            Spacer(modifier = Modifier.height(16.dp))
                            AppleMusicButton(
                                text = stringResource(R.string.soulseek_host_settings),
                                onClick = { showHostSheet = true }
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = LocalListBottomInset.current + 24.dp)
                    ) {
                        items(uiState.results, key = { "${it.username}|${it.filename}" }) { item ->
                            val reqKey = "${item.username}|${item.filename}"
                            val state = uiState.downloadStates[reqKey]
                                ?: if (reqKey in uiState.requestedKeys) SoulseekDownloadState.REQUESTED else null
                            SoulseekResultRow(
                                item = item,
                                state = state,
                                onDownloadClick = { viewModel.requestDownload(item) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 20.dp),
                                thickness = HairlineThickness,
                                color = Hairline
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHostSheet) {
        SoulseekHostSheet(
            currentHost = uiState.hostUrl,
            onDismiss = { showHostSheet = false },
            onSave = { host, key ->
                viewModel.saveHostConfig(host, key)
                showHostSheet = false
            }
        )
    }
}

@Composable
private fun SoulseekResultRow(
    item: SoulseekResult,
    state: SoulseekDownloadState?,
    onDownloadClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayName,
                color = TextPrimary,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sizeMb = "%.1f MB".format(item.sizeBytes / (1024.0 * 1024.0))
            val meta = listOfNotNull(
                item.extension.uppercase(),
                item.bitRate?.let { "${it} kbps" },
                sizeMb,
                item.username,
                if (item.hasFreeUploadSlot) "Free slot" else "Queued"
            ).joinToString(" · ")
            Text(
                text = meta,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        AppleMusicButton(
            text = when (state) {
                SoulseekDownloadState.REQUESTED -> stringResource(R.string.soulseek_requested)
                SoulseekDownloadState.DONE -> stringResource(R.string.soulseek_downloaded)
                SoulseekDownloadState.FAILED -> stringResource(R.string.soulseek_retry)
                null -> stringResource(R.string.soulseek_download)
            },
            // A failed request may be sent again; requested/done ones may not.
            enabled = state == null || state == SoulseekDownloadState.FAILED,
            onClick = onDownloadClick,
            // AppleMusicButton mengisi lebar penuh; tanpa lebar tetap, judul & info lagu terdesak jadi 0 lebar
            modifier = Modifier.width(128.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SoulseekHostSheet(
    currentHost: String,
    onDismiss: () -> Unit,
    onSave: (hostUrl: String, apiKey: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var host by remember { mutableStateOf(currentHost) }
    var apiKey by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceRaised
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.soulseek_host_settings),
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                label = { Text(stringResource(R.string.soulseek_host_url_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text(stringResource(R.string.soulseek_api_key_label)) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            AppleMusicButton(
                text = stringResource(R.string.action_save),
                onClick = { onSave(host, apiKey) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
