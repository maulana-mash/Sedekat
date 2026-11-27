package com.sedekat.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sedekat.app.data.AppConfig
import com.sedekat.app.data.DeviceStatus
import com.sedekat.app.ui.components.SedekatIcons
import com.sedekat.app.ui.components.TactileButton
import com.sedekat.app.ui.theme.SedekatTheme
import com.sedekat.app.util.DeviceUtils
import kotlinx.coroutines.delay
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun MapScreen(
    config: AppConfig,
    myDevice: DeviceStatus,
    partnerDevice: DeviceStatus,
    hasLocationPermission: Boolean,
    onRequestLocationPermission: () -> Unit,
    onCheckLocationNow: () -> Unit
) {
    val context = LocalContext.current
    val t = SedekatTheme.tokens
    val partnerName = partnerDevice.displayName.ifBlank { config.defaultPartnerName }
    val primaryArgb = t.primary.toArgb()
    val liveArgb = t.statusLive.toArgb()

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var centeredOnce by remember { mutableStateOf(false) }
    var justRequested by remember { mutableStateOf(false) }

    LaunchedEffect(justRequested) {
        if (justRequested) {
            delay(2000L)
            justRequested = false
        }
    }

    val distanceText = remember(myDevice.lat, myDevice.lng, partnerDevice.lat, partnerDevice.lng) {
        if (myDevice.hasLocation && partnerDevice.hasLocation) {
            DeviceUtils.formatDistance(
                DeviceUtils.distanceMeters(
                    myDevice.lat!!, myDevice.lng!!,
                    partnerDevice.lat!!, partnerDevice.lng!!
                )
            )
        } else {
            null
        }
    }

    fun createPinDrawable(initial: String, colorArgb: Int): BitmapDrawable {
        val density = context.resources.displayMetrics.density
        val size = (44 * density).toInt()
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = size / 2f
        val cy = size / 2f
        val r = size * 0.42f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33000000 }
        canvas.drawCircle(cx, cy + 2f * density, r, shadowPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
        canvas.drawCircle(cx, cy, r, ringPaint)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorArgb }
        canvas.drawCircle(cx, cy, r - 3f * density, fillPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 15f * density
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(initial.take(1).uppercase(), cx, textY, textPaint)

        return BitmapDrawable(context.resources, bmp)
    }

    fun updateMapOverlays(map: MapView) {
        map.overlays.clear()
        val myPoint = if (myDevice.hasLocation) GeoPoint(myDevice.lat!!, myDevice.lng!!) else null
        val partnerPoint = if (partnerDevice.hasLocation) GeoPoint(partnerDevice.lat!!, partnerDevice.lng!!) else null

        if (myPoint != null && partnerPoint != null) {
            val line = Polyline().apply {
                addPoint(myPoint)
                addPoint(partnerPoint)
                outlinePaint.color = primaryArgb
                outlinePaint.alpha = 140
                outlinePaint.strokeWidth = 6f
            }
            map.overlays.add(line)
        }

        if (myPoint != null) {
            val myMarker = Marker(map).apply {
                position = myPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = config.myDisplayName
                snippet = DeviceUtils.formatRelativeTime(myDevice.locationUpdatedAt)
                icon = createPinDrawable(config.myDisplayName, liveArgb)
            }
            map.overlays.add(myMarker)
        }

        if (partnerPoint != null) {
            val partnerMarker = Marker(map).apply {
                position = partnerPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = partnerName
                snippet = DeviceUtils.formatRelativeTime(partnerDevice.locationUpdatedAt)
                icon = createPinDrawable(partnerName, primaryArgb)
            }
            map.overlays.add(partnerMarker)
        }

        if (!centeredOnce) {
            val target = partnerPoint ?: myPoint
            if (target != null) {
                map.controller.setZoom(15.5)
                map.controller.setCenter(target)
                centeredOnce = true
            }
        }
        map.invalidate()
    }

    LaunchedEffect(myDevice, partnerDevice, mapViewRef) {
        mapViewRef?.let { updateMapOverlays(it) }
    }

    DisposableEffect(Unit) {
        onDispose {
            mapViewRef?.onPause()
            mapViewRef?.onDetach()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.background)
    ) {
        // Official OpenStreetMap MAPNIK (100% Free, Zero API Key Required)
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    tileProvider.clearTileCache()
                    setTileSource(TileSourceFactory.MAPNIK)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    setMultiTouchControls(true)
                    controller.setZoom(13.5)
                    controller.setCenter(GeoPoint(-6.2088, 106.8456))
                    onResume()
                    mapViewRef = this
                    updateMapOverlays(this)
                }
            }
        )

        // Clean Bottom Floating Sheet
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(t.surface)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = partnerName,
                        color = t.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val updated = if (partnerDevice.locationUpdatedAt > 0L) {
                        "Diperbarui ${DeviceUtils.formatRelativeTime(partnerDevice.locationUpdatedAt)}"
                    } else {
                        "Menunggu koordinat lokasi"
                    }
                    Text(
                        text = updated,
                        color = t.textSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                if (distanceText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(t.primarySoft)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = distanceText,
                            color = t.onPrimarySoft,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileButton(
                    text = if (!hasLocationPermission) "Izinkan Lokasi" else if (justRequested) "Memperbarui..." else "Cek Lokasi",
                    icon = SedekatIcons.Refresh,
                    modifier = Modifier.weight(1f),
                    height = 46.dp,
                    cornerRadius = 12.dp,
                    onClick = {
                        if (!hasLocationPermission) {
                            onRequestLocationPermission()
                        } else {
                            justRequested = true
                            onCheckLocationNow()
                            val target = when {
                                partnerDevice.hasLocation -> GeoPoint(partnerDevice.lat!!, partnerDevice.lng!!)
                                myDevice.hasLocation -> GeoPoint(myDevice.lat!!, myDevice.lng!!)
                                else -> null
                            }
                            target?.let { mapViewRef?.controller?.animateTo(it, 16.0, 450L) }
                        }
                    }
                )

                TactileButton(
                    text = "Google Maps",
                    icon = SedekatIcons.CompassRoute,
                    containerColor = t.surfaceSoft,
                    contentColor = t.textPrimary,
                    enabled = partnerDevice.hasLocation,
                    modifier = Modifier.weight(1f),
                    height = 46.dp,
                    cornerRadius = 12.dp,
                    onClick = {
                        if (partnerDevice.hasLocation) {
                            val uri = Uri.parse(
                                "geo:${partnerDevice.lat},${partnerDevice.lng}?q=${partnerDevice.lat},${partnerDevice.lng}(${Uri.encode(partnerName)})"
                            )
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            runCatching { context.startActivity(intent) }.onFailure {
                                val webUri = Uri.parse("https://maps.google.com/?q=${partnerDevice.lat},${partnerDevice.lng}")
                                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                            }
                        }
                    }
                )
            }
        }
    }
}
