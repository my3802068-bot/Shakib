package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.InstalledVirtualAppEntity
import com.example.data.model.PerformanceProfile
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.VirtualAppId
import com.example.ui.components.VirtualPhoneViewport
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RealmeAmber
import com.example.util.HostMemoryTelemetry
import com.example.util.InstalledHostApp
import kotlinx.coroutines.flow.Flow

@Composable
fun FullVirtualPhoneScreen(
    phone: CloudPhoneEntity,
    customCloudApps: List<CustomCloudAppEntity>,
    installedAppsFlow: Flow<List<InstalledVirtualAppEntity>>,
    hostApps: List<InstalledHostApp>,
    memoryTelemetry: HostMemoryTelemetry,
    notesFlow: Flow<List<CloudNoteEntity>>,
    onBackToFleet: () -> Unit,
    onMinimizeToMiniDesktop: () -> Unit,
    onFloatOutsideApp: () -> Unit,
    onCopyPhone: () -> Unit,
    onToggleMirrorSync: () -> Unit,
    onPinToHomeScreen: (String?, String?, String?) -> Unit,
    onSelectApp: (VirtualAppId) -> Unit,
    onLaunchUrl: (String) -> Unit,
    onBrowserUrlChanged: (String) -> Unit,
    onInstallPlayApp: (PlayStoreCatalogItem) -> Unit,
    onUninstallPlayApp: (String) -> Unit,
    onChangePerf: (PerformanceProfile) -> Unit,
    onTurboBoost: () -> Unit,
    onUpdateWallpaper: (String, String?) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val brand = DeviceBrand.fromId(phone.brand)

    BackHandler(onBack = onBackToFleet)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141519))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Host Control Strip
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackToFleet,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("full_phone_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit to Fleet",
                            tint = Color.White
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = phone.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "State auto-saved",
                                tint = InfinixGreen,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled)
                                "${phone.modelName} • Mirror Sync ON"
                            else
                                "${phone.modelName} • Auto-Saved ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) InfinixGreen else brand.accentColor,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onCopyPhone,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("full_phone_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Cloud Phone",
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        color = InfinixGreen.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onFloatOutsideApp)
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                            .testTag("full_phone_float_outside_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PictureInPictureAlt,
                                contentDescription = "Float Outside App",
                                tint = InfinixGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Float",
                                style = MaterialTheme.typography.labelSmall,
                                color = InfinixGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { onPinToHomeScreen(phone.activeAppId, phone.name, null) },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pin to Home Screen",
                            tint = RealmeAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onMinimizeToMiniDesktop,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("minimize_to_mini_desktop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DesktopWindows,
                            contentDescription = "Minimize to Mini Desktop",
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Preview-Phone Frame + Right Side Hardware Control Pill (matches screenshot!)
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rounded Phone Frame
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF0A0B0E),
                border = BorderStroke(1.5.dp, ObsidianCardBorder),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                VirtualPhoneViewport(
                    phone = phone,
                    customCloudApps = customCloudApps,
                    installedAppsFlow = installedAppsFlow,
                    hostApps = hostApps,
                    memoryTelemetry = memoryTelemetry,
                    notesFlow = notesFlow,
                    isCompactMini = false,
                    onSelectApp = onSelectApp,
                    onLaunchUrl = onLaunchUrl,
                    onBrowserUrlChanged = onBrowserUrlChanged,
                    onInstallPlayApp = onInstallPlayApp,
                    onUninstallPlayApp = onUninstallPlayApp,
                    onChangePerf = onChangePerf,
                    onTurboBoost = onTurboBoost,
                    onUpdateWallpaper = onUpdateWallpaper,
                    onAddNote = onAddNote,
                    onDeleteNote = onDeleteNote,
                    onPinAppToHome = { appId, label, url -> onPinToHomeScreen(appId, label, url) },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Preview-Style Side Hardware Control Rail
            Surface(
                shape = CircleShape,
                color = Color(0xFF22242A),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SideHardwareButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        description = "Phone Back",
                        tint = Color.White,
                        onClick = { onSelectApp(VirtualAppId.HOME) }
                    )
                    SideHardwareButton(
                        icon = Icons.Filled.Home,
                        description = "Phone Home",
                        tint = Color.White,
                        onClick = { onSelectApp(VirtualAppId.HOME) }
                    )
                    SideHardwareButton(
                        icon = Icons.Filled.Apps,
                        description = "App Switcher",
                        tint = Color.White,
                        onClick = { onSelectApp(VirtualAppId.APPS) }
                    )
                    SideHardwareButton(
                        icon = Icons.Filled.Sync,
                        description = "Toggle Mirror Sync",
                        tint = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) InfinixGreen else Color.Gray,
                        onClick = onToggleMirrorSync
                    )
                    SideHardwareButton(
                        icon = Icons.Filled.ContentCopy,
                        description = "Copy Phone",
                        tint = CyberCyan,
                        onClick = onCopyPhone
                    )
                    SideHardwareButton(
                        icon = Icons.Filled.Refresh,
                        description = "Reload / Boost",
                        tint = Color.White,
                        onClick = onTurboBoost
                    )
                    SideHardwareButton(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        description = "System Audio / Boost",
                        tint = Color.White,
                        onClick = { onSelectApp(VirtualAppId.BOOST) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SideHardwareButton(
    icon: ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}
