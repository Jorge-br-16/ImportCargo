package pe.aimportcargo.app.feature.courier

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalGetImage::class)
@Composable
fun BarcodeScannerDialog(
    onDismiss: () -> Unit,
    onBarcodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val hasDetected = remember { AtomicBoolean(false) }

    var torchEnabled by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
            imageAnalysisBackpressureStrategy = ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val inputImage = InputImage.fromFilePath(context, uri)
                barcodeScanner.process(inputImage)
                    .addOnSuccessListener { barcodes ->
                        val detected = barcodes
                            .mapNotNull { it.rawValue ?: it.displayValue }
                            .map { it.trim() }
                            .firstOrNull { it.isNotBlank() }
                        if (detected != null) {
                            if (hasDetected.compareAndSet(false, true)) {
                                onBarcodeScanned(detected)
                            }
                        } else {
                            Toast.makeText(
                                context,
                                "No se detectó ningún código de barras o QR en la imagen.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            "No se pudo analizar la imagen seleccionada.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Error al abrir la imagen seleccionada.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    DisposableEffect(lifecycleOwner, cameraController) {
        try {
            cameraController.setImageAnalysisAnalyzer(analysisExecutor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null && !hasDetected.get()) {
                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )
                    barcodeScanner.process(inputImage)
                        .addOnSuccessListener { barcodes ->
                            val detected = barcodes
                                .mapNotNull { it.rawValue ?: it.displayValue }
                                .map { it.trim() }
                                .firstOrNull { it.isNotBlank() }
                            if (detected != null && hasDetected.compareAndSet(false, true)) {
                                mainExecutor.execute {
                                    onBarcodeScanned(detected)
                                }
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                } else {
                    imageProxy.close()
                }
            }
            cameraController.bindToLifecycle(lifecycleOwner)
        } catch (e: Exception) {
            cameraError = "No se pudo abrir la cámara en este dispositivo (${e.localizedMessage ?: "error de cámara"})."
        }

        onDispose {
            try {
                cameraController.clearImageAnalysisAnalyzer()
                cameraController.unbind()
            } catch (_: Exception) { }
            try {
                barcodeScanner.close()
            } catch (_: Exception) { }
            analysisExecutor.shutdown()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxSize(0.84f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Escáner de Código de Barras",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Apunta al código de barras o QR de la guía",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val nextState = !torchEnabled
                                torchEnabled = nextState
                                try {
                                    cameraController.enableTorch(nextState)
                                } catch (_: Exception) { }
                            },
                            modifier = Modifier.testTag("scanner_torch_button")
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = if (torchEnabled) "Apagar linterna" else "Encender linterna",
                                tint = if (torchEnabled) Color(0xFFFACC15) else Color.White
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("scanner_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar escáner",
                                tint = Color.White
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.Black, RoundedCornerShape(14.dp))
                ) {
                    if (cameraError != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = cameraError ?: "No se pudo iniciar la cámara.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Leer desde imagen")
                            }
                        }
                    } else {
                        AndroidView(
                            factory = { ctx ->
                                PreviewView(ctx).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    controller = cameraController
                                }
                            },
                            update = { previewView ->
                                if (previewView.controller !== cameraController) {
                                    previewView.controller = cameraController
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Visor de escaneo con marco iluminado y línea láser animada
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        ) {
                            drawRect(Color.Black.copy(alpha = 0.45f))

                            val boxWidth = size.width * 0.78f
                            val boxHeight = (size.height * 0.34f).coerceAtLeast(160f)
                            val left = (size.width - boxWidth) / 2f
                            val top = (size.height - boxHeight) / 2f
                            val right = left + boxWidth
                            val bottom = top + boxHeight

                            drawRoundRect(
                                color = Color.Transparent,
                                topLeft = Offset(left, top),
                                size = Size(boxWidth, boxHeight),
                                cornerRadius = CornerRadius(24f, 24f),
                                blendMode = BlendMode.Clear
                            )

                            drawRoundRect(
                                color = Color(0xFF60A5FA).copy(alpha = 0.6f),
                                topLeft = Offset(left, top),
                                size = Size(boxWidth, boxHeight),
                                cornerRadius = CornerRadius(24f, 24f),
                                style = Stroke(width = 3f)
                            )

                            val cornerLen = 42f
                            val cornerStroke = 8f
                            val cornerColor = Color(0xFF38BDF8)

                            // Esquina superior izquierda
                            drawLine(cornerColor, Offset(left, top + cornerLen), Offset(left, top), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            drawLine(cornerColor, Offset(left, top), Offset(left + cornerLen, top), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            // Esquina superior derecha
                            drawLine(cornerColor, Offset(right - cornerLen, top), Offset(right, top), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            drawLine(cornerColor, Offset(right, top), Offset(right, top + cornerLen), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            // Esquina inferior izquierda
                            drawLine(cornerColor, Offset(left, bottom - cornerLen), Offset(left, bottom), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            drawLine(cornerColor, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            // Esquina inferior derecha
                            drawLine(cornerColor, Offset(right - cornerLen, bottom), Offset(right, bottom), strokeWidth = cornerStroke, cap = StrokeCap.Round)
                            drawLine(cornerColor, Offset(right, bottom), Offset(right, bottom - cornerLen), strokeWidth = cornerStroke, cap = StrokeCap.Round)

                            // Línea de escaneo animada
                            val lineY = top + (boxHeight * scanLineFraction)
                            drawLine(
                                color = Color(0xFFEF4444),
                                start = Offset(left + 16f, lineY),
                                end = Offset(right - 16f, lineY),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scanner_gallery_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Imagen", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scanner_cancel_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
