package com.sedekat.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sedekat.app.data.ActivityLog
import com.sedekat.app.data.AppConfig
import com.sedekat.app.data.ConnectionState
import com.sedekat.app.data.DeviceStatus
import com.sedekat.app.data.MomentItem
import com.sedekat.app.ui.components.SedekatIcons
import com.sedekat.app.ui.components.TactileButton
import com.sedekat.app.ui.components.tactileClickable
import com.sedekat.app.ui.theme.SedekatTheme
import com.sedekat.app.util.DeviceUtils
import com.sedekat.app.util.ImageUtils

@Composable
fun HomeScreen(
    config: AppConfig,
    myDevice: DeviceStatus,
    partnerDevice: DeviceStatus,
    latestMoment: MomentItem?,
    logs: List<ActivityLog>,
    connectionState: ConnectionState,
    serviceRunning: Boolean,
    lastError: String?,
    onToggleService: (Boolean) -> Unit,
    onSendPing: (String) -> Unit,
    onOpenMap: () -> Unit,
    onOpenMoments: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val t = SedekatTheme.tokens
    var customPing by remember { mutableStateOf("") }
    val partnerName = partnerDevice.displayName.ifBlank { config.defaultPartnerName }
    val partnerInitial = partnerName.take(1).uppercase()

    val distanceLabel = remember(myDevice.lat, myDevice.lng, partnerDevice.lat, partnerDevice.lng) {
        if (myDevice.hasLocation && partnerDevice.hasLocation) {
            val m = DeviceUtils.distanceMeters(
                myDevice.lat!!, myDevice.lng!!,
                partnerDevice.lat!!, partnerDevice.lng!!
            )
            DeviceUtils.formatDistance(m)
        } else {
            null
        }
    }

    val presetPings = remember {
        listOf("Lagi kangen", "Cek HP dong", "Sudah sampai", "Hati-hati ya")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(t.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!lastError.isNullOrBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.statusWarnSoft)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lastError,
                        color = t.statusWarn,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // 1. Partner Presence Hero Surface
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(t.surface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(t.primarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = partnerInitial,
                                color = t.onPrimarySoft,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(t.surface)
                                .padding(2.5.dp)
                                .clip(CircleShape)
                                .background(if (partnerDevice.isScreenOn) t.statusLive else t.textMuted)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = partnerName,
                            color = t.textPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val presenceLine = when {
                            partnerDevice.lastSeenAt <= 0L -> "Belum terhubung"
                            partnerDevice.isScreenOn -> "Layar aktif · ${DeviceUtils.formatRelativeTime(partnerDevice.lastSeenAt)}"
                            else -> "Layar mati · ${DeviceUtils.formatRelativeTime(partnerDevice.lastSeenAt)}"
                        }
                        Text(
                            text = presenceLine,
                            color = if (partnerDevice.isScreenOn) t.statusLive else t.textSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    if (partnerDevice.batteryLevel >= 0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(t.surfaceSoft)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = SedekatIcons.Battery,
                                contentDescription = null,
                                tint = if (partnerDevice.batteryLevel <= 15) t.statusDanger else t.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${partnerDevice.batteryLevel}%",
                                color = t.textPrimary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(t.surfaceSoft)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (config.userServiceEnabled) "Pemantau Aktif" else "Pemantau Nonaktif",
                        color = t.textPrimary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Switch(
                        checked = config.userServiceEnabled,
                        onCheckedChange = onToggleService,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = t.onPrimary,
                            checkedTrackColor = t.primary,
                            uncheckedThumbColor = t.textSecondary,
                            uncheckedTrackColor = t.surface
                        )
                    )
                }
            }
        }

        // 2. Quick Ping / Colek Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(t.surface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Colek Cepat",
                    color = t.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetPings.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(t.primarySoft)
                                .tactileClickable { onSendPing(preset) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = SedekatIcons.SparkNudge,
                                contentDescription = null,
                                tint = t.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = preset,
                                color = t.onPrimarySoft,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customPing,
                        onValueChange = { if (it.length <= 80) customPing = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Tulis pesan colek...",
                                color = t.textMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = t.primary,
                            unfocusedBorderColor = t.divider,
                            focusedContainerColor = t.surfaceSoft.copy(alpha = 0.45f),
                            unfocusedContainerColor = t.surfaceSoft.copy(alpha = 0.45f),
                            focusedTextColor = t.textPrimary,
                            unfocusedTextColor = t.textPrimary
                        )
                    )
                    TactileButton(
                        text = "Kirim",
                        icon = SedekatIcons.SendArrow,
                        enabled = customPing.isNotBlank(),
                        height = 52.dp,
                        cornerRadius = 14.dp,
                        onClick = {
                            val msg = customPing.trim()
                            if (msg.isNotEmpty()) {
                                onSendPing(msg)
                                customPing = ""
                            }
                        }
                    )
                }
            }
        }

        // 3. Two-Column Glance Strip: Latest Moment & Location
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(t.surface)
                        .tactileClickable { onOpenMoments() }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val bmp = remember(latestMoment?.id) {
                        latestMoment?.let { ImageUtils.decodeBase64Cached(it.id, it.imageBase64) }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(t.surfaceSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Momen terbaru",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = SedekatIcons.CameraMoment,
                                contentDescription = null,
                                tint = t.textMuted,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = "Momen",
                            color = t.textPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = latestMoment?.let {
                                it.caption.ifBlank { DeviceUtils.formatRelativeTime(it.createdAt) }
                            } ?: "Belum ada foto",
                            color = t.textSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(t.surface)
                        .tactileClickable { onOpenMap() }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(t.primarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SedekatIcons.MapPin,
                            contentDescription = null,
                            tint = t.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = distanceLabel ?: if (partnerDevice.hasLocation) "Aktif" else "--",
                            color = t.textPrimary,
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = "Lokasi $partnerName",
                            color = t.textPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (partnerDevice.locationUpdatedAt > 0L) {
                                DeviceUtils.formatRelativeTime(partnerDevice.locationUpdatedAt)
                            } else {
                                "Buka peta"
                            },
                            color = t.textSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4. Activity Log Heading
        if (logs.isNotEmpty()) {
            item {
                Text(
                    text = "Aktivitas Terakhir",
                    color = t.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            items(logs, key = { it.id }) { log ->
                val isMine = log.senderRole == config.deviceRole
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.surface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isMine) t.primary else t.statusLive)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.senderName.ifBlank { if (isMine) config.myDisplayName else partnerName },
                            color = t.textPrimary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = log.summary,
                            color = t.textSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = DeviceUtils.formatClock(log.createdAt),
                        color = t.textMuted,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
