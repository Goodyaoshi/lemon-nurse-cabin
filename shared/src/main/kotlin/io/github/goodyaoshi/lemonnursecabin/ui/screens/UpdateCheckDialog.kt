package io.github.goodyaoshi.lemonnursecabin.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.model.AppPlatform
import io.github.goodyaoshi.lemonnursecabin.data.model.GH_PROXY_PREFIX
import io.github.goodyaoshi.lemonnursecabin.data.model.ReleaseAsset
import io.github.goodyaoshi.lemonnursecabin.data.model.RELEASES_PAGE_URL
import io.github.goodyaoshi.lemonnursecabin.data.model.ReleaseUrls
import io.github.goodyaoshi.lemonnursecabin.data.model.UpdateCheckState
import io.github.goodyaoshi.lemonnursecabin.data.model.UpdateGuidance
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme

/**
 * 手动检查更新弹窗：仅查询版本并跳系统浏览器下载，不自动下载安装。
 * 下载链接全部经 gh-proxy.org 代理，并提供「复制链接」备用。
 */
@Composable
fun UpdateCheckDialog(
    state: UpdateCheckState,
    platform: AppPlatform,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onOpenDownload: (String) -> Unit,
    onCopyLink: (String) -> Unit
) {
    val extra = CabinTheme.colors
    if (state is UpdateCheckState.Idle) return

    AlertDialog(
        onDismissRequest = { if (state !is UpdateCheckState.Checking) onDismiss() },
        containerColor = extra.paper,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (state) {
                        is UpdateCheckState.Checking -> "检查更新中"
                        is UpdateCheckState.UpToDate -> "已是最新版本"
                        is UpdateCheckState.Available -> "发现新版本 ${state.release.tagName}"
                        is UpdateCheckState.Failed -> "检查更新失败"
                        UpdateCheckState.Idle -> ""
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (state) {
                    UpdateCheckState.Idle, UpdateCheckState.Checking -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "正在查询最新版本…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    is UpdateCheckState.UpToDate -> {
                        Text(
                            text = "当前版本 ${state.currentVersion}，与线上最新版本 ${state.latestVersion} 一致，无需更新。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                    }

                    is UpdateCheckState.Failed -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "代理地址：$GH_PROXY_PREFIX",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = { onOpenDownload(ReleaseUrls.viaProxy(RELEASES_PAGE_URL)) },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                        ) {
                            Text("打开 Release 页面", color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    is UpdateCheckState.Available -> {
                        Text(
                            text = "当前版本 ${state.currentVersion} → 新版本 ${state.release.version}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        state.release.publishedAt?.takeIf { it.length >= 10 }?.let {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "发布日期：${it.take(10)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        state.release.notes?.let { notes ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "更新说明",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 20.sp
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = extra.lemonSoft
                        ) {
                            Text(
                                text = UpdateGuidance.installHint(platform),
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.onLemonSoft,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        val assets = ReleaseUrls.preferredAssets(state.release, platform)
                        assets.forEachIndexed { index, asset ->
                            if (index > 0) Spacer(Modifier.height(10.dp))
                            DownloadOptionRow(
                                asset = asset,
                                onOpenDownload = onOpenDownload,
                                onCopyLink = onCopyLink
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = { onOpenDownload(ReleaseUrls.viaProxy(RELEASES_PAGE_URL)) },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                        ) {
                            Text("查看全部 Release", color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateCheckState.UpToDate -> TextButton(onClick = onDismiss) {
                    Text("知道了", color = MaterialTheme.colorScheme.primary)
                }

                is UpdateCheckState.Available -> TextButton(onClick = onDismiss) {
                    Text("稍后再说", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                is UpdateCheckState.Failed -> Row {
                    TextButton(onClick = onDismiss) {
                        Text("关闭", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onRetry) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("重试", color = MaterialTheme.colorScheme.primary)
                    }
                }

                UpdateCheckState.Checking -> TextButton(onClick = onDismiss) {
                    Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                UpdateCheckState.Idle -> {}
            }
        }
    )
}

@Composable
private fun DownloadOptionRow(
    asset: ReleaseAsset,
    onOpenDownload: (String) -> Unit,
    onCopyLink: (String) -> Unit
) {
    val extra = CabinTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = asset.name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatAssetSize(asset.sizeBytes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { onOpenDownload(asset.proxyUrl) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = UpdateGuidance.downloadButtonLabel(asset),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { onCopyLink(asset.proxyUrl) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("复制链接", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

private fun formatAssetSize(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
    bytes >= 1024 -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}
