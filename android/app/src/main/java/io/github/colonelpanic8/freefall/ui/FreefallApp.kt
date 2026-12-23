package io.github.colonelpanic8.freefall.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import io.github.colonelpanic8.freefall.SessionUiState
import io.github.colonelpanic8.freefall.auth.Account
import io.github.colonelpanic8.freefall.auth.CustomProvider
import io.github.colonelpanic8.freefall.auth.SignInState
import io.github.colonelpanic8.freefall.auth.parseCustomProvider
import io.github.colonelpanic8.freefall.control.ScreenControlStatus
import io.github.colonelpanic8.freefall.control.ScreenPrimitives
import io.github.colonelpanic8.freefall.control.ScreenRouteStatus
import io.github.colonelpanic8.freefall.control.ShizukuControlHost
import io.github.colonelpanic8.freefall.data.OverlayRestMode
import io.github.colonelpanic8.freefall.data.SettingsSnapshot
import io.github.colonelpanic8.freefall.data.ThemeMode
import io.github.colonelpanic8.freefall.data.TtsMode
import io.github.colonelpanic8.freefall.skydive.SessionPhase
import io.github.colonelpanic8.freefall.skydive.VirtualPreviewFrame
import io.github.colonelpanic8.freefall.t
import kotlin.math.hypot

@Composable
internal fun FreefallApp(
    session: SessionUiState,
    virtualPreview: VirtualPreviewFrame?,
    settings: SettingsSnapshot,
    account: Account?,
    signInState: SignInState,
    screenControl: ScreenControlStatus,
    canDrawOverlay: Boolean,
    canReadNotifications: Boolean,
    ignoringBatteryOptimizations: Boolean,
    shizukuSupported: Boolean,
    virtualDisplaySupported: Boolean,
    settingsOpen: Boolean,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onStartSignIn: () -> Unit,
    onCancelSignIn: () -> Unit,
    onSaveCustomProvider: (CustomProvider) -> Unit,
    onSignOut: () -> Unit,
    onRequestShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onRestartShizuku: () -> Unit,
    onRefreshRoutes: () -> Unit,
    onSavePortal: (Int, String) -> Unit,
    onLiveMicChange: (Boolean) -> Unit,
    onEffortChange: (String) -> Unit,
    onPreferredRouteChange: (String) -> Unit,
    onVirtualDisplayChange: (Boolean) -> Unit,
    onAssistantHandsFreeChange: (Boolean) -> Unit,
    onAllowLockedChange: (Boolean) -> Unit,
    onNotificationSummaryChange: (Boolean) -> Unit,
    onRequestMicrophone: () -> Unit,
    microphoneGranted: Boolean,
    defaultAssistant: Boolean,
    onTtsModeChange: (TtsMode) -> Unit,
    onAssistantRetriggerInterruptChange: (Boolean) -> Unit,
    onVirtualTap: (Float, Float) -> Unit,
    onVirtualSwipe: (Float, Float, Float, Float) -> Unit,
    onVirtualGlobal: (Int) -> Unit,
    onFloatingPillChange: (Boolean) -> Unit,
    onRestModeChange: (OverlayRestMode) -> Unit,
    onTapFeedbackChange: (Boolean) -> Unit,
    onShowInkChange: (Boolean) -> Unit,
    onClearOnStopChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSubmit: (String?) -> Unit,
    onStartVoiceAssistant: () -> Unit,
    onDictate: () -> Unit,
    onResume: () -> Unit,
    onInterrupt: () -> Unit,
    onEndSession: () -> Unit,
    onDismissError: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val signedIn = account != null
    val ready = signedIn && screenControl.ready

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FreefallTopBar(
                session = session,
                onOpenSettings = onOpenSettings,
            )
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxSize(),
            ) {
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    session.errorBanner?.let { error ->
                        val shizukuRoute = screenControl.routes.firstOrNull { it.id == "shizuku" }
                        val duplicatedByCard =
                            !session.active &&
                                account != null &&
                                !screenControl.ready &&
                                error == shizukuRoute?.detail
                        if (!duplicatedByCard) {
                            val shizukuIssue =
                                shizukuRoute?.health == ScreenRouteStatus.Health.ERROR ||
                                    screenControl.shizukuAccess == ShizukuControlHost.SERVER_STOPPED
                            val showShizukuRecovery = !session.active && shizukuSupported && screenControl.ready && shizukuIssue
                            ErrorBanner(
                                message = error,
                                onDismiss = onDismissError,
                                onRestartShizuku = if (showShizukuRecovery && screenControl.shizukuReady) onRestartShizuku else null,
                                onOpenShizuku = if (showShizukuRecovery) onOpenShizuku else null,
                            )
                        }
                    }

                    if (session.active) {
                        ActiveSessionContent(
                            session = session,
                            virtualPreview = virtualPreview,
                            onVirtualTap = onVirtualTap,
                            onVirtualSwipe = onVirtualSwipe,
                            onVirtualGlobal = onVirtualGlobal,
                        )
                    } else {
                        ReadyAndSetupContent(
                            settings = settings,
                            account = account,
                            signInState = signInState,
                            screenControl = screenControl,
                            canDrawOverlay = canDrawOverlay,
                            shizukuSupported = shizukuSupported,
                            virtualDisplaySupported = virtualDisplaySupported,
                            lastReply = session.latestReply,
                            lastSummary = session.lastResult?.summary,
                            onStartSignIn = onStartSignIn,
                            onCancelSignIn = onCancelSignIn,
                            onSaveCustomProvider = onSaveCustomProvider,
                            onRequestShizuku = onRequestShizuku,
                            onOpenShizuku = onOpenShizuku,
                            onRestartShizuku = onRestartShizuku,
                            onOpenSettings = onOpenSettings,
                            onLiveMicChange = onLiveMicChange,
                            onPickSuggestion = { draft = it },
                        )
                    }
                }

                // Bottom controls & composer
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (session.active) {
                        val extra = LocalFreefallColors.current
                        val canInterrupt = session.canInterrupt
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onEndSession,
                                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = extra.danger, contentColor = Color.White),
                            ) {
                                LeadGlyph(LeadGlyphKind.SQUARE, Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (canInterrupt && !session.virtualDisplay) t("End") else t("End Freefall"),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (canInterrupt) {
                                OutlinedButton(
                                    onClick = onInterrupt,
                                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                ) {
                                    Text(
                                        text = t("Interrupt"),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (!session.virtualDisplay) {
                                Button(
                                    onClick = onResume,
                                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                    shape = CircleShape,
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(t("Resume"), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    } else if (ready) {
                        if (draft.isBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (settings.liveMic) {
                                    Button(
                                        onClick = { onSubmit(null) },
                                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                        shape = CircleShape,
                                    ) {
                                        LeadGlyph(LeadGlyphKind.FILLED, MaterialTheme.colorScheme.onPrimary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (virtualDisplaySupported) t("Share screen") else t("Start listening"),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (virtualDisplaySupported) {
                                    OutlinedButton(
                                        onClick = if (screenControl.shizukuReady) onStartVoiceAssistant else onRequestShizuku,
                                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    ) {
                                        Icon(
                                            DictateIcon,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (screenControl.shizukuReady) t("Voice assistant") else t("Set up Shizuku"),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (session.active || ready) {
                        ComposerBar(
                            draft = draft,
                            onDraftChange = { draft = it },
                            placeholder = if (session.active) t("Ask a follow-up…") else t("Type a request…"),
                            onSend = {
                                val text = draft.trim()
                                if (text.isNotEmpty()) {
                                    draft = ""
                                    onSubmit(text)
                                }
                            },
                            onDictate = onDictate,
                        )
                    }
                }
            }
        }
    }

    if (settingsOpen) {
        SettingsSheet(
            settings = settings,
            account = account,
            screenControl = screenControl,
            canDrawOverlay = canDrawOverlay,
            canReadNotifications = canReadNotifications,
            ignoringBatteryOptimizations = ignoringBatteryOptimizations,
            shizukuSupported = shizukuSupported,
            virtualDisplaySupported = virtualDisplaySupported,
            onDismiss = onCloseSettings,
            onEffortChange = onEffortChange,
            onPreferredRouteChange = onPreferredRouteChange,
            onVirtualDisplayChange = onVirtualDisplayChange,
            onAssistantHandsFreeChange = onAssistantHandsFreeChange,
            onAllowLockedChange = onAllowLockedChange,
            onNotificationSummaryChange = onNotificationSummaryChange,
            onRequestMicrophone = onRequestMicrophone,
            microphoneGranted = microphoneGranted,
            defaultAssistant = defaultAssistant,
            onTtsModeChange = onTtsModeChange,
            onAssistantRetriggerInterruptChange = onAssistantRetriggerInterruptChange,
            onRequestShizuku = onRequestShizuku,
            onOpenShizuku = onOpenShizuku,
            onRestartShizuku = onRestartShizuku,
            onRefreshRoutes = onRefreshRoutes,
            onSavePortal = onSavePortal,
            onFloatingPillChange = onFloatingPillChange,
            onRestModeChange = onRestModeChange,
            onTapFeedbackChange = onTapFeedbackChange,
            onShowInkChange = onShowInkChange,
            onClearOnStopChange = onClearOnStopChange,
            onThemeModeChange = onThemeModeChange,
            onSignOut = onSignOut,
        )
    }
}

@Composable
private fun FreefallTopBar(
    session: SessionUiState,
    onOpenSettings: () -> Unit,
) {
    val extra = LocalFreefallColors.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        FreefallWordmark()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (session.active) {
                val activeVirtual = session.virtualDisplay && session.phase != SessionPhase.CONNECTING
                Surface(
                    shape = CircleShape,
                    color =
                        if (activeVirtual) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LeadGlyph(
                            kind = if (session.phase == SessionPhase.CONNECTING) LeadGlyphKind.SPINNER else LeadGlyphKind.FILLED,
                            color = if (activeVirtual) MaterialTheme.colorScheme.primary else extra.amber,
                        )
                        Text(
                            text =
                                when {
                                    session.phase == SessionPhase.CONNECTING -> t("Connecting")
                                    session.speaking -> t("Speaking")
                                    session.assistantMode -> t("Assistant")
                                    session.virtualDisplay -> t("Virtual")
                                    else -> t("Paused")
                                },
                            style = MaterialTheme.typography.labelMedium,
                            color =
                                if (activeVirtual) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                },
                        )
                    }
                }
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = t("Settings"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ReadyAndSetupContent(
    settings: SettingsSnapshot,
    account: Account?,
    signInState: SignInState,
    screenControl: ScreenControlStatus,
    canDrawOverlay: Boolean,
    shizukuSupported: Boolean,
    virtualDisplaySupported: Boolean,
    lastReply: String?,
    lastSummary: String?,
    onStartSignIn: () -> Unit,
    onCancelSignIn: () -> Unit,
    onSaveCustomProvider: (CustomProvider) -> Unit,
    onRequestShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onRestartShizuku: () -> Unit,
    onOpenSettings: () -> Unit,
    onLiveMicChange: (Boolean) -> Unit,
    onPickSuggestion: (String) -> Unit,
) {
    val context = LocalContext.current
    val extra = LocalFreefallColors.current
    val colors = MaterialTheme.colorScheme

    // Readiness status chips
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatusChip(
            label = account?.label ?: t("Sign in"),
            active = account != null,
            accent = if (account != null) colors.primary else extra.amber,
            onClick = { if (account == null) onStartSignIn() else onOpenSettings() },
        )
        StatusChip(
            label = screenControl.activeRoute?.label ?: t("Screen control"),
            active = screenControl.ready,
            accent = if (screenControl.ready) colors.primary else extra.amber,
            onClick = {
                if (!screenControl.ready && shizukuSupported) onRequestShizuku() else onOpenSettings()
            },
        )
        StatusChip(
            label = if (canDrawOverlay) t("Overlay on") else t("Overlay off"),
            active = canDrawOverlay,
            accent = if (canDrawOverlay) colors.primary else colors.onSurfaceVariant,
            onClick = {
                if (!canDrawOverlay && Build.VERSION.SDK_INT >= 26) context.openOverlayPermissionSettings() else onOpenSettings()
            },
        )
        if (virtualDisplaySupported && settings.virtualDisplay) {
            StatusChip(
                label = t("Virtual display"),
                active = true,
                accent = colors.primary,
                onClick = onOpenSettings,
            )
        }
    }

    // Account sign-in flow when not signed in
    if (account == null) {
        SignInCard(
            signInState = signInState,
            onStartSignIn = onStartSignIn,
            onCancelSignIn = onCancelSignIn,
        )
        CustomProviderCard(onSave = onSaveCustomProvider)
    } else if (!screenControl.ready) {
        val shizukuRoute = screenControl.routes.firstOrNull { it.id == "shizuku" }
        val shizukuErrored = shizukuSupported && shizukuRoute?.health == ScreenRouteStatus.Health.ERROR
        val shizukuStopped = shizukuSupported && screenControl.shizukuAccess == ShizukuControlHost.SERVER_STOPPED
        val showOpenShizuku =
            shizukuSupported &&
                (shizukuStopped || shizukuErrored || shizukuRoute?.detail == ShizukuControlHost.PERMISSION_DENIED)
        BorderedCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    when {
                        shizukuErrored -> t("Screen control needs attention")
                        shizukuStopped -> t("Shizuku is not running")
                        else -> t("Enable screen control")
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    t(
                        shizukuRoute?.detail
                            ?: "Freefall uses Shizuku (recommended) or local Portal to stream your screen and perform taps.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (shizukuErrored) {
                        Button(onClick = onRestartShizuku, shape = CircleShape, modifier = Modifier.heightIn(min = 40.dp)) {
                            Text(t("Restart helper"))
                        }
                    } else if (shizukuStopped) {
                        Button(onClick = onOpenShizuku, shape = CircleShape, modifier = Modifier.heightIn(min = 40.dp)) {
                            Text(t("Open Shizuku"))
                        }
                        OutlinedButton(
                            onClick = onRequestShizuku,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(t("Check Shizuku"))
                        }
                    } else if (shizukuSupported) {
                        Button(onClick = onRequestShizuku, shape = CircleShape, modifier = Modifier.heightIn(min = 40.dp)) {
                            Text(t("Allow Shizuku"))
                        }
                    }
                    if (showOpenShizuku && !shizukuStopped) {
                        OutlinedButton(
                            onClick = onOpenShizuku,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(t("Open Shizuku"))
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) {
                        Text(t("Configure Portal"))
                    }
                }
            }
        }
    }

    // Live mic + Overlay summary card
    BorderedCard {
        Column {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .toggleable(value = settings.liveMic, role = Role.Switch, onValueChange = onLiveMicChange)
                        .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(DictateIcon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
                Column(Modifier.weight(1f)) {
                    Text(t("Live microphone"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (settings.liveMic) t("Speak requests over any app") else t("Type or dictate requests"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                Switch(checked = settings.liveMic, onCheckedChange = null)
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp), color = colors.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FreefallMark(size = 22.dp)
                Column(Modifier.weight(1f)) {
                    Text(t("Skydive overlay"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (canDrawOverlay) {
                            if (settings.floatingPill) t("Drawings, tap ripples, and HUD pill") else t("Drawings and tap ripples")
                        } else {
                            t("Replies in Freefall and notification")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (!canDrawOverlay && Build.VERSION.SDK_INT >= 26) {
                    TextButton(onClick = { context.openOverlayPermissionSettings() }) { Text(t("Allow")) }
                } else {
                    Text(
                        settings.effort,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .border(1.dp, colors.outlineVariant, CircleShape)
                                .clickable(onClick = onOpenSettings)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }

    if (account != null && screenControl.ready) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(t("Explain this screen"), t("Open Clock"), t("Point out Wi-Fi settings")).forEach { sample ->
                Surface(
                    onClick = { onPickSuggestion(sample) },
                    shape = CircleShape,
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                    Text(
                        text = sample,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }

    if (!lastReply.isNullOrBlank()) {
        ReplyCard(reply = lastReply, label = t("LAST REPLY"))
    }
    if (!lastSummary.isNullOrBlank()) {
        Text(
            text = lastSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun SignInCard(
    signInState: SignInState,
    onStartSignIn: () -> Unit,
    onCancelSignIn: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    BorderedCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(t("Sign in with ChatGPT"), style = MaterialTheme.typography.titleMedium)
            when (signInState) {
                SignInState.Idle -> {
                    Text(
                        t("Freefall connects directly to OpenAI Skydive using your ChatGPT subscription."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Button(
                        onClick = onStartSignIn,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(t("Sign in with device code"), style = MaterialTheme.typography.labelLarge)
                    }
                }

                SignInState.Requesting -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(t("Requesting sign-in code…"), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                is SignInState.Waiting -> {
                    Text(
                        t("Enter this one-time code in your browser to approve Freefall:"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SelectionContainer {
                            Text(
                                text = signInState.userCode,
                                style = DeviceCodeTextStyle,
                                color = colors.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { copyText(context, signInState.userCode, t("Sign-in code")) },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        ) {
                            Text(t("Copy code"))
                        }
                        Button(
                            onClick = {
                                copyText(context, signInState.userCode, t("Sign-in code"))
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, signInState.verificationUrl.toUri()))
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        ) {
                            Text(t("Open browser"))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            Text(t("Waiting for approval…"), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                        TextButton(onClick = onCancelSignIn) { Text(t("Cancel")) }
                    }
                }

                is SignInState.Failed -> {
                    Text(signInState.message, style = MaterialTheme.typography.bodyMedium, color = colors.error)
                    Button(
                        onClick = onStartSignIn,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                    ) {
                        Text(t("Try again"))
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomProviderCard(onSave: (CustomProvider) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var name by rememberSaveable { mutableStateOf("") }
    var baseUrl by rememberSaveable { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    BorderedCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(t("Custom provider"), style = MaterialTheme.typography.titleMedium)
            Text(
                t("Use your own Skydive-compatible endpoint, API key and model."),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                t("Freefall calls <base>/realtime/sd with this key and model."),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(t("Provider name (optional)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = baseUrl,
                onValueChange = {
                    baseUrl = it
                    error = null
                },
                label = { Text(t("Base URL")) },
                placeholder = { Text(t("e.g. https://api.example.com/v1")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = {
                    apiKey = it
                    error = null
                },
                label = { Text(t("API key")) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = model,
                onValueChange = {
                    model = it
                    error = null
                },
                label = { Text(t("Model")) },
                placeholder = { Text(t("e.g. skydive")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.error)
            }
            Button(
                onClick = {
                    parseCustomProvider(name, baseUrl, apiKey, model)
                        .onSuccess(onSave)
                        .onFailure { error = it.message ?: t("Enter a valid provider configuration.") }
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(t("Save and sign in"), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ActiveSessionContent(
    session: SessionUiState,
    virtualPreview: VirtualPreviewFrame?,
    onVirtualTap: (Float, Float) -> Unit,
    onVirtualSwipe: (Float, Float, Float, Float) -> Unit,
    onVirtualGlobal: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BorderedCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text =
                    when {
                        session.phase == SessionPhase.CONNECTING -> t("Connecting…")
                        session.micIssue != null -> t("Microphone unavailable")
                        session.speaking -> if (session.assistantMode) t("Voice assistant speaking") else t("Speaking…")
                        session.assistantMode -> t("Voice assistant active")
                        session.virtualDisplay -> t("Virtual display active")
                        else -> t("Sharing paused")
                    },
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text =
                    when {
                        session.phase == SessionPhase.CONNECTING -> {
                            session.statusLine.ifBlank { t("Connecting to OpenAI Skydive…") }
                        }

                        session.micIssue != null -> {
                            session.micIssue
                        }

                        session.assistantMode -> {
                            session.statusLine.ifBlank {
                                t("Operating your apps on a virtual display with spoken replies. You can watch below or switch apps.")
                            }
                        }

                        session.virtualDisplay -> {
                            session.statusLine.ifBlank {
                                t("Skydive is operating an offscreen virtual display with your apps. You can stay here or switch apps.")
                            }
                        }

                        else -> {
                            t(
                                "Skydive can't see your screen or hear you while Freefall is open. Tap Resume or send a follow-up " +
                                    "to return to your app.",
                            )
                        }
                    },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }

    if (session.virtualDisplay) {
        VirtualDisplayPreviewCard(
            preview = virtualPreview,
            onTap = onVirtualTap,
            onSwipe = onVirtualSwipe,
            onBack = { onVirtualGlobal(ScreenPrimitives.GLOBAL_BACK) },
            onHome = { onVirtualGlobal(ScreenPrimitives.GLOBAL_HOME) },
            onNotifications = { onVirtualGlobal(ScreenPrimitives.GLOBAL_NOTIFICATIONS) },
        )
    }

    session.latestReply?.takeIf { it.isNotBlank() }?.let { reply ->
        ReplyCard(reply = reply, label = t("LATEST REPLY"))
    }

    if (session.steps.isNotEmpty()) {
        var expanded by rememberSaveable { mutableStateOf(false) }
        BorderedCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = t("PHONE ACTIONS (%d)", session.steps.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                    )
                }
                if (expanded) {
                    HorizontalDivider(color = colors.outlineVariant)
                    session.steps.takeLast(30).forEach { step ->
                        Text(
                            text = "#${step.number} [${step.status}] ${step.detail}",
                            style = ActionLogTextStyle,
                            color = if (step.status == "ok") colors.onSurface else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplyCard(
    reply: String,
    label: String,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var copied by remember(reply) { mutableStateOf(false) }
    BorderedCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = colors.primary)
                TextButton(
                    onClick = {
                        copyText(context, reply, t("Freefall reply"))
                        copied = true
                    },
                ) {
                    Text(if (copied) t("Copied") else t("Copy"))
                }
            }
            SelectionContainer {
                Text(reply, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
            }
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    onRestartShizuku: (() -> Unit)? = null,
    onOpenShizuku: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.errorContainer,
        border = BorderStroke(1.dp, colors.error),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = t(message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDismiss) {
                    Text(t("Dismiss"), color = colors.onErrorContainer)
                }
            }
            if (onRestartShizuku != null || onOpenShizuku != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (onRestartShizuku != null) {
                        OutlinedButton(
                            onClick = onRestartShizuku,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.error),
                            modifier = Modifier.heightIn(min = 36.dp),
                        ) {
                            Text(t("Restart helper"), color = colors.onErrorContainer)
                        }
                    }
                    if (onOpenShizuku != null) {
                        OutlinedButton(
                            onClick = onOpenShizuku,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.error),
                            modifier = Modifier.heightIn(min = 36.dp),
                        ) {
                            Text(t("Open Shizuku"), color = colors.onErrorContainer)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) colors.primaryContainer.copy(alpha = 0.45f) else colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.heightIn(min = 32.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            LeadGlyph(if (active) LeadGlyphKind.FILLED else LeadGlyphKind.RING, accent)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ComposerBar(
    draft: String,
    onDraftChange: (String) -> Unit,
    placeholder: String,
    onSend: () -> Unit,
    onDictate: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            placeholder = { Text(placeholder, color = colors.onSurfaceVariant) },
            maxLines = 3,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerLowest,
                    unfocusedContainerColor = colors.surfaceContainerLowest,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant,
                ),
        )
        val hasText = draft.isNotBlank()
        Surface(
            onClick = if (hasText) onSend else onDictate,
            shape = CircleShape,
            color = if (hasText) colors.primary else colors.surfaceContainerHigh,
            border = if (hasText) null else BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (hasText) SendIcon else DictateIcon,
                    contentDescription = if (hasText) t("Send") else t("Dictate"),
                    tint = if (hasText) colors.onPrimary else colors.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun VirtualDisplayPreviewCard(
    preview: VirtualPreviewFrame?,
    onTap: (Float, Float) -> Unit,
    onSwipe: (Float, Float, Float, Float) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onNotifications: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var expanded by rememberSaveable { mutableStateOf(false) }

    BorderedCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = t("VIRTUAL DISPLAY"),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                )
                if (preview != null) {
                    TextButton(onClick = { expanded = true }) {
                        Text(t("Expand"))
                    }
                }
            }

            if (preview != null && !preview.bitmap.isRecycled) {
                VirtualDisplayViewport(
                    preview = preview,
                    modifier = Modifier.heightIn(max = 420.dp),
                    onTap = onTap,
                    onSwipe = onSwipe,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).heightIn(min = 40.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                    ) {
                        Text(t("Back"), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        modifier = Modifier.weight(1f).heightIn(min = 40.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                    ) {
                        Text(t("Home"), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onNotifications,
                        modifier = Modifier.weight(1f).heightIn(min = 40.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                    ) {
                        Text(t("Notifs"), style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = t("Waiting for virtual display frame…"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (expanded && preview != null && !preview.bitmap.isRecycled) {
        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = colors.background,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        VirtualDisplayViewport(
                            preview = preview,
                            modifier = Modifier.fillMaxSize(),
                            onTap = onTap,
                            onSwipe = onSwipe,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant),
                        ) {
                            Text(t("Back"))
                        }
                        OutlinedButton(
                            onClick = onHome,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant),
                        ) {
                            Text(t("Home"))
                        }
                        OutlinedButton(
                            onClick = onNotifications,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant),
                        ) {
                            Text(t("Notifs"))
                        }
                        Button(
                            onClick = { expanded = false },
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        ) {
                            Text(t("Close"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualDisplayViewport(
    preview: VirtualPreviewFrame,
    modifier: Modifier = Modifier,
    onTap: (Float, Float) -> Unit,
    onSwipe: (Float, Float, Float, Float) -> Unit,
) {
    val aspect = (preview.screenWidth.toFloat() / preview.screenHeight.coerceAtLeast(1).toFloat()).coerceIn(0.3f, 3f)
    val imageBitmap = remember(preview.bitmap) { preview.bitmap.asImageBitmap() }
    val shape = RoundedCornerShape(10.dp)
    Image(
        bitmap = imageBitmap,
        contentDescription = t("Live virtual display preview"),
        contentScale = ContentScale.FillBounds,
        modifier =
            modifier
                .aspectRatio(aspect)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = down.position
                        var last = start
                        var moved = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            last = change.position
                            if (hypot((last.x - start.x).toDouble(), (last.y - start.y).toDouble()) > 24.0) {
                                moved = true
                            }
                            if (moved) change.consume()
                            if (!change.pressed) break
                        }
                        if (size.width > 0 && size.height > 0) {
                            val sx = (start.x / size.width).coerceIn(0f, 1f)
                            val sy = (start.y / size.height).coerceIn(0f, 1f)
                            if (moved) {
                                val ex = (last.x / size.width).coerceIn(0f, 1f)
                                val ey = (last.y / size.height).coerceIn(0f, 1f)
                                onSwipe(sx, sy, ex, ey)
                            } else {
                                onTap(sx, sy)
                            }
                        }
                    }
                },
    )
}

private fun copyText(
    context: Context,
    value: String,
    label: String,
) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, t("Copied %s", label), Toast.LENGTH_SHORT).show()
}
