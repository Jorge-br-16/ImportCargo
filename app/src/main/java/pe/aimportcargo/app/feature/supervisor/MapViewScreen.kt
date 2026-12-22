package pe.aimportcargo.app.feature.supervisor

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.viewinterop.AndroidView
import pe.aimportcargo.app.core.location.PeruGeocoderHelper

fun cleanGeocodeAddress(raw: String): String {
    val cleaned = raw
        .replace("Almacén Central", "")
        .replace("Punto A (Origen Detectado del Repartidor):", "")
        .replace("Punto A", "")
        .replace("Punto B", "")
        .replace("(", "")
        .replace(")", "")
        .trim()
    return if (cleaned.isBlank()) "Lima, Peru" else "$cleaned, Peru"
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapViewScreen(
    trackingCode: String,
    clientName: String,
    address: String,
    district: String,
    status: String,
    originAddress: String = "Almacén Central (Av. Argentina 1450, Lima)",
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val displayPuntoA = originAddress.ifBlank { "Almacén Central (Av. Argentina 1450, Lima)" }
    val displayPuntoB = "$address, $district"

    var pointA by remember {
        mutableStateOf(PeruGeocoderHelper.fallbackPeruCoordinate(displayPuntoA, "Lima", "Lima", "origin_$trackingCode"))
    }
    var pointB by remember {
        mutableStateOf(PeruGeocoderHelper.fallbackPeruCoordinate(address, district, "", trackingCode))
    }

    LaunchedEffect(displayPuntoA, address, district, trackingCode) {
        pointA = PeruGeocoderHelper.resolveCoordinate(context, displayPuntoA, "Lima", "Lima", "origin_$trackingCode")
        pointB = PeruGeocoderHelper.resolveCoordinate(context, address, district, "", trackingCode)
    }

    val htmlLeafletMap = remember(pointA, pointB, displayPuntoA, displayPuntoB) {
        PeruGeocoderHelper.buildLeafletRouteHtml(
            originLabel = displayPuntoA,
            originPoint = pointA,
            destLabel = displayPuntoB,
            destPoint = pointB
        )
    }

    val statusColor = when (status) {
        "Entregado" -> Color(0xFF2E7D32)
        "En Ruta" -> Color(0xFF0288D1)
        else -> Color(0xFFEF6C00)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0B57D0),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text("Ruta de Entrega (Punto A ➔ Punto B)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Guía: $trackingCode · A Import Cargo", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver al panel")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF0F4F9))
        ) {
            // TARJETA DETALLADA DE LA RUTA DE PUNTO A A PUNTO B
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trackingCode, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (status == "Entregado") Icons.Default.CheckCircle else Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = status,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // PUNTO A: ORIGEN DETECTADO DEL REPARTIDOR O ALMACÉN
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color(0xFF0B57D0), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Punto A (Origen Detectado del Repartidor):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(displayPuntoA, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B57D0))
                        }
                    }

                    // PUNTO B: DESTINO DEL CLIENTE
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color(0xFFD32F2F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("B", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Punto B (Destino del Cliente): $clientName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("$address ($district)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // VISOR DE MAPA INTEGRADO DENTRO DE LA APLICACIÓN
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = android.view.ViewGroup.LayoutParams(
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.parseColor("#E8EEF5"))
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                allowFileAccess = true
                                allowContentAccess = true
                                setSupportZoom(true)
                                builtInZoomControls = true
                                displayZoomControls = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                            }
                            tag = htmlLeafletMap
                            loadDataWithBaseURL("https://pe.aimportcargo.app/", htmlLeafletMap, "text/html", "utf-8", null)
                        }
                    },
                    update = { webView ->
                        if (webView.tag != htmlLeafletMap) {
                            webView.tag = htmlLeafletMap
                            webView.loadDataWithBaseURL("https://pe.aimportcargo.app/", htmlLeafletMap, "text/html", "utf-8", null)
                        }
                    }
                )
            }
        }
    }
}
