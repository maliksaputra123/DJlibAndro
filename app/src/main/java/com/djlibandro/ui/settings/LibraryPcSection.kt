package com.djlibandro.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djlibandro.R
import com.djlibandro.data.soulseek.SlskdConnectionCheck
import com.djlibandro.ui.theme.Hairline
import com.djlibandro.ui.theme.HairlineThickness
import com.djlibandro.ui.theme.LinkAlive
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.OnAccent
import com.djlibandro.ui.theme.RadiusCard
import com.djlibandro.ui.theme.SurfaceDark
import com.djlibandro.ui.theme.TextPrimary
import com.djlibandro.ui.theme.TextSecondary
import com.djlibandro.ui.theme.TextTertiary

private val WarnAmber = Color(0xFFFF9F0A)

/** Message + colour for a connection check, worded as "what to do next". */
@Composable
private fun checkText(check: SlskdConnectionCheck): Pair<String, Color> = when (check) {
    SlskdConnectionCheck.OK -> stringResource(R.string.pc_check_ok) to LinkAlive
    SlskdConnectionCheck.INVALID_URL -> stringResource(R.string.pc_check_invalid_url) to MusicRed
    SlskdConnectionCheck.NO_API_KEY -> stringResource(R.string.pc_check_no_key) to WarnAmber
    SlskdConnectionCheck.UNREACHABLE -> stringResource(R.string.pc_check_unreachable) to MusicRed
    SlskdConnectionCheck.BAD_API_KEY -> stringResource(R.string.pc_check_bad_key) to MusicRed
    SlskdConnectionCheck.HOST_ERROR -> stringResource(R.string.pc_check_host_error) to MusicRed
}

@Composable
fun LibraryPcSection(viewModel: PcConnectionViewModel, canWriteFiles: Boolean) {
    val state by viewModel.uiState.collectAsState()
    var host by rememberSaveable { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    LaunchedEffect(state.hostUrl) { if (host.isBlank()) host = state.hostUrl }

    SectionLabel(stringResource(R.string.settings_section_library_pc))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RadiusCard)
            .background(SurfaceDark)
    ) {
        // Library folder on this phone
        val lib = state.library
        val (libLine, libColor) = when {
            lib == null -> stringResource(R.string.pc_library_checking) to TextSecondary
            !lib.exists -> stringResource(R.string.pc_library_missing) to MusicRed
            !lib.isSyncedLibrary -> stringResource(R.string.pc_library_not_synced, lib.audioFiles) to WarnAmber
            else -> stringResource(R.string.pc_library_ok, lib.audioFiles) to LinkAlive
        }
        StatusRow(
            icon = { Icon(Icons.Outlined.FolderOpen, null, tint = MusicRed, modifier = Modifier.size(24.dp)) },
            title = stringResource(R.string.pc_library_title),
            subtitle = "Music/DJLIB",
            status = libLine,
            statusColor = libColor
        )
        if (lib != null && lib.exists) {
            val now = System.currentTimeMillis()
            val last = lib.pcLastSeenMs
            val (syncLine, syncColor) = when (PcHeartbeat.freshness(last, now)) {
                SyncFreshness.NEVER -> stringResource(R.string.pc_sync_never) to TextSecondary
                SyncFreshness.FRESH -> stringResource(R.string.pc_sync_last, PcHeartbeat.age(last!!, now)) to LinkAlive
                SyncFreshness.STALE -> stringResource(R.string.pc_sync_last, PcHeartbeat.age(last!!, now)) to WarnAmber
                SyncFreshness.OLD -> stringResource(R.string.pc_sync_old, PcHeartbeat.age(last!!, now)) to MusicRed
            }
            Text(
                text = syncLine,
                color = syncColor,
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(start = 52.dp, end = 16.dp, bottom = 12.dp)
                    .testTag("pc_last_synced")
            )
        }
        if (!canWriteFiles) {
            Text(
                text = stringResource(R.string.pc_library_write_needed),
                color = WarnAmber,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 52.dp, end = 16.dp, bottom = 12.dp)
            )
        }

        HorizontalDivider(color = Hairline, thickness = HairlineThickness)

        // PC connection (slskd)
        StatusRow(
            icon = { Icon(Icons.Outlined.Computer, null, tint = MusicRed, modifier = Modifier.size(24.dp)) },
            title = stringResource(R.string.pc_connection_title),
            subtitle = stringResource(R.string.pc_connection_desc),
            status = null,
            statusColor = TextSecondary
        )
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                label = { Text(stringResource(R.string.pc_connection_address_label)) },
                placeholder = { Text("http://192.168.0.10:5030", color = TextTertiary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("pc_host_field")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = {
                    Text(
                        stringResource(
                            if (state.hasApiKey) R.string.pc_connection_key_saved_label else R.string.pc_connection_key_label
                        )
                    )
                },
                singleLine = true,
                supportingText = if (state.hasApiKey) {
                    { Text(stringResource(R.string.pc_connection_key_keep_hint), color = TextTertiary) }
                } else null,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("pc_key_field")
            )
            Text(
                text = stringResource(R.string.pc_connection_where_hint),
                color = TextTertiary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        viewModel.saveAndTest(host, key)
                        key = ""
                    },
                    enabled = !state.isChecking && host.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MusicRed, contentColor = OnAccent),
                    modifier = Modifier.testTag("pc_test_button")
                ) {
                    Text(stringResource(R.string.pc_connection_save_test), fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(12.dp))
                if (state.isChecking) {
                    CircularProgressIndicator(color = MusicRed, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                }
            }
            val result: Pair<String, Color>? = when {
                state.saveError != null -> state.saveError!! to MusicRed
                state.check != null -> checkText(state.check!!)
                else -> null
            }
            if (result != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(8.dp).clip(CircleShape).background(result.second)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(result.first, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.testTag("pc_check_result"))
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = MusicRed,
    unfocusedBorderColor = Hairline,
    focusedLabelColor = TextSecondary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = MusicRed
)

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        color = TextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
    )
}

@Composable
private fun StatusRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    status: String?,
    statusColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        icon()
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            if (status != null) {
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(top = 4.dp)) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(statusColor)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(status, color = TextPrimary, fontSize = 13.sp)
                }
            }
        }
    }
}
