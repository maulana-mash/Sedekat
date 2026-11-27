package com.sedekat.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sedekat.app.data.MomentItem
import com.sedekat.app.ui.components.SedekatIcons
import com.sedekat.app.ui.components.TactileButton
import com.sedekat.app.ui.components.tactileClickable
import com.sedekat.app.ui.theme.SedekatTheme
import com.sedekat.app.util.DeviceUtils
import com.sedekat.app.util.ImageUtils
import java.nio.ByteBuffer

@Composable
fun MomentsScreen(
    moments: List<MomentItem>,
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit,
    onSendMoment: (caption: String, imageBase64: String, onDone: (Boolean, String?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val t = SedekatTheme.tokens

    var showCamera by remember { mutableStateOf(false) }
    var selectedMoment by remember { mutableStateOf<MomentItem?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.background)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(t.surface)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Momen",
                        color = t.textPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                    TactileButton(
                        text = "Ambil Foto",
                        icon = SedekatIcons.CameraMoment,
                        height = 44.dp,
                        cornerRadius = 12.dp,
                        onClick = {
                            if (hasCameraPermission) {
                                showCamera = true
                            } else {
                                onRequestCameraPermission()
                            }
                        }
                    )
                }
            }

            if (moments.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(t.surface)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(t.primarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = SedekatIcons.CameraMoment,
                                contentDescription = null,
                                tint = t.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "Belum Ada Momen",
                            color = t.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            } else {
                items(moments, key = { it.id }) { item ->
                    val bmp = remember(item.id) {
                        ImageUtils.decodeBase64Cached(item.id, item.imageBase64)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(t.surface)
                            .tactileClickable { selectedMoment = item }
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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
                                    contentDescription = item.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.caption.ifBlank { item.senderName.ifBlank { "Momen" } },
                                color = t.textPrimary,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.senderName} · ${DeviceUtils.formatRelativeTime(item.createdAt)}",
                                color = t.textMuted,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (showCamera) {
            InstantCameraDialog(
                onDismiss = { showCamera = false },
                onSend = { caption, base64, onDone ->
                    onSendMoment(caption, base64) { ok, err ->
                        onDone(ok, err)
                        if (ok) showCamera = false
                    }
                }
            )
        }

        selectedMoment?.let { moment ->
            MomentViewerDialog(
                moment = moment,
                onDismiss = { selectedMoment = null },
                onSaveToGallery = { bmp ->
                    ImageUtils.saveBitmapToGallery(
                        context = context,
                        bitmap = bmp,
                        label = moment.caption.ifBlank { "Sedekat" }
                    )
                }
            )
        }
    }
}

@Composable
private fun InstantCameraDialog(
    onDismiss: () -> Unit,
    onSend: (caption: String, base64: String, onDone: (Boolean, String?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val t = SedekatTheme.tokens

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var capturedBase64 by remember { mutableStateOf<String?>(null) }
    var caption by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF100E0D))
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .tactileClickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = SedekatIcons.CloseX,
                        contentDescription = "Tutup",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Kamera",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                if (capturedBitmap == null) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .tactileClickable {
                                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                    CameraSelector.LENS_FACING_FRONT
                                } else {
                                    CameraSelector.LENS_FACING_BACK
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SedekatIcons.SwitchCamera,
                            contentDescription = "Ganti Kamera",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(42.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF1E1B18)),
                contentAlignment = Alignment.Center
            ) {
                val previewBmp = capturedBitmap
                if (previewBmp != null) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "Pratinjau",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CameraSquarePreview(
                        lensFacing = lensFacing,
                        lifecycleOwner = lifecycleOwner,
                        onImageCaptureReady = { imageCapture = it }
                    )
                }

                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = t.primary)
                    }
                }
            }

            if (capturedBitmap == null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .border(3.dp, Color.White, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .tactileClickable(enabled = !isProcessing) {
                                val cap = imageCapture ?: return@tactileClickable
                                isProcessing = true
                                cap.takePicture(
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            try {
                                                val rawBmp = imageProxyToBitmap(image)
                                                val rotation = image.imageInfo.rotationDegrees
                                                val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT
                                                val (sqBmp, b64) = ImageUtils.processSquareMoment(
                                                    source = rawBmp,
                                                    rotationDegrees = rotation,
                                                    mirrorHorizontal = isFront
                                                )
                                                capturedBitmap = sqBmp
                                                capturedBase64 = b64
                                            } catch (e: Exception) {
                                                Log.e("InstantCamera", "Gagal proses foto", e)
                                            } finally {
                                                image.close()
                                                isProcessing = false
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            isProcessing = false
                                        }
                                    }
                                )
                            }
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { if (it.length <= 120) caption = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Tulis keterangan...",
                                color = Color.White.copy(alpha = 0.55f)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = t.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                            focusedContainerColor = Color.White.copy(alpha = 0.1f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TactileButton(
                            text = "Ulangi",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White,
                            modifier = Modifier.weight(1f),
                            enabled = !isProcessing,
                            onClick = {
                                capturedBitmap = null
                                capturedBase64 = null
                                caption = ""
                            }
                        )
                        TactileButton(
                            text = if (isProcessing) "Mengirim..." else "Kirim",
                            icon = SedekatIcons.SendArrow,
                            modifier = Modifier.weight(1f),
                            enabled = !isProcessing && capturedBase64 != null,
                            onClick = {
                                val b64 = capturedBase64 ?: return@TactileButton
                                isProcessing = true
                                onSend(caption, b64) { _, _ ->
                                    isProcessing = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraSquarePreview(
    lensFacing: Int,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onImageCaptureReady: (ImageCapture) -> Unit
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lensFacing) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var providerRef: ProcessCameraProvider? = null

        future.addListener({
            runCatching {
                val provider = future.get()
                providerRef = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                onImageCaptureReady(capture)
            }.onFailure {
                Log.e("CameraPreview", "Gagal bind CameraX", it)
            }
        }, executor)

        onDispose {
            runCatching { providerRef?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun MomentViewerDialog(
    moment: MomentItem,
    onDismiss: () -> Unit,
    onSaveToGallery: (Bitmap) -> Boolean
) {
    val t = SedekatTheme.tokens
    val bmp = remember(moment.id) { ImageUtils.decodeBase64Cached(moment.id, moment.imageBase64) }
    var savedOnce by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(t.surface)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.padding(start = 4.dp)) {
                        Text(
                            text = moment.senderName.ifBlank { "Momen" },
                            color = t.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = DeviceUtils.formatRelativeTime(moment.createdAt),
                            color = t.textMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(t.surfaceSoft)
                            .tactileClickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SedekatIcons.CloseX,
                            contentDescription = "Tutup",
                            tint = t.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.surfaceSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = moment.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                if (moment.caption.isNotBlank()) {
                    Text(
                        text = moment.caption,
                        color = t.textPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                TactileButton(
                    text = if (savedOnce) "Tersimpan di Galeri" else "Simpan ke Galeri",
                    icon = if (savedOnce) SedekatIcons.Check else SedekatIcons.Download,
                    containerColor = if (savedOnce) t.statusLiveSoft else t.primary,
                    contentColor = if (savedOnce) t.statusLive else t.onPrimary,
                    enabled = bmp != null && !savedOnce,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (bmp != null && onSaveToGallery(bmp)) {
                            savedOnce = true
                        }
                    }
                )
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val buffer: ByteBuffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}
