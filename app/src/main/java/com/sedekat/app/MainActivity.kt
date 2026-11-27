package com.sedekat.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sedekat.app.data.AppPreferences
import com.sedekat.app.data.AppTab
import com.sedekat.app.data.FirebaseRepository
import com.sedekat.app.service.NotificationHelper
import com.sedekat.app.service.PresenceService
import com.sedekat.app.ui.components.ConnectionStatusPill
import com.sedekat.app.ui.components.SedekatIcons
import com.sedekat.app.ui.components.tactileClickable
import com.sedekat.app.ui.screens.ChatScreen
import com.sedekat.app.ui.screens.HomeScreen
import com.sedekat.app.ui.screens.MapScreen
import com.sedekat.app.ui.screens.MomentsScreen
import com.sedekat.app.ui.screens.SettingsScreen
import com.sedekat.app.ui.theme.SedekatAppTheme
import com.sedekat.app.ui.theme.SedekatTheme

class MainActivity : ComponentActivity() {

    private lateinit var prefs: AppPreferences
    private var currentTab by mutableStateOf(AppTab.HOME)
    private var showSettings by mutableStateOf(false)
    private var hasLocationPermission by mutableStateOf(false)
    private var hasCameraPermission by mutableStateOf(false)
    private var isBatteryExempt by mutableStateOf(false)

    private val multiPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshPermissionStates()
        if (hasLocationPermission) {
            fetchAndUploadOwnLocationOnce()
            if (prefs.config.userServiceEnabled) {
                PresenceService.sendAction(this, PresenceService.ACTION_REBIND_CONFIG)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        prefs = AppPreferences.getInstance(this)
        handleIncomingTabIntent(intent)
        refreshPermissionStates()

        FirebaseRepository.ensureBound(this, prefs.config)
        if (prefs.config.userServiceEnabled && !FirebaseRepository.serviceRunning.value) {
            PresenceService.start(this)
        }
        requestInitialPermissionsIfNeeded()

        setContent {
            val config by prefs.configFlow.collectAsState()
            val connectionState by FirebaseRepository.connectionState.collectAsState()
            val serviceRunning by FirebaseRepository.serviceRunning.collectAsState()
            val myDevice by FirebaseRepository.myDevice.collectAsState()
            val partnerDevice by FirebaseRepository.partnerDevice.collectAsState()
            val messages by FirebaseRepository.messages.collectAsState()
            val moments by FirebaseRepository.moments.collectAsState()
            val logs by FirebaseRepository.logs.collectAsState()
            val lastError by FirebaseRepository.lastError.collectAsState()

            SedekatAppTheme(palette = config.themePalette, mode = config.themeMode) {
                if (showSettings) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SedekatTheme.tokens.background)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        SettingsScreen(
                            config = config,
                            isBatteryExempt = isBatteryExempt,
                            onBack = { showSettings = false },
                            onUpdateConfig = { transform ->
                                val prev = prefs.config
                                prefs.update(transform)
                                val next = prefs.config
                                if (prev.pairRoomCode != next.pairRoomCode || prev.deviceRole != next.deviceRole || prev.myCustomName != next.myCustomName) {
                                    FirebaseRepository.ensureBound(this@MainActivity, next, forceRestart = true)
                                    if (next.userServiceEnabled) {
                                        PresenceService.sendAction(this@MainActivity, PresenceService.ACTION_REBIND_CONFIG)
                                    }
                                }
                            },
                            onRequestBatteryExemption = { requestBatteryExemption() },
                            onRequestPermissions = { requestAllCorePermissions() }
                        )
                    }
                } else {
                    val t = SedekatTheme.tokens
                    val partnerName = partnerDevice.displayName.ifBlank { config.defaultPartnerName }

                    Scaffold(
                        containerColor = t.background,
                        topBar = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(t.background)
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_sedekat_brand),
                                    contentDescription = "Logo Sedekat",
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Sedekat",
                                    color = t.textPrimary,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                ConnectionStatusPill(
                                    connectionState = connectionState,
                                    serviceRunning = serviceRunning
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(t.surface)
                                        .tactileClickable { showSettings = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = SedekatIcons.SettingsGear,
                                        contentDescription = "Pengaturan",
                                        tint = t.textPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        },
                        bottomBar = {
                            SedekatBottomBar(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Crossfade(
                                targetState = currentTab,
                                animationSpec = tween(durationMillis = 180),
                                label = "tabCrossfade"
                            ) { tab ->
                                when (tab) {
                                    AppTab.HOME -> HomeScreen(
                                        config = config,
                                        myDevice = myDevice,
                                        partnerDevice = partnerDevice,
                                        latestMoment = moments.firstOrNull(),
                                        logs = logs,
                                        connectionState = connectionState,
                                        serviceRunning = serviceRunning,
                                        lastError = lastError,
                                        onToggleService = { enabled -> toggleMonitoringService(enabled) },
                                        onSendPing = { text ->
                                            FirebaseRepository.sendQuickPing(this@MainActivity, text)
                                        },
                                        onOpenMap = { currentTab = AppTab.MAP },
                                        onOpenMoments = { currentTab = AppTab.MOMENTS },
                                        onOpenSettings = { showSettings = true }
                                    )

                                    AppTab.MAP -> MapScreen(
                                        config = config,
                                        myDevice = myDevice,
                                        partnerDevice = partnerDevice,
                                        hasLocationPermission = hasLocationPermission,
                                        onRequestLocationPermission = { requestLocationPermissions() },
                                        onCheckLocationNow = {
                                            if (hasLocationPermission) {
                                                fetchAndUploadOwnLocationOnce()
                                                if (config.userServiceEnabled) {
                                                    PresenceService.sendAction(
                                                        this@MainActivity,
                                                        PresenceService.ACTION_REFRESH_LOCATION
                                                    )
                                                }
                                            }
                                            FirebaseRepository.requestPartnerLocation(this@MainActivity)
                                        }
                                    )

                                    AppTab.CHAT -> ChatScreen(
                                        config = config,
                                        partnerName = partnerName,
                                        messages = messages,
                                        onSendMessage = { msg ->
                                            FirebaseRepository.sendChatMessage(this@MainActivity, msg)
                                        }
                                    )

                                    AppTab.MOMENTS -> MomentsScreen(
                                        moments = moments,
                                        hasCameraPermission = hasCameraPermission,
                                        onRequestCameraPermission = {
                                            multiPermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                                        },
                                        onSendMoment = { caption, b64, onDone ->
                                            FirebaseRepository.sendMoment(this@MainActivity, caption, b64) { ok, err ->
                                                runOnUiThread { onDone(ok, err) }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingTabIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        FirebaseRepository.isAppInForeground = true
        refreshPermissionStates()
    }

    override fun onPause() {
        super.onPause()
        FirebaseRepository.isAppInForeground = false
    }

    private fun handleIncomingTabIntent(intent: Intent?) {
        val tabKey = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)
        if (!tabKey.isNullOrBlank()) {
            currentTab = AppTab.fromKey(tabKey)
            showSettings = false
        }
    }

    private fun toggleMonitoringService(enabled: Boolean) {
        prefs.update { it.copy(userServiceEnabled = enabled) }
        if (enabled) {
            PresenceService.start(this)
        } else {
            PresenceService.sendAction(this, PresenceService.ACTION_STOP_SERVICE)
        }
    }

    private fun refreshPermissionStates() {
        hasLocationPermission =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        hasCameraPermission =
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        isBatteryExempt = pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun requestInitialPermissionsIfNeeded() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.hasNotificationPermission(this)) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }
        if (needed.isNotEmpty()) {
            multiPermissionLauncher.launch(needed.toTypedArray())
        }
    }

    private fun requestLocationPermissions() {
        multiPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun requestAllCorePermissions() {
        val list = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list += Manifest.permission.POST_NOTIFICATIONS
        }
        multiPermissionLauncher.launch(list.toTypedArray())
    }

    private fun fetchAndUploadOwnLocationOnce() {
        if (!hasLocationPermission) return
        val client = LocationServices.getFusedLocationProviderClient(this)
        try {
            val cts = CancellationTokenSource()
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        FirebaseRepository.updateMyLocation(this, loc.latitude, loc.longitude, loc.accuracy)
                    } else {
                        client.lastLocation.addOnSuccessListener { last ->
                            if (last != null) {
                                FirebaseRepository.updateMyLocation(this, last.latitude, last.longitude, last.accuracy)
                            }
                        }
                    }
                }
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("BatteryLife")
    private fun requestBatteryExemption() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:$packageName")
            }
            runCatching { startActivity(intent) }
        }
    }
}

@Composable
private fun SedekatBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val t = SedekatTheme.tokens
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(t.surface)
    ) {
        HorizontalDivider(color = t.divider, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val icon = when (tab) {
                    AppTab.HOME -> SedekatIcons.HomePulse
                    AppTab.MAP -> SedekatIcons.MapPin
                    AppTab.CHAT -> SedekatIcons.ChatBubble
                    AppTab.MOMENTS -> SedekatIcons.CameraMoment
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) t.primarySoft else androidx.compose.ui.graphics.Color.Transparent)
                        .tactileClickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (selected) t.primary else t.textMuted,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = tab.label,
                        color = if (selected) t.onPrimarySoft else t.textMuted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
