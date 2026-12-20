/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Device Connect controls and paired devices.
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.metrolist.android.R
import com.metrolist.shared.cast.MusicAssistantApi
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.compose.LifecycleStartEffect
import com.metrolist.android.deviceconnect.AndroidDeviceConnect
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ConnectedDevicesContent
import com.metrolist.shared.ui.components.rememberModalSheetState
import com.metrolist.shared.ui.settings.DeviceConnectSettingsHost
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDeviceConnectSheet(
    onDismissRequest: () -> Unit,
    onNavigateToIntegrations: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val castState = playerConnection?.castState?.collectAsState()?.value ?: CastState()
    val castDevices =
        playerConnection
            ?.castDevices
            ?.collectAsState()
            ?.value
            .orEmpty()
    LifecycleStartEffect(playerConnection, Settings.shared.castEnabled) {
        if (Settings.shared.castEnabled) playerConnection?.startCastDiscovery()
        onStopOrDispose { playerConnection?.stopCastDiscovery() }
    }
    var configureMusicAssistant by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val manager = AndroidDeviceConnect.manager
    val state by manager.state.collectAsState()
    val playbackState by manager.remote.state.collectAsState()
    val scope = rememberCoroutineScope()
    val requiredPermission = AndroidDeviceConnect.requiredLocalNetworkPermission()
    var permissionGranted by remember { mutableStateOf(AndroidDeviceConnect.canUseLocalNetwork(context)) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            permissionGranted = granted
            if (granted) scope.launch { manager.enable(context.applicationContext) }
        }

    LaunchedEffect(Unit) {
        manager.refreshPairingState()
        if (Settings.shared.deviceConnectEnabled && permissionGranted && !manager.state.value.enabled) {
            manager.restoreIfEnabled(context.applicationContext)
        }
    }

    AdaptiveModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState =
            rememberModalSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
    ) {
        ConnectedDevicesContent(
            modifier = Modifier.fillMaxHeight(),
            devices = castDevices,
            castState = castState,
            onDeviceClick = { playerConnection?.castTo(it) },
            onDisconnectCast = { playerConnection?.disconnectCast() },
            deviceState = state,
            syncState = playbackState,
            onEnableDeviceConnect = {
                if (permissionGranted || requiredPermission == null) {
                    scope.launch { manager.enable(context.applicationContext) }
                } else {
                    launcher.launch(requiredPermission)
                }
            },
            onTransferTo = manager.remote::transferTo,
            onClose = onDismissRequest,
            permissionRequired = !permissionGranted && requiredPermission != null,
            onOpenIntegrations = onNavigateToIntegrations,
            onConfigureMusicAssistant = { configureMusicAssistant = true },
        )
    }
    if (configureMusicAssistant) {
        MusicAssistantSetupDialog(
            onDismiss = { configureMusicAssistant = false },
            onChanged = {
                configureMusicAssistant = false
                playerConnection?.stopCastDiscovery()
                if (Settings.shared.castEnabled) playerConnection?.startCastDiscovery()
            },
        )
    }
}

@Composable
internal fun MusicAssistantSetupDialog(onDismiss: () -> Unit, onChanged: () -> Unit) {
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf(Settings.shared.musicAssistantUrl) }
    var host by remember { mutableStateOf(Settings.shared.musicAssistantStreamHost) }
    var token by remember { mutableStateOf(Settings.shared.musicAssistantToken) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Music Assistant") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.mass_connect_description))
                OutlinedTextField(
                    value = url, onValueChange = { url = it; failed = false },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.mass_connect_url)) },
                    enabled = !busy,
                )
                OutlinedTextField(
                    value = host, onValueChange = { host = it; failed = false },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.mass_connect_host)) },
                    enabled = !busy,
                )
                OutlinedTextField(
                    value = token, onValueChange = { token = it; failed = false },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.mass_connect_token)) },
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !busy,
                )
                if (failed) Text(stringResource(R.string.mass_connect_failed))
                if (busy) Text(stringResource(R.string.mass_connect_checking))
                if (!busy && Settings.shared.musicAssistantToken.isNotBlank()) {
                    TextButton(onClick = {
                        Settings.shared.musicAssistantToken = ""
                        Settings.shared.musicAssistantUrl = ""
                        Settings.shared.musicAssistantStreamHost = ""
                        onChanged()
                    }) { Text(stringResource(R.string.mass_connect_forget)) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && url.isNotBlank() && token.isNotBlank(),
                onClick = {
                    busy = true
                    scope.launch {
                        try {
                            MusicAssistantApi(url.trim(), token.trim(), host.trim()).devices()
                            Settings.shared.musicAssistantUrl = url.trim()
                            Settings.shared.musicAssistantStreamHost = host.trim()
                            Settings.shared.musicAssistantToken = token.trim()
                            onChanged()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            failed = true
                        } finally {
                            busy = false
                        }
                    }
                },
            ) { Text(stringResource(R.string.mass_connect_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(android.R.string.cancel)) } },
    )
}

@Composable
fun rememberDeviceConnectSettingsHost(): DeviceConnectSettingsHost {
    val context = LocalContext.current
    val manager = AndroidDeviceConnect.manager
    val scope = rememberCoroutineScope()
    val requiredPermission = AndroidDeviceConnect.requiredLocalNetworkPermission()
    var permissionGranted by remember { mutableStateOf(AndroidDeviceConnect.canUseLocalNetwork(context)) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            permissionGranted = granted
            if (granted && !manager.state.value.enabled) scope.launch { manager.enable(context.applicationContext) }
        }
    LaunchedEffect(Settings.shared.deviceConnectEnabled) {
        if (Settings.shared.deviceConnectEnabled) manager.refreshPairingState()
    }
    return DeviceConnectSettingsHost(
        state = manager.state,
        playbackState = manager.remote.state,
        permissionRequired = !permissionGranted && requiredPermission != null,
        onEnabledChange = { enabled ->
            if (!enabled) {
                manager.disable()
            } else if (AndroidDeviceConnect.canUseLocalNetwork(context) || requiredPermission == null) {
                scope.launch { manager.enable(context.applicationContext) }
            } else {
                launcher.launch(requiredPermission)
            }
        },
        onRequestPermission = { requiredPermission?.let(launcher::launch) },
        onUpdateName = manager::updateDeviceName,
        onUpdateServerPort = manager::updateServerPort,
        onRescan = manager::rescan,
        onConnectDirect = manager::connectDirect,
        onPair = manager::pair,
        onCancelPairing = manager::rejectPairing,
        onForget = { id -> scope.launch { manager.forget(id) } },
    )
}
