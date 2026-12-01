package com.angreecloud.theclosedscroll.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.angreecloud.theclosedscroll.data.AppSettings
import com.angreecloud.theclosedscroll.data.AppTheme
import com.angreecloud.theclosedscroll.data.EditorFont
import com.angreecloud.theclosedscroll.data.HomeLayout
import com.angreecloud.theclosedscroll.data.ReleaseInfo
import com.angreecloud.theclosedscroll.ui.theme.family

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit,
    onLock: () -> Unit,
    biometricAvailable: Boolean = false,
    onToggleBiometric: (Boolean) -> Unit = {},
    onChangePin: () -> Unit = {},
    onDuressClick: () -> Unit = {},
    appVersion: String = "1.1.0",
    update: ReleaseInfo? = null,
) {
    val uriHandler = LocalUriHandler.current
    val availableUpdate = update

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Customise",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        if (availableUpdate != null) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .clickable { uriHandler.openUri(availableUpdate.url) },
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = "App Update",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = "Version ${availableUpdate.version} is available. Tap to open the release.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                }
            }
        }

        SectionLabel("THEME")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppTheme.entries.forEach { theme ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.previewColor())
                            .border(
                                width = if (settings.theme == theme) 2.dp else 1.dp,
                                color = if (settings.theme == theme) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { onUpdate { it.copy(theme = theme) } },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = theme.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (settings.theme == theme) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(64.dp),
                    )
                }
            }
        }

        SectionLabel("TYPEFACE")
        EditorFont.entries.forEach { font ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (settings.font == font) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdate { it.copy(font = font) } },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Aa",
                        style = TextStyle(fontFamily = font.family, fontSize = 18.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = font.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (settings.font == font) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        SectionLabel("LAYOUT")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeLayout.entries.forEach { layout ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (settings.layout == layout) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (settings.layout == layout) {
                            Color.Transparent
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onUpdate { it.copy(layout = layout) } },
                ) {
                    Text(
                        text = layout.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (settings.layout == layout) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }

        SectionLabel("PRIVACY")
        SettingRow(
            title = "Telemetry",
            subtitle = "Nothing is collected. This is an opt-in placeholder.",
        ) {
            Switch(
                checked = settings.telemetry,
                onCheckedChange = { value -> onUpdate { it.copy(telemetry = value) } },
            )
        }
        SettingRow(
            title = "Biometric unlock",
            subtitle = if (biometricAvailable) {
                "Use your fingerprint to open the vault."
            } else {
                "Not available on this device."
            },
        ) {
            Switch(
                checked = settings.biometricEnabled,
                enabled = biometricAvailable,
                onCheckedChange = onToggleBiometric,
            )
        }
        SettingRow(
            title = "Change PIN",
            subtitle = "Update the PIN that opens your vault.",
            onClick = onChangePin,
        ) {
            Text(
                text = "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SettingRow(
            title = "Duress PIN",
            subtitle = "Click to set up duress password.",
            onClick = onDuressClick,
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        SettingRow(
            title = "Auto-lock",
            subtitle = autoLockLabel(settings.autoLockMinutes),
            onClick = {
                onUpdate { it.copy(autoLockMinutes = nextAutoLock(it.autoLockMinutes)) }
            },
        ) {
            Text(
                text = "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SettingRow(
            title = "Lock vault",
            subtitle = "Close it now.",
            onClick = onLock,
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        SectionLabel("OPEN SOURCE")
        InfoIsland {
            LinkRow("GitHub Repository", "AngreeCloud/GrapheneNotes") {
                uriHandler.openUri("https://github.com/AngreeCloud/GrapheneNotes")
            }
            IslandDivider()
            LinkRow("License", "MIT") {
                uriHandler.openUri("https://github.com/AngreeCloud/GrapheneNotes/blob/main/LICENSE")
            }
            IslandDivider()
            LinkRow("Privacy Policy", "What is stored, and what is not") {
                uriHandler.openUri("https://github.com/AngreeCloud/GrapheneNotes/blob/main/PRIVACY.md")
            }
            IslandDivider()
            LinkRow("Third-Party software", "Libraries and licences") {
                uriHandler.openUri("https://github.com/AngreeCloud/GrapheneNotes/blob/main/THIRD_PARTY.md")
            }
        }

        SectionLabel("UPDATES")
        InfoIsland {
            LinkRow("Version", appVersion) {
                uriHandler.openUri("https://github.com/AngreeCloud/GrapheneNotes/releases/latest")
            }
            IslandDivider()
            ToggleRow(
                title = "Check for updates",
                subtitle = "Off by default. Contacts GitHub only when on.",
                checked = settings.checkForUpdates,
                onCheckedChange = { value -> onUpdate { it.copy(checkForUpdates = value) } },
            )
            IslandDivider()
            ToggleRow(
                title = "Pre-release notifications",
                subtitle = "Include beta releases when checking.",
                checked = settings.preReleaseNotifications,
                enabled = settings.checkForUpdates,
                onCheckedChange = { value -> onUpdate { it.copy(preReleaseNotifications = value) } },
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "GrapheneNotes $appVersion",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 24.dp, bottom = 10.dp),
    )
}

@Composable
private fun InfoIsland(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
private fun LinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = "›",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun IslandDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline),
    )
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            trailing()
        }
    }
    Spacer(Modifier.height(8.dp))
}

private fun AppTheme.previewColor(): Color = when (this) {
    AppTheme.Dark -> Color(0xFF0E0D0B)
    AppTheme.Light -> Color(0xFFF6F0E4)
    AppTheme.Parchment -> Color(0xFFF1E7D3)
    AppTheme.Slate -> Color(0xFF0F141A)
    AppTheme.Graphite -> Color(0xFF121212)
}

private fun nextAutoLock(current: Int): Int = when (current) {
    1 -> 5
    5 -> 15
    15 -> 60
    60 -> 0
    else -> 1
}

private fun autoLockLabel(minutes: Int): String = when (minutes) {
    0 -> "Never"
    60 -> "1 hour"
    else -> "$minutes min"
}
