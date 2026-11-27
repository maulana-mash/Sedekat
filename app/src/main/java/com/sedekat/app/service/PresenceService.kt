package com.sedekat.app.service

import android.Manifest
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sedekat.app.data.AppPreferences
import com.sedekat.app.data.AppTab
import com.sedekat.app.data.ChatMessage
import com.sedekat.app.data.ConnectionState
import com.sedekat.app.data.DeviceStatus
import com.sedekat.app.data.FirebaseRepository
import com.sedekat.app.data.MomentItem
import com.sedekat.app.util.DeviceUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PresenceService : Service(), FirebaseRepository.IncomingEventHandler {

    private lateinit var prefs: AppPreferences
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var screenReceiver: ScreenReceiver? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var locationCallback: LocationCallback? = null

    private var lastUploadedLocation: Location? = null
    private var lastLocationUploadTs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        prefs = AppPreferences.getInstance(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        NotificationHelper.createNotificationChannels(this)
        startInForeground()

        FirebaseRepository.setServiceRunning(true)
        FirebaseRepository.eventHandler = this
        FirebaseRepository.ensureBound(this, prefs.config, forceRestart = true)

        registerScreenReceiver()
        registerNetworkMonitor()
        startHybridLocationUpdates()
        observeConnectionForNotification()
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun startInForeground() {
        val cfg = prefs.config
        val notification = NotificationHelper.buildForegroundNotification(
            context = this,
            title = "Sedekat Aktif",
            subtitle = "Ruang ${cfg.pairRoomCode} · Menyambungkan..."
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val type = if (hasLocationPermission()) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC or ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
            startForeground(NotificationHelper.FOREGROUND_NOTIFICATION_ID, notification, type)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NotificationHelper.FOREGROUND_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NotificationHelper.FOREGROUND_NOTIFICATION_ID, notification)
        }
    }

    private fun observeConnectionForNotification() {
        serviceScope.launch {
            FirebaseRepository.connectionState.collectLatest { state ->
                val cfg = prefs.config
                val stateLabel = when (state) {
                    ConnectionState.CONNECTED -> "Terhubung real-time"
                    ConnectionState.CONNECTING -> "Menyambungkan..."
                    ConnectionState.OFFLINE -> "Offline · Menunggu jaringan"
                    ConnectionState.ERROR -> "Gangguan koneksi"
                }
                val notif = NotificationHelper.buildForegroundNotification(
                    context = this@PresenceService,
                    title = "Sedekat · $stateLabel",
                    subtitle = "${cfg.myDisplayName} · Ruang ${cfg.pairRoomCode}"
                )
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NotificationHelper.FOREGROUND_NOTIFICATION_ID, notif)
            }
        }
    }

    private fun registerScreenReceiver() {
        if (screenReceiver != null) return
        screenReceiver = ScreenReceiver()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(screenReceiver, filter)
        }
    }

    private fun registerNetworkMonitor() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                Log.d(TAG, "Jaringan tersedia kembali -> rebind Firebase")
                FirebaseRepository.setOfflineState(true, this@PresenceService)
            }

            override fun onLost(network: Network) {
                Log.d(TAG, "Jaringan terputus")
                FirebaseRepository.setOfflineState(false, this@PresenceService)
            }
        }
        runCatching { cm.registerNetworkCallback(request, networkCallback!!) }
    }

    /**
     * Hybrid GPS Tracking:
     * 1) Automatic update when displaced >= 50 meters
     * 2) Automatic periodic update every 10 minutes
     * 3) Immediate high-accuracy refresh on demand
     */
    private fun startHybridLocationUpdates() {
        if (!hasLocationPermission()) {
            Log.d(TAG, "Izin lokasi belum diberikan, GPS hybrid ditunda.")
            return
        }
        stopLocationUpdates()

        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, INTERVAL_10_MIN_MS)
            .setMinUpdateIntervalMillis(MIN_INTERVAL_MS)
            .setMinUpdateDistanceMeters(MIN_DISTANCE_METERS)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                maybeUploadLocation(loc, force = false)
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(request, locationCallback!!, Looper.getMainLooper())
            fetchSingleLocationNow()
        } catch (se: SecurityException) {
            Log.w(TAG, "SecurityException saat memulai lokasi", se)
        }
    }

    private fun fetchSingleLocationNow() {
        if (!hasLocationPermission()) return
        try {
            val tokenSource = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        maybeUploadLocation(loc, force = true)
                    } else {
                        fusedLocationClient.lastLocation.addOnSuccessListener { fallback ->
                            if (fallback != null) maybeUploadLocation(fallback, force = true)
                        }
                    }
                }
        } catch (se: SecurityException) {
            Log.w(TAG, "SecurityException saat getCurrentLocation", se)
        }
    }

    private fun maybeUploadLocation(loc: Location, force: Boolean) {
        val now = System.currentTimeMillis()
        val prev = lastUploadedLocation
        val movedEnough = prev == null || prev.distanceTo(loc) >= MIN_DISTANCE_METERS
        val elapsedEnough = now - lastLocationUploadTs >= INTERVAL_10_MIN_MS

        if (force || movedEnough || elapsedEnough) {
            lastUploadedLocation = loc
            lastLocationUploadTs = now
            FirebaseRepository.updateMyLocation(
                context = this,
                lat = loc.latitude,
                lng = loc.longitude,
                accuracy = loc.accuracy
            )
            Log.d(TAG, "Lokasi dikirim: ${loc.latitude}, ${loc.longitude} (acc=${loc.accuracy}m, force=$force)")
        }
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { runCatching { fusedLocationClient.removeLocationUpdates(it) } }
        locationCallback = null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_REBIND_CONFIG -> {
                FirebaseRepository.ensureBound(this, prefs.config, forceRestart = true)
                startHybridLocationUpdates()
            }

            ACTION_REFRESH_LOCATION -> {
                fetchSingleLocationNow()
            }

            ACTION_STOP_SERVICE -> {
                prefs.update { it.copy(userServiceEnabled = false) }
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        return START_STICKY
    }

    // --- IncomingEventHandler ---

    override fun onPartnerPresenceChanged(status: DeviceStatus) {
        if (FirebaseRepository.isAppInForeground) return
        val cfg = prefs.config
        if (DeviceUtils.isInQuietHours(cfg)) return

        val partnerName = status.displayName.ifBlank { cfg.defaultPartnerName }
        when (status.lastEventType) {
            "UNLOCK" -> NotificationHelper.showPresenceAlert(
                context = this,
                title = "$partnerName sedang aktif",
                message = "Membuka layar pada ${DeviceUtils.formatClock(status.lastSeenAt)}"
            )

            "SCREEN_ON" -> NotificationHelper.showPresenceAlert(
                context = this,
                title = "$partnerName menyalakan layar",
                message = "Layar menyala pada ${DeviceUtils.formatClock(status.lastSeenAt)}"
            )
        }
    }

    override fun onLocationRequested(requestedAt: Long) {
        if (requestedAt <= prefs.lastHandledLocationReq) return
        prefs.lastHandledLocationReq = requestedAt
        Log.i(TAG, "Pasangan meminta lokasi terbaru -> menarik GPS instan")
        fetchSingleLocationNow()
    }

    override fun onNewPartnerMessage(message: ChatMessage) {
        if (FirebaseRepository.isAppInForeground) return
        val cfg = prefs.config
        if (DeviceUtils.isInQuietHours(cfg)) return

        val sender = message.senderName.ifBlank { cfg.defaultPartnerName }
        if (message.type == ChatMessage.TYPE_PING) {
            NotificationHelper.showPresenceAlert(
                context = this,
                title = "Colek dari $sender",
                message = message.text
            )
        } else {
            NotificationHelper.showSocialAlert(
                context = this,
                title = sender,
                message = message.text,
                targetTab = AppTab.CHAT
            )
        }
    }

    override fun onNewPartnerMoment(moment: MomentItem) {
        if (FirebaseRepository.isAppInForeground) return
        val cfg = prefs.config
        if (DeviceUtils.isInQuietHours(cfg)) return

        val sender = moment.senderName.ifBlank { cfg.defaultPartnerName }
        val body = moment.caption.ifBlank { "Mengirim foto momen baru" }
        NotificationHelper.showSocialAlert(
            context = this,
            title = "Momen baru dari $sender",
            message = body,
            targetTab = AppTab.MOMENTS
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        screenReceiver?.let { runCatching { unregisterReceiver(it) } }
        screenReceiver = null

        networkCallback?.let {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            runCatching { cm.unregisterNetworkCallback(it) }
        }
        networkCallback = null

        stopLocationUpdates()
        if (FirebaseRepository.eventHandler === this) {
            FirebaseRepository.eventHandler = null
        }
        FirebaseRepository.setServiceRunning(false)
        serviceScope.cancel()
        // Notice: NEVER clear prefs.config.userServiceEnabled here so BootReceiver stays accurate!
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "PresenceService"
        private const val INTERVAL_10_MIN_MS = 10 * 60 * 1000L
        private const val MIN_INTERVAL_MS = 60 * 1000L
        private const val MIN_DISTANCE_METERS = 50f

        const val ACTION_REBIND_CONFIG = "com.sedekat.app.REBIND_CONFIG"
        const val ACTION_REFRESH_LOCATION = "com.sedekat.app.REFRESH_LOCATION"
        const val ACTION_STOP_SERVICE = "com.sedekat.app.STOP_SERVICE"

        fun start(context: Context) {
            val intent = Intent(context, PresenceService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun sendAction(context: Context, action: String) {
            val intent = Intent(context, PresenceService::class.java).apply { this.action = action }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
