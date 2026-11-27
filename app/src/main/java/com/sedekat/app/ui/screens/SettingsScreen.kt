package com.sedekat.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sedekat.app.data.AppConfig
import com.sedekat.app.data.AppPreferences
import com.sedekat.app.data.ThemeMode
import com.sedekat.app.data.ThemePalette
import com.sedekat.app.ui.components.SedekatIcons
import com.sedekat.app.ui.components.TactileButton
import com.sedekat.app.ui.components.tactileClickable
import com.sedekat.app.ui.theme.SedekatTheme
import java.util.Locale

@Composable
fun SettingsScreen(
    config: AppConfig,
    isBatteryExempt: Boolean,
    onBack: () -> Unit,
    onUpdateConfig: ((AppConfig) -> AppConfig) -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onRequestPermissions: () -> Unit
) {
    val context = LocalContext.current
    val t = SedekatTheme.tokens

    var nameInput by remember(config.myCustomName) { mutableStateOf(config.myCustomName) }
    var roomInput by remember(config.pairRoomCode) { mutableStateOf(config.pairRoomCode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.background)
    ) {
        // Top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(t.surface)
                    .tactileClickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SedekatIcons.BackArrow,
                    contentDescription = "Kembali",
                    tint = t.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Pengaturan",
                color = t.textPrimary,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Identitas & Ruang Pasangan
            item {
                SectionContainer(title = "Identitas & Ruang Pasangan") {
                    Text(
                        text = "Nama Perangkat Ini",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 24) nameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Misal: HP Mash") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors()
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Peran Perangkat",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SegmentedChip(
                            label = "Perangkat A",
                            selected = config.deviceRole == "A",
                            modifier = Modifier.weight(1f),
                            onClick = { onUpdateConfig { it.copy(deviceRole = "A") } }
                        )
                        SegmentedChip(
                            label = "Perangkat B",
                            selected = config.deviceRole == "B",
                            modifier = Modifier.weight(1f),
                            onClick = { onUpdateConfig { it.copy(deviceRole = "B") } }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kode Ruang",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = roomInput,
                            onValueChange = { roomInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("sdk-xxxx-xxxx") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors()
                        )
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(t.surfaceSoft)
                                .tactileClickable { roomInput = AppPreferences.generateRoomCode() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = SedekatIcons.DiceShuffle,
                                contentDescription = "Acak Kode",
                                tint = t.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileButton(
                            text = "Simpan",
                            icon = SedekatIcons.Check,
                            modifier = Modifier.weight(1.1f),
                            height = 44.dp,
                            cornerRadius = 12.dp,
                            onClick = {
                                val cleanRoom = AppPreferences.sanitizeRoomCode(roomInput)
                                if (cleanRoom.length < 4) return@TactileButton
                                roomInput = cleanRoom
                                onUpdateConfig {
                                    it.copy(
                                        myCustomName = nameInput.trim().ifBlank { it.myDisplayName },
                                        pairRoomCode = cleanRoom
                                    )
                                }
                            }
                        )
                        TactileButton(
                            text = "Salin",
                            icon = SedekatIcons.Copy,
                            containerColor = t.surfaceSoft,
                            contentColor = t.textPrimary,
                            modifier = Modifier.weight(0.9f),
                            height = 44.dp,
                            cornerRadius = 12.dp,
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Kode Ruang Sedekat", config.pairRoomCode))
                            }
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(t.surfaceSoft)
                                .tactileClickable {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Kode ruang Sedekat: ${config.pairRoomCode}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Kode Sedekat"))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = SedekatIcons.Share,
                                contentDescription = "Bagikan",
                                tint = t.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 2. Tema & Tampilan (2 Tema: Hangat & Tenang + Light/Dark/Sistem)
            item {
                SectionContainer(title = "Tampilan & Tema") {
                    Text(
                        text = "Nuansa Warna",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeSwatchCard(
                            label = "Hangat",
                            subtitle = "Terracotta",
                            swatchColor = Color(0xFFD2532C),
                            selected = config.themePalette == ThemePalette.WARM,
                            modifier = Modifier.weight(1f),
                            onClick = { onUpdateConfig { it.copy(themePalette = ThemePalette.WARM) } }
                        )
                        ThemeSwatchCard(
                            label = "Tenang",
                            subtitle = "Sage-Teal",
                            swatchColor = Color(0xFF0F766E),
                            selected = config.themePalette == ThemePalette.CALM,
                            modifier = Modifier.weight(1f),
                            onClick = { onUpdateConfig { it.copy(themePalette = ThemePalette.CALM) } }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mode Cahaya",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            SegmentedChip(
                                label = mode.label,
                                selected = config.themeMode == mode,
                                modifier = Modifier.weight(1f),
                                onClick = { onUpdateConfig { it.copy(themeMode = mode) } }
                            )
                        }
                    }
                }
            }

            // 3. Pemicu Layar, Cooldown & Jam Hening (Quiet Hours)
            item {
                SectionContainer(title = "Pemantau Layar & Jadwal") {
                    ToggleRow(
                        title = "Saat Buka Kunci Layar",
                        subtitle = "Paling akurat menandakan HP sedang dipakai",
                        checked = config.triggerUnlock,
                        onCheckedChange = { v -> onUpdateConfig { it.copy(triggerUnlock = v) } }
                    )
                    ToggleRow(
                        title = "Saat Layar Menyala",
                        subtitle = "Kirim sinyal meski hanya menyalakan layar kunci",
                        checked = config.triggerScreenOn,
                        onCheckedChange = { v -> onUpdateConfig { it.copy(triggerScreenOn = v) } }
                    )
                    ToggleRow(
                        title = "Perbarui Status Layar Mati",
                        subtitle = "Menampilkan kapan layar mulai dimatikan",
                        checked = config.triggerScreenOff,
                        onCheckedChange = { v -> onUpdateConfig { it.copy(triggerScreenOff = v) } }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Jeda Anti-Spam (Cooldown)",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 3, 5, 10).forEach { m ->
                            SegmentedChip(
                                label = "$m mnt",
                                selected = config.cooldownMinutes == m,
                                modifier = Modifier.weight(1f),
                                onClick = { onUpdateConfig { it.copy(cooldownMinutes = m) } }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    ToggleRow(
                        title = "Jam Hening (Quiet Hours)",
                        subtitle = "Redam notifikasi masuk pada jam istirahat",
                        checked = config.quietHoursEnabled,
                        onCheckedChange = { v -> onUpdateConfig { it.copy(quietHoursEnabled = v) } }
                    )

                    if (config.quietHoursEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HourStepper(
                                label = "Mulai",
                                hour = config.quietStartHour,
                                modifier = Modifier.weight(1f),
                                onChange = { h -> onUpdateConfig { it.copy(quietStartHour = h) } }
                            )
                            HourStepper(
                                label = "Selesai",
                                hour = config.quietEndHour,
                                modifier = Modifier.weight(1f),
                                onChange = { h -> onUpdateConfig { it.copy(quietEndHour = h) } }
                            )
                        }
                    }
                }
            }

            // 4. Kesehatan Layanan & Izin
            item {
                SectionContainer(title = "Kesehatan Layanan & Izin") {
                    TactileButton(
                        text = if (isBatteryExempt) "Optimasi Baterai Sudah Bebas" else "Bebaskan Optimasi Baterai",
                        icon = SedekatIcons.ShieldBattery,
                        containerColor = if (isBatteryExempt) t.statusLiveSoft else t.primarySoft,
                        contentColor = if (isBatteryExempt) t.statusLive else t.onPrimarySoft,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRequestBatteryExemption
                    )
                    TactileButton(
                        text = "Periksa Izin Notifikasi, Lokasi & Kamera",
                        containerColor = t.surfaceSoft,
                        contentColor = t.textPrimary,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRequestPermissions
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionContainer(
    title: String,
    content: @Composable () -> Unit
) {
    val t = SedekatTheme.tokens
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(t.surface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            color = t.textPrimary,
            style = MaterialTheme.typography.titleMedium
        )
        content()
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val t = SedekatTheme.tokens
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = t.textPrimary,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = subtitle,
                color = t.textMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = t.onPrimary,
                checkedTrackColor = t.primary,
                uncheckedThumbColor = t.textSecondary,
                uncheckedTrackColor = t.surfaceSoft
            )
        )
    }
}

@Composable
private fun SegmentedChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val t = SedekatTheme.tokens
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) t.primary else t.surfaceSoft)
            .tactileClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) t.onPrimary else t.textSecondary,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
private fun ThemeSwatchCard(
    label: String,
    subtitle: String,
    swatchColor: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val t = SedekatTheme.tokens
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) t.primarySoft else t.surfaceSoft)
            .then(
                if (selected) Modifier.border(1.5.dp, t.primary, RoundedCornerShape(14.dp))
                else Modifier
            )
            .tactileClickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(swatchColor)
        )
        Column {
            Text(
                text = label,
                color = t.textPrimary,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                color = t.textSecondary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun HourStepper(
    label: String,
    hour: Int,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit
) {
    val t = SedekatTheme.tokens
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(t.surfaceSoft)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = label, color = t.textMuted, style = MaterialTheme.typography.labelSmall)
            Text(
                text = String.format(Locale.getDefault(), "%02d:00", hour),
                color = t.textPrimary,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(t.surface)
                    .tactileClickable { onChange((hour + 23) % 24) },
                contentAlignment = Alignment.Center
            ) {
                Text("-", color = t.textPrimary, style = MaterialTheme.typography.titleMedium)
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(t.surface)
                    .tactileClickable { onChange((hour + 1) % 24) },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = t.textPrimary, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SedekatTheme.tokens.primary,
    unfocusedBorderColor = SedekatTheme.tokens.divider,
    focusedContainerColor = SedekatTheme.tokens.surfaceSoft.copy(alpha = 0.45f),
    unfocusedContainerColor = SedekatTheme.tokens.surfaceSoft.copy(alpha = 0.45f),
    focusedTextColor = SedekatTheme.tokens.textPrimary,
    unfocusedTextColor = SedekatTheme.tokens.textPrimary
)
