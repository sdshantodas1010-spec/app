package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppReleaseInfo
import com.example.ui.state.AppUpdateUiState
import com.example.ui.state.MainUiState
import com.example.ui.state.t
import com.example.ui.theme.GenesisThemeTokens
import com.example.util.AppUpdateChecker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppUpdateModalDialog(
    uiState: MainUiState,
    onDismiss: () -> Unit
) {
    val update = uiState.appUpdate
    val release = update.latestRelease ?: return
    if (!update.updateAvailable) return

    val context = LocalContext.current
    val ext = GenesisThemeTokens.extended

    Dialog(
        onDismissRequest = { if (!release.mandatory) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !release.mandatory,
            dismissOnClickOutside = !release.mandatory,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Hero Gradient Top Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(ext.heroStart, ext.heroEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.SystemUpdate,
                                    contentDescription = "App update icon",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ext.accentGold.copy(alpha = 0.28f)
                            ) {
                                Text(
                                    text = if (release.mandatory) {
                                        uiState.t("REQUIRED UPDATE", "আবশ্যিক আপডেট")
                                    } else {
                                        uiState.t("NEW RELEASE READY", "নতুন ভার্সন এসেছে")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "GENESIS 22 · v${release.latestVersionName}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = uiState.t(
                                    "Installed: v${update.installedName} (#${update.installedCode}) → New: v${release.latestVersionName} (#${release.latestVersionCode})",
                                    "বর্তমান: v${update.installedName} (#${update.installedCode}) → নতুন: v${release.latestVersionName} (#${release.latestVersionCode})"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = uiState.t("What's New", "নতুন যা যুক্ত হয়েছে"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = release.releaseNotes.ifBlank {
                                uiState.t(
                                    "Performance upgrades, new student tools, and bug fixes for SUST GEB 22nd Batch.",
                                    "নতুন ফিচার, উন্নত পারফরম্যান্স ও বাগ ফিক্স যুক্ত হয়েছে।"
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { openApkDownloadUrl(context, release.downloadUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("update_dialog_download_btn")
                        ) {
                            Icon(
                                Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(uiState.t("Download APK", "APK ডাউনলোড"))
                        }

                        OutlinedButton(
                            onClick = { copyReleaseUrl(context, release.downloadUrl) },
                            modifier = Modifier.testTag("update_dialog_copy_btn")
                        ) {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = uiState.t("Copy APK link", "লিঙ্ক কপি"),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (!release.mandatory) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("update_dialog_later_btn")
                            ) {
                                Text(uiState.t("Later", "পরে আপডেট করব"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeUpdateBanner(
    uiState: MainUiState,
    onOpenDialog: () -> Unit
) {
    val update = uiState.appUpdate
    val release = update.latestRelease ?: return
    if (!update.updateAvailable) return

    val context = LocalContext.current
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDialog() }
            .testTag("home_update_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.NewReleases,
                        contentDescription = uiState.t("Update available", "আপডেট রয়েছে"),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = uiState.t(
                        "Update Available · v${release.latestVersionName}",
                        "নতুন আপডেট · v${release.latestVersionName}"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = release.releaseNotes.ifBlank {
                        uiState.t("Tap to view notes & download APK", "নোট দেখতে ও ডাউনলোড করতে ট্যাপ করুন")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = { openApkDownloadUrl(context, release.downloadUrl) },
                modifier = Modifier.testTag("home_update_download_btn")
            ) {
                Text(uiState.t("Get", "নিন"))
            }
        }
    }
}

@Composable
fun AppUpdateCheckerCard(
    uiState: MainUiState,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    val context = LocalContext.current
    val update: AppUpdateUiState = uiState.appUpdate
    val release: AppReleaseInfo? = update.latestRelease
    val ext = GenesisThemeTokens.extended

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_update_checker_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (update.updateAvailable) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (update.updateAvailable) Icons.Outlined.SystemUpdate else Icons.Outlined.CheckCircle,
                                contentDescription = uiState.t("App Version Status", "অ্যাপ ভার্সন স্ট্যাটাস"),
                                tint = if (update.updateAvailable) MaterialTheme.colorScheme.primary else ext.success,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = uiState.t("App Version & Updates", "অ্যাপ ভার্সন ও আপডেট"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "v${update.installedName} · Build ${update.installedCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (update.updateAvailable) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = uiState.t("UPDATE", "আপডেট"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (update.lastCheckedMillis > 0L) {
                val formatted = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
                    .format(Date(update.lastCheckedMillis))
                Text(
                    text = uiState.t("Last checked: $formatted", "সর্বশেষ যাচাই: $formatted"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!update.statusMessage.isNullOrBlank()) {
                Text(
                    text = update.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (update.updateAvailable) MaterialTheme.colorScheme.primary else ext.success,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (!update.checkError.isNullOrBlank()) {
                Text(
                    text = update.checkError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (update.updateAvailable && release != null) {
                HorizontalDivider()
                Text(
                    text = uiState.t(
                        "Latest: v${release.latestVersionName} (Build ${release.latestVersionCode}) · via ${release.source.uppercase(Locale.US)}",
                        "নতুন ভার্সন: v${release.latestVersionName} (Build ${release.latestVersionCode})"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (release.releaseNotes.isNotBlank()) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckUpdates,
                    enabled = !update.isChecking,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("check_updates_btn")
                ) {
                    if (update.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(uiState.t("Checking…", "যাচাই হচ্ছে…"))
                    } else {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(uiState.t("Check Updates", "আপডেট খুঁজুন"))
                    }
                }

                if (update.updateAvailable && release != null) {
                    Button(
                        onClick = { onOpenUpdateDialog() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_update_dialog_btn")
                    ) {
                        Icon(
                            Icons.Outlined.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(uiState.t("Update Now", "আপডেট করুন"))
                    }
                } else {
                    FilledTonalButton(
                        onClick = {
                            openApkDownloadUrl(
                                context,
                                release?.downloadUrl ?: AppUpdateChecker.DEFAULT_APK_URL
                            )
                        },
                        modifier = Modifier.testTag("apk_release_page_btn")
                    ) {
                        Icon(
                            Icons.Outlined.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("APK Link")
                    }
                }
            }
        }
    }
}

private fun openApkDownloadUrl(context: Context, url: String) {
    val safeUrl = url.trim().ifBlank { AppUpdateChecker.DEFAULT_APK_URL }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open link: $safeUrl", Toast.LENGTH_SHORT).show()
    }
}

private fun copyReleaseUrl(context: Context, url: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("GENESIS 22 APK URL", url))
    Toast.makeText(context, "APK download link copied", Toast.LENGTH_SHORT).show()
}
