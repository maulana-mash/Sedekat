package com.sedekat.app.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.sedekat.app.util.DeviceUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

object FirebaseRepository {

    private const val TAG = "FirebaseRepository"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val _connectionState = MutableStateFlow(ConnectionState.CONNECTING)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _serviceRunning = MutableStateFlow(false)
    val serviceRunning: StateFlow<Boolean> = _serviceRunning.asStateFlow()

    private val _myDevice = MutableStateFlow(DeviceStatus())
    val myDevice: StateFlow<DeviceStatus> = _myDevice.asStateFlow()

    private val _partnerDevice = MutableStateFlow(DeviceStatus())
    val partnerDevice: StateFlow<DeviceStatus> = _partnerDevice.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _moments = MutableStateFlow<List<MomentItem>>(emptyList())
    val moments: StateFlow<List<MomentItem>> = _moments.asStateFlow()

    private val _logs = MutableStateFlow<List<ActivityLog>>(emptyList())
    val logs: StateFlow<List<ActivityLog>> = _logs.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var activeRoom: String? = null
    private var activeRole: String? = null
    private var listeners = mutableListOf<ListenerRegistration>()

    interface IncomingEventHandler {
        fun onPartnerPresenceChanged(status: DeviceStatus)
        fun onLocationRequested(requestedAt: Long)
        fun onNewPartnerMessage(message: ChatMessage)
        fun onNewPartnerMoment(moment: MomentItem)
    }

    @Volatile
    var eventHandler: IncomingEventHandler? = null

    @Volatile
    var isAppInForeground: Boolean = false

    fun setServiceRunning(running: Boolean) {
        _serviceRunning.value = running
    }

    fun setOfflineState(isOnline: Boolean, context: Context) {
        if (!isOnline) {
            _connectionState.value = ConnectionState.OFFLINE
        } else {
            val cfg = AppPreferences.getInstance(context).config
            ensureBound(context, cfg, forceRestart = true)
        }
    }

    fun ensureBound(context: Context, config: AppConfig, forceRestart: Boolean = false) {
        if (!forceRestart && activeRoom == config.pairRoomCode && activeRole == config.deviceRole && listeners.isNotEmpty()) {
            return
        }
        activeRoom = config.pairRoomCode
        activeRole = config.deviceRole

        scope.launch {
            _connectionState.value = ConnectionState.CONNECTING
            _lastError.value = null
            try {
                if (auth.currentUser == null) {
                    auth.signInAnonymously().await()
                }
                attachListeners(config)
                syncBasicIdentity(context, config)
            } catch (e: Exception) {
                Log.e(TAG, "Auth/bind gagal", e)
                _connectionState.value = ConnectionState.ERROR
                _lastError.value = "Koneksi Firebase gagal: ${e.localizedMessage ?: "cek internet & Auth Anonymous"}"
            }
        }
    }

    private fun clearListeners() {
        listeners.forEach { runCatching { it.remove() } }
        listeners.clear()
    }

    private fun attachListeners(config: AppConfig) {
        clearListeners()
        val roomRef = db.collection("rooms").document(config.pairRoomCode)
        val myRole = config.deviceRole
        val partnerRole = config.otherRole

        var partnerInitialLoaded = false
        var lastPartnerEventTs = 0L
        var lastPartnerEventType = ""

        // 1. Partner Device listener
        listeners += roomRef.collection("devices").document(partnerRole)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "Partner listener error: ${err.message}")
                    _connectionState.value = ConnectionState.ERROR
                    _lastError.value = err.localizedMessage
                    return@addSnapshotListener
                }
                _connectionState.value = ConnectionState.CONNECTED
                _lastError.value = null
                val status = snap?.toDeviceStatus(partnerRole) ?: DeviceStatus(role = partnerRole)
                _partnerDevice.value = status

                if (!partnerInitialLoaded) {
                    partnerInitialLoaded = true
                    lastPartnerEventTs = status.lastSeenAt
                    lastPartnerEventType = status.lastEventType
                } else if (status.lastSeenAt > lastPartnerEventTs && status.lastEventType.isNotEmpty()) {
                    val isFresh = System.currentTimeMillis() - status.lastSeenAt < 120_000L
                    lastPartnerEventTs = status.lastSeenAt
                    lastPartnerEventType = status.lastEventType
                    if (isFresh) {
                        eventHandler?.onPartnerPresenceChanged(status)
                    }
                }
            }

        // 2. My Device listener (also catches locationRequestAt from partner!)
        var myInitialLoaded = false
        var lastHandledReq = 0L
        listeners += roomRef.collection("devices").document(myRole)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val status = snap?.toDeviceStatus(myRole) ?: DeviceStatus(role = myRole)
                _myDevice.value = status

                if (!myInitialLoaded) {
                    myInitialLoaded = true
                    lastHandledReq = status.locationRequestAt
                } else if (status.locationRequestAt > lastHandledReq) {
                    lastHandledReq = status.locationRequestAt
                    val isFresh = System.currentTimeMillis() - status.locationRequestAt < 120_000L
                    if (isFresh) {
                        eventHandler?.onLocationRequested(status.locationRequestAt)
                    }
                }
            }

        // 3. Messages listener (last 100 messages)
        var msgInitialLoaded = false
        val seenMsgIds = mutableSetOf<String>()
        listeners += roomRef.collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(100)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { doc ->
                    ChatMessage(
                        id = doc.id,
                        senderRole = doc.getString("senderRole") ?: "",
                        senderName = doc.getString("senderName") ?: "",
                        text = doc.getString("text") ?: "",
                        type = doc.getString("type") ?: ChatMessage.TYPE_TEXT,
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                _messages.value = list

                if (!msgInitialLoaded) {
                    msgInitialLoaded = true
                    list.forEach { seenMsgIds.add(it.id) }
                } else {
                    list.forEach { msg ->
                        if (seenMsgIds.add(msg.id) && msg.senderRole != myRole) {
                            val isFresh = System.currentTimeMillis() - msg.createdAt < 120_000L
                            if (isFresh) eventHandler?.onNewPartnerMessage(msg)
                        }
                    }
                }
            }

        // 4. Moments listener (last 40 1:1 photos)
        var momentInitialLoaded = false
        val seenMomentIds = mutableSetOf<String>()
        listeners += roomRef.collection("moments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { doc ->
                    MomentItem(
                        id = doc.id,
                        senderRole = doc.getString("senderRole") ?: "",
                        senderName = doc.getString("senderName") ?: "",
                        caption = doc.getString("caption") ?: "",
                        imageBase64 = doc.getString("imageBase64") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                _moments.value = list

                if (!momentInitialLoaded) {
                    momentInitialLoaded = true
                    list.forEach { seenMomentIds.add(it.id) }
                } else {
                    list.forEach { m ->
                        if (seenMomentIds.add(m.id) && m.senderRole != myRole) {
                            val isFresh = System.currentTimeMillis() - m.createdAt < 180_000L
                            if (isFresh) eventHandler?.onNewPartnerMoment(m)
                        }
                    }
                }
            }

        // 5. Activity Logs listener (last 20)
        listeners += roomRef.collection("logs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                _logs.value = snap.documents.map { doc ->
                    ActivityLog(
                        id = doc.id,
                        senderRole = doc.getString("senderRole") ?: "",
                        senderName = doc.getString("senderName") ?: "",
                        eventType = doc.getString("eventType") ?: "",
                        summary = doc.getString("summary") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
            }
    }

    private suspend fun ensureAuth(): Boolean {
        return try {
            if (auth.currentUser == null) {
                auth.signInAnonymously().await()
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Anonymous auth failed", e)
            _lastError.value = "Auth gagal: ${e.localizedMessage}"
            false
        }
    }

    private suspend fun syncBasicIdentity(context: Context, config: AppConfig) {
        val battery = DeviceUtils.getBatteryPercentage(context)
        val data = hashMapOf<String, Any>(
            "role" to config.deviceRole,
            "displayName" to config.myDisplayName,
            "batteryLevel" to battery
        )
        runCatching {
            db.collection("rooms").document(config.pairRoomCode)
                .collection("devices").document(config.deviceRole)
                .set(data, SetOptions.merge())
                .await()
        }
    }

    fun updateMyPresence(
        context: Context,
        eventType: String,
        isScreenOn: Boolean,
        summary: String,
        logEvent: Boolean = true,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val config = AppPreferences.getInstance(context).config
        scope.launch {
            if (!ensureAuth()) {
                onComplete?.invoke(false)
                return@launch
            }
            val now = System.currentTimeMillis()
            val battery = DeviceUtils.getBatteryPercentage(context)
            val data = hashMapOf<String, Any>(
                "role" to config.deviceRole,
                "displayName" to config.myDisplayName,
                "isScreenOn" to isScreenOn,
                "lastEventType" to eventType,
                "lastSeenAt" to now,
                "batteryLevel" to battery
            )
            try {
                val roomRef = db.collection("rooms").document(config.pairRoomCode)
                roomRef.collection("devices").document(config.deviceRole)
                    .set(data, SetOptions.merge())
                    .await()

                if (logEvent) {
                    val logData = hashMapOf<String, Any>(
                        "senderRole" to config.deviceRole,
                        "senderName" to config.myDisplayName,
                        "eventType" to eventType,
                        "summary" to summary,
                        "createdAt" to now
                    )
                    roomRef.collection("logs").document(UUID.randomUUID().toString())
                        .set(logData)
                }
                onComplete?.invoke(true)
            } catch (e: Exception) {
                Log.e(TAG, "updateMyPresence error", e)
                onComplete?.invoke(false)
            }
        }
    }

    fun updateMyLocation(
        context: Context,
        lat: Double,
        lng: Double,
        accuracy: Float,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val config = AppPreferences.getInstance(context).config
        scope.launch {
            if (!ensureAuth()) {
                onComplete?.invoke(false)
                return@launch
            }
            val now = System.currentTimeMillis()
            val battery = DeviceUtils.getBatteryPercentage(context)
            val data = hashMapOf<String, Any>(
                "role" to config.deviceRole,
                "displayName" to config.myDisplayName,
                "batteryLevel" to battery,
                "lat" to lat,
                "lng" to lng,
                "accuracy" to accuracy.toDouble(),
                "locationUpdatedAt" to now
            )
            try {
                db.collection("rooms").document(config.pairRoomCode)
                    .collection("devices").document(config.deviceRole)
                    .set(data, SetOptions.merge())
                    .await()
                onComplete?.invoke(true)
            } catch (e: Exception) {
                Log.e(TAG, "updateMyLocation error", e)
                onComplete?.invoke(false)
            }
        }
    }

    fun requestPartnerLocation(context: Context, onComplete: ((Boolean) -> Unit)? = null) {
        val config = AppPreferences.getInstance(context).config
        scope.launch {
            if (!ensureAuth()) {
                onComplete?.invoke(false)
                return@launch
            }
            val now = System.currentTimeMillis()
            try {
                db.collection("rooms").document(config.pairRoomCode)
                    .collection("devices").document(config.otherRole)
                    .set(mapOf("locationRequestAt" to now), SetOptions.merge())
                    .await()
                onComplete?.invoke(true)
            } catch (e: Exception) {
                Log.e(TAG, "requestPartnerLocation error", e)
                onComplete?.invoke(false)
            }
        }
    }

    fun sendQuickPing(context: Context, text: String, onComplete: ((Boolean) -> Unit)? = null) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            onComplete?.invoke(false)
            return
        }
        val config = AppPreferences.getInstance(context).config
        scope.launch {
            if (!ensureAuth()) {
                onComplete?.invoke(false)
                return@launch
            }
            val now = System.currentTimeMillis()
            val roomRef = db.collection("rooms").document(config.pairRoomCode)
            try {
                val msgData = hashMapOf<String, Any>(
                    "senderRole" to config.deviceRole,
                    "senderName" to config.myDisplayName,
                    "text" to cleanText,
                    "type" to ChatMessage.TYPE_PING,
                    "createdAt" to now
                )
                roomRef.collection("messages").document(UUID.randomUUID().toString())
                    .set(msgData)
                    .await()

                val logData = hashMapOf<String, Any>(
                    "senderRole" to config.deviceRole,
                    "senderName" to config.myDisplayName,
                    "eventType" to "PING",
                    "summary" to "Colek: $cleanText",
                    "createdAt" to now
                )
                roomRef.collection("logs").document(UUID.randomUUID().toString())
                    .set(logData)

                onComplete?.invoke(true)
            } catch (e: Exception) {
                Log.e(TAG, "sendQuickPing error", e)
                onComplete?.invoke(false)
            }
        }
    }

    fun sendChatMessage(context: Context, text: String, onComplete: ((Boolean) -> Unit)? = null) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            onComplete?.invoke(false)
            return
        }
        val config = AppPreferences.getInstance(context).config
        scope.launch {
            if (!ensureAuth()) {
                onComplete?.invoke(false)
                return@launch
            }
            val now = System.currentTimeMillis()
            try {
                val msgData = hashMapOf<String, Any>(
                    "senderRole" to config.deviceRole,
                    "senderName" to config.myDisplayName,
                    "text" to cleanText,
                    "type" to ChatMessage.TYPE_TEXT,
                    "createdAt" to now
                )
                db.collection("rooms").document(config.pairRoomCode)
                    .collection("messages").document(UUID.randomUUID().toString())
                    .set(msgData)
                    .await()
                onComplete?.invoke(true)
            } catch (e: Exception) {
                Log.e(TAG, "sendChatMessage error", e)
                onComplete?.invoke(false)
            }
        }
    }

    fun sendMoment(
        context: Context,
        caption: String,
        imageBase64: String,
        onComplete: ((Boolean, String?) -> Unit)? = null
    ) {
        val config = AppPreferences.getInstance(context).config
        scope.launch {
            if (!ensureAuth()) {
                onComplete?.invoke(false, "Gagal autentikasi Firebase")
                return@launch
            }
            val now = System.currentTimeMillis()
            val roomRef = db.collection("rooms").document(config.pairRoomCode)
            try {
                val momentData = hashMapOf<String, Any>(
                    "senderRole" to config.deviceRole,
                    "senderName" to config.myDisplayName,
                    "caption" to caption.trim().take(120),
                    "imageBase64" to imageBase64,
                    "createdAt" to now
                )
                roomRef.collection("moments").document(UUID.randomUUID().toString())
                    .set(momentData)
                    .await()

                val logData = hashMapOf<String, Any>(
                    "senderRole" to config.deviceRole,
                    "senderName" to config.myDisplayName,
                    "eventType" to "MOMENT",
                    "summary" to if (caption.isNotBlank()) "Momen: ${caption.trim().take(40)}" else "Mengirim foto momen",
                    "createdAt" to now
                )
                roomRef.collection("logs").document(UUID.randomUUID().toString())
                    .set(logData)

                onComplete?.invoke(true, null)
            } catch (e: Exception) {
                Log.e(TAG, "sendMoment error", e)
                onComplete?.invoke(false, e.localizedMessage ?: "Gagal mengirim momen")
            }
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toDeviceStatus(fallbackRole: String): DeviceStatus {
        return DeviceStatus(
            role = getString("role") ?: fallbackRole,
            displayName = getString("displayName") ?: "",
            isScreenOn = getBoolean("isScreenOn") ?: false,
            lastEventType = getString("lastEventType") ?: "",
            lastSeenAt = getLong("lastSeenAt") ?: 0L,
            batteryLevel = (getLong("batteryLevel") ?: -1L).toInt(),
            lat = getDouble("lat"),
            lng = getDouble("lng"),
            accuracy = (getDouble("accuracy") ?: 0.0).toFloat(),
            locationUpdatedAt = getLong("locationUpdatedAt") ?: 0L,
            locationRequestAt = getLong("locationRequestAt") ?: 0L
        )
    }
}
