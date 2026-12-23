package pe.aimportcargo.app.feature.supervisor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import pe.aimportcargo.app.core.notification.AppNotificationHelper
import pe.aimportcargo.app.feature.courier.Delivery
import pe.aimportcargo.app.feature.courier.currentDateString
import pe.aimportcargo.app.feature.courier.extractDocumentUploadDate
import pe.aimportcargo.app.feature.courier.formatBlockWithoutHours

val AdminPrimaryBlue = Color(0xFF0B57D0)
val AdminLightBg = Color(0xFFF0F4F9)

data class UserProfile(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: String = "REPARTIDOR",
    val activo: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupervisorHomeScreen(
    onLogout: () -> Unit,
    onOpenMap: (tracking: String, client: String, address: String, district: String, status: String, originAddress: String) -> Unit = { _, _, _, _, _, _ -> }
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val adminEmail = currentUser?.email ?: "supervisor@aimportcargo.pe"

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Inicio (Dashboard), 1 = Datas Excel, 2 = Entregas, 3 = Repartidores, 4 = CRM Operativo
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegionFilter by remember { mutableStateOf("Todas") }
    var selectedBlockFilter by remember { mutableStateOf("Todos") } // Todos, Bloque 1, Bloque 2, Bloque 3

    val regionsList = listOf("Todas", "Amazonas", "San Martín", "Cajamarca", "Lambayeque", "Huánuco", "Pucallpa (Ucayali)")
    var comboExpanded by remember { mutableStateOf(false) }

    val allDeliveries = remember { mutableStateListOf<Delivery>() }
    val storedCampaigns = remember { mutableStateListOf<ExcelCampaign>() }
    var selectedCampaignForOrders by remember { mutableStateOf<ExcelCampaign?>(null) }
    var selectedCampaignForStats by remember { mutableStateOf<ExcelCampaign?>(null) }
    var selectedCampaignForBarcodes by remember { mutableStateOf<ExcelCampaign?>(null) }
    val registeredUsers = remember { mutableStateListOf<UserProfile>() }
    val notifiedDeliveryIds = remember { mutableSetOf<String>() }
    var isInitialLoad by remember { mutableStateOf(true) }

    // SOLICITUD NATIVA DE PERMISO DE NOTIFICACIONES PARA ANDROID 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Escuchador Firestore en tiempo real con notificaciones al celular
    LaunchedEffect(Unit) {
        try {
            val db = FirebaseFirestore.getInstance()

            db.collection("campanas_excel").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    storedCampaigns.clear()
                    for (doc in snapshot.documents) {
                        val ts = doc.getTimestamp("timestamp")
                        val fechaMillis = doc.getLong("fechaMillis") ?: ts?.toDate()?.time ?: 0L
                        val fechaCreacion = doc.getString("fechaCreacion")?.takeIf { it.isNotBlank() } ?: currentDateString()
                        storedCampaigns.add(
                            ExcelCampaign(
                                id = doc.id,
                                numericId = doc.getString("numericId") ?: doc.id.takeLast(3),
                                nombreCampana = doc.getString("nombreCampana") ?: doc.id,
                                proveedor = doc.getString("proveedor") ?: "LEONISA PERU",
                                rucProveedor = doc.getString("rucProveedor") ?: "",
                                fechaCreacion = fechaCreacion,
                                fechaMillis = fechaMillis,
                                isVirtual = false
                            )
                        )
                    }
                }
            }

            db.collection("entregas").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val previousStatuses = allDeliveries.associate { it.id to it.status }
                    allDeliveries.clear()
                    for (doc in snapshot.documents) {
                        val status = doc.getString("status") ?: "Pendiente"
                        val tracking = doc.getString("trackingCode") ?: doc.id
                        val client = doc.getString("clientName") ?: ""
                        val deliveryId = doc.id
                        val ts = doc.getTimestamp("fechaImportacion") ?: doc.getTimestamp("fechaCreacion")

                        val delivery = Delivery(
                            id = deliveryId,
                            trackingCode = tracking,
                            clientName = client,
                            phone = doc.getString("phone") ?: "",
                            address = doc.getString("address") ?: "",
                            district = doc.getString("district") ?: "",
                            region = doc.getString("region") ?: "San Martín",
                            originAddress = doc.getString("originAddress") ?: "Almacén Central (Av. Argentina 1450, Lima)",
                            block = formatBlockWithoutHours(doc.getString("block") ?: "Bloque 1 (Mañana)"),
                            status = status,
                            photoUrl = doc.getString("photoUrl") ?: "",
                            notes = doc.getString("notes") ?: "",
                            courierUid = doc.getString("courierUid") ?: "",
                            tipoOperacion = doc.getString("tipoOperacion") ?: "Entrega Estándar",
                            dniCliente = doc.getString("dniCliente") ?: "",
                            codigoPrenda = doc.getString("codigoPrenda") ?: "",
                            tipoPrenda = doc.getString("tipoPrenda") ?: "",
                            uploadDate = extractDocumentUploadDate(doc),
                            uploadTimestamp = ts?.toDate()?.time ?: 0L,
                            campanaId = doc.getString("campanaId") ?: "",
                            campanaNombre = doc.getString("campanaNombre") ?: "",
                            proveedor = doc.getString("proveedor") ?: "",
                            asignadoNombre = doc.getString("asignadoNombre") ?: ""
                        )
                        allDeliveries.add(delivery)

                        if (isInitialLoad) {
                            if (status == "Entregado") {
                                notifiedDeliveryIds.add(deliveryId)
                            }
                        } else {
                            if (status == "Entregado" && previousStatuses[deliveryId] != "Entregado" && !notifiedDeliveryIds.contains(deliveryId)) {
                                notifiedDeliveryIds.add(deliveryId)
                                AppNotificationHelper.showDeliveryNotification(
                                    context = context,
                                    trackingCode = tracking,
                                    clientName = client,
                                    status = "Entregado"
                                )
                                android.widget.Toast.makeText(
                                    context,
                                    "🔔 ¡Notificación Administrador!: El pedido $tracking fue validado como ENTREGADO a $client",
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                    isInitialLoad = false
                }
            }

            db.collection("usuarios").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    registeredUsers.clear()
                    for (doc in snapshot.documents) {
                        registeredUsers.add(
                            UserProfile(
                                uid = doc.id,
                                nombre = doc.getString("nombre") ?: doc.getString("email")?.substringBefore("@") ?: "Usuario",
                                email = doc.getString("email") ?: "",
                                rol = doc.getString("rol") ?: "REPARTIDOR",
                                activo = doc.getBoolean("activo") ?: true
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) { }
    }

    val combinedCampaigns = remember(storedCampaigns.toList(), allDeliveries.toList()) {
        buildCombinedCampaigns(storedCampaigns, allDeliveries)
    }

    // Filtrado de entregas por Región y Bloque de Pedido
    val regionFilteredList = if (selectedRegionFilter == "Todas") {
        allDeliveries
    } else {
        allDeliveries.filter {
            it.region.contains(selectedRegionFilter, ignoreCase = true) ||
            selectedRegionFilter.contains(it.region, ignoreCase = true)
        }
    }

    val blockAndRegionFilteredList = if (selectedBlockFilter == "Todos") {
        regionFilteredList
    } else {
        regionFilteredList.filter { it.block.startsWith(selectedBlockFilter) }
    }

    // Métricas por Bloques
    val b1List = regionFilteredList.filter { it.block.startsWith("Bloque 1") }
    val b1Done = b1List.count { it.status == "Entregado" }

    val b2List = regionFilteredList.filter { it.block.startsWith("Bloque 2") }
    val b2Done = b2List.count { it.status == "Entregado" }

    val b3List = regionFilteredList.filter { it.block.startsWith("Bloque 3") }
    val b3Done = b3List.count { it.status == "Entregado" }

    val regTotal = regionFilteredList.size
    val regDone = regionFilteredList.count { it.status == "Entregado" }
    val regFailed = regionFilteredList.count { it.status == "Fallida" }
    val regPending = regionFilteredList.count { it.status == "Pendiente" || it.status == "En Ruta" }
    val regPct = if (regTotal > 0) (regDone * 100) / regTotal else 0

    val supervisorDisplayName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: adminEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

    val hasCampaignSubScreen = selectedCampaignForOrders != null ||
        selectedCampaignForStats != null ||
        selectedCampaignForBarcodes != null

    BackHandler(enabled = selectedTab != 0 && !hasCampaignSubScreen) {
        selectedTab = 0
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.width(300.dp)
            ) {
                // CABECERA DEL MENÚ NAVEGABLE LATERAL PARA SUPERVISOR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AdminPrimaryBlue)
                        .padding(20.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Administrador / Supervisor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(adminEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Text("SUPERVISOR AUTORIZADO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                }

                HorizontalDivider()

                LazyColumn(modifier = Modifier.padding(vertical = 8.dp)) {
                    item {
                        NavigationDrawerItem(
                            label = { Text("Inicio / Dashboard", fontWeight = FontWeight.SemiBold) },
                            selected = selectedTab == 0,
                            icon = { Icon(Icons.Default.Home, contentDescription = null, tint = AdminPrimaryBlue) },
                            onClick = {
                                selectedTab = 0
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Datas Excel (${combinedCampaigns.size})", fontWeight = FontWeight.SemiBold) },
                            selected = selectedTab == 1,
                            icon = { Icon(Icons.Default.TableChart, contentDescription = null, tint = AdminPrimaryBlue) },
                            onClick = {
                                selectedTab = 1
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Control de Entregas (${allDeliveries.size})", fontWeight = FontWeight.SemiBold) },
                            selected = selectedTab == 2,
                            icon = { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = AdminPrimaryBlue) },
                            onClick = {
                                selectedTab = 2
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Gestión de Repartidores (${registeredUsers.size})", fontWeight = FontWeight.SemiBold) },
                            selected = selectedTab == 3,
                            icon = { Icon(Icons.Default.Person, contentDescription = null, tint = AdminPrimaryBlue) },
                            onClick = {
                                selectedTab = 3
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("CRM de Clientes & Contactos", fontWeight = FontWeight.SemiBold) },
                            selected = selectedTab == 4,
                            icon = { Icon(Icons.Default.ContactPhone, contentDescription = null, tint = AdminPrimaryBlue) },
                            onClick = {
                                selectedTab = 4
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Cerrar Sesión", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
                            selected = false,
                            icon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                onLogout()
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AdminPrimaryBlue,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir menú de supervisor")
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "Panel de Gestión · Supervisor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "A Import Cargo · Control de Flota",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = AdminLightBg
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // PESTAÑAS ELEGANTES
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        modifier = Modifier.fillMaxWidth(),
                        edgePadding = 8.dp,
                        containerColor = Color.White,
                        contentColor = AdminPrimaryBlue,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = AdminPrimaryBlue
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                            },
                            text = { Text("Inicio", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                            },
                            text = { Text("Datas Excel", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = {
                                selectedTab = 2
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                            },
                            text = { Text("Entregas", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 3,
                            onClick = {
                                selectedTab = 3
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                            },
                            text = { Text("Repartidores", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 4,
                            onClick = {
                                selectedTab = 4
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                            },
                            text = { Text("CRM Operativo", fontWeight = FontWeight.Bold) }
                        )
                    }

                    if (selectedTab == 0) {
                        val allTotal = allDeliveries.size
                        val allDone = allDeliveries.count { it.status == "Entregado" }
                        val allFailed = allDeliveries.count { it.status == "Fallida" }
                        val allPending = allDeliveries.count { it.status == "Pendiente" || it.status == "En Ruta" }
                        val allPct = if (allTotal > 0) (allDone * 100) / allTotal else 0
                        SupervisorDashboardView(
                            supervisorName = supervisorDisplayName,
                            campaignsCount = combinedCampaigns.size,
                            deliveriesCount = allTotal,
                            deliveredCount = allDone,
                            failedCount = allFailed,
                            pendingCount = allPending,
                            overallPercent = allPct,
                            couriersCount = registeredUsers.size,
                            onOpenModule = { targetTab ->
                                selectedCampaignForOrders = null
                                selectedCampaignForStats = null
                                selectedCampaignForBarcodes = null
                                selectedTab = targetTab
                            }
                        )
                    } else if (selectedTab == 1) {
                        val activeOrdersCampaign = selectedCampaignForOrders
                        val activeStatsCampaign = selectedCampaignForStats
                        val activeBarcodesCampaign = selectedCampaignForBarcodes
                        when {
                            activeOrdersCampaign != null -> {
                                SupervisorCampaignOrdersView(
                                    campaign = activeOrdersCampaign,
                                    deliveries = getCampaignDeliveries(activeOrdersCampaign, allDeliveries),
                                    onBack = { selectedCampaignForOrders = null },
                                    onOpenMap = onOpenMap
                                )
                            }
                            activeStatsCampaign != null -> {
                                SupervisorCampaignStatsScreen(
                                    campaign = activeStatsCampaign,
                                    deliveries = getCampaignDeliveries(activeStatsCampaign, allDeliveries),
                                    onBack = { selectedCampaignForStats = null }
                                )
                            }
                            activeBarcodesCampaign != null -> {
                                SupervisorCampaignBarcodesScreen(
                                    campaign = activeBarcodesCampaign,
                                    deliveries = getCampaignDeliveries(activeBarcodesCampaign, allDeliveries),
                                    onBack = { selectedCampaignForBarcodes = null }
                                )
                            }
                            else -> {
                                SupervisorExcelDashboardView(
                                    campaigns = combinedCampaigns,
                                    allDeliveries = allDeliveries,
                                    onVerPedidos = { camp ->
                                        selectedCampaignForStats = null
                                        selectedCampaignForBarcodes = null
                                        selectedCampaignForOrders = camp
                                    },
                                    onVerEstadisticas = { camp ->
                                        selectedCampaignForOrders = null
                                        selectedCampaignForBarcodes = null
                                        selectedCampaignForStats = camp
                                    },
                                    onGenerarCodigos = { camp ->
                                        selectedCampaignForOrders = null
                                        selectedCampaignForStats = null
                                        selectedCampaignForBarcodes = camp
                                    }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (selectedTab == 2) {
                            // TAB 2: ENTREGAS (GRÁFICO POR REGIONES + AVANCE POR BLOQUES + FILTROS Y LISTADO)
                            item {
                                RegionBarChart(deliveries = allDeliveries)
                            }

                            item {
                                Text(
                                    text = "📊 Avance por Bloques de Pedidos (Haz clic para filtrar)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F1F1F)
                                )
                            }

                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SupervisorBlockCardProf(
                                        title = "Bloque 1 (Mañana)",
                                        countDone = b1Done,
                                        countTotal = b1List.size,
                                        icon = Icons.Default.WbSunny,
                                        isSelected = selectedBlockFilter == "Bloque 1",
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            selectedBlockFilter = if (selectedBlockFilter == "Bloque 1") "Todos" else "Bloque 1"
                                        }
                                    )
                                    SupervisorBlockCardProf(
                                        title = "Bloque 2 (Tarde)",
                                        countDone = b2Done,
                                        countTotal = b2List.size,
                                        icon = Icons.Default.WbTwilight,
                                        isSelected = selectedBlockFilter == "Bloque 2",
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            selectedBlockFilter = if (selectedBlockFilter == "Bloque 2") "Todos" else "Bloque 2"
                                        }
                                    )
                                    SupervisorBlockCardProf(
                                        title = "Bloque 3 (Noche)",
                                        countDone = b3Done,
                                        countTotal = b3List.size,
                                        icon = Icons.Default.Nightlight,
                                        isSelected = selectedBlockFilter == "Bloque 3",
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            selectedBlockFilter = if (selectedBlockFilter == "Bloque 3") "Todos" else "Bloque 3"
                                        }
                                    )
                                }
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // COMBOBOX DE REGIÓN SOLICITADO
                                    ExposedDropdownMenuBox(
                                        expanded = comboExpanded,
                                        onExpandedChange = { comboExpanded = !comboExpanded }
                                    ) {
                                        OutlinedTextField(
                                            value = selectedRegionFilter,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Filtrar por Región de Destino") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = comboExpanded) },
                                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = comboExpanded,
                                            onDismissRequest = { comboExpanded = false }
                                        ) {
                                            regionsList.forEach { regOption ->
                                                DropdownMenuItem(
                                                    text = { Text(regOption, fontWeight = FontWeight.Bold) },
                                                    onClick = {
                                                        selectedRegionFilter = regOption
                                                        comboExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        label = { Text("Buscar por Código, Cliente o Distrito") },
                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AdminPrimaryBlue) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true
                                    )

                                    if (selectedBlockFilter != "Todos") {
                                        FilterChip(
                                            selected = true,
                                            onClick = { selectedBlockFilter = "Todos" },
                                            label = { Text("Filtro activo: $selectedBlockFilter (toca para ver todos)") }
                                        )
                                    }
                                }
                            }

                            val filtered = blockAndRegionFilteredList.filter {
                                it.trackingCode.contains(searchQuery, ignoreCase = true) ||
                                it.clientName.contains(searchQuery, ignoreCase = true) ||
                                it.district.contains(searchQuery, ignoreCase = true) ||
                                it.region.contains(searchQuery, ignoreCase = true)
                            }

                            if (filtered.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Text(
                                            text = "No se encontraron entregas con ese criterio.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(16.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                // RENDERIZADO EN 2 COLUMNAS DE ENTREGAS
                                items(filtered.chunked(2)) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { delivery ->
                                            AdminDeliveryCardCompact(
                                                delivery = delivery,
                                                modifier = Modifier.weight(1f),
                                                onOpenMap = {
                                                    onOpenMap(delivery.trackingCode, delivery.clientName, delivery.address, delivery.district, delivery.status, delivery.originAddress)
                                                }
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else if (selectedTab == 3) {
                            // TAB 2: GESTIÓN DE REPARTIDORES
                            item {
                                Text(
                                    text = "👥 Repartidores Registrados en Firebase (${registeredUsers.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F1F1F)
                                )
                            }

                            if (registeredUsers.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("No hay repartidores registrados en Firestore aún.", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                "Los usuarios que se registren en la app aparecerán aquí en tiempo real.",
                                                style = MaterialTheme.typography.bodySmall,
                                                textAlign = TextAlign.Center,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(registeredUsers) { user ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(AdminPrimaryBlue.copy(alpha = 0.1f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (user.rol == "SUPERVISOR") Icons.Default.Shield else Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = AdminPrimaryBlue,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(user.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(user.email, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                                Spacer(Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = AdminPrimaryBlue.copy(alpha = 0.12f)
                                                    ) {
                                                        Text(
                                                            text = user.rol,
                                                            color = AdminPrimaryBlue,
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = if (user.activo) "🟢 Activo" else "🔴 Inactivo",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // TAB 3: CRM OPERATIVO DE SISTEMA & INCIDENCIAS LOGÍSTICAS
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "💼 CRM Operativo · Gestión de Incidencias & Soporte",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1F1F1F)
                                        )
                                        Text(
                                            text = "Módulo de atención de reclamaciones, seguimiento de evidencias y reasignación de guías con incidencias.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                        HorizontalDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceAround
                                        ) {
                                            AdminMetricBadge(label = "Total Guías", count = allDeliveries.size, color = AdminPrimaryBlue, icon = Icons.Default.LocalShipping)
                                            AdminMetricBadge(label = "Incidencias CRM", count = regFailed, color = Color(0xFFC62828), icon = Icons.Default.Cancel)
                                            AdminMetricBadge(label = "Casos Conformes", count = regDone, color = Color(0xFF2E7D32), icon = Icons.Default.CheckCircle)
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "📌 Tickets & Casos de Seguimiento de Pedidos",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F1F1F)
                                )
                            }

                            if (allDeliveries.isEmpty()) {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("No hay casos de soporte en el CRM de sistema aún.", fontWeight = FontWeight.Bold)
                                            Text("Las entregas e incidencias registradas por repartidores se gestionan aquí.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                    }
                                }
                            } else {
                                // RENDERIZADO EN 2 COLUMNAS DE CAJAS COMPACTAS CRM
                                items(allDeliveries.chunked(2)) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { delivery ->
                                            CrmTicketCardCompact(
                                                delivery = delivery,
                                                modifier = Modifier.weight(1f),
                                                onReassign = {
                                                    try {
                                                        FirebaseFirestore.getInstance().collection("entregas").document(delivery.id).update("status", "En Ruta")
                                                    } catch (_: Exception) { }
                                                    android.widget.Toast.makeText(context, "🔄 Caso reasignado a 'En Ruta'", android.widget.Toast.LENGTH_SHORT).show()
                                                },
                                                onWhatsApp = {
                                                    val phoneNum = if (delivery.phone.isNotBlank()) delivery.phone else "51999999999"
                                                    val message = "Estimado/a ${delivery.clientName}, le contactamos del CRM de Soporte A Import Cargo respecto a su pedido ${delivery.trackingCode}."
                                                    val url = "https://api.whatsapp.com/send?phone=$phoneNum&text=${Uri.encode(message)}"
                                                    try {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                    } catch (_: Exception) { }
                                                }
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------
// 📊 GRÁFICO DE BARRAS DE EFECTIVIDAD POR REGIONES
// -----------------------------------------------------------------------
@Composable
fun RegionBarChart(deliveries: List<Delivery>) {
    val targetRegions = listOf("Amazonas", "San Martín", "Cajamarca", "Lambayeque", "Huánuco", "Pucallpa")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📊 Gráfico de Efectividad por Regiones",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F)
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Bottom
            ) {
                targetRegions.forEach { regName ->
                    val regItems = deliveries.filter { it.region.contains(regName, ignoreCase = true) || regName.contains(it.region, ignoreCase = true) }
                    val total = regItems.size
                    val done = regItems.count { it.status == "Entregado" }
                    val pct = if (total > 0) (done * 100) / total else 0
                    val heightFraction = if (total > 0) (done.toFloat() / total.toFloat()).coerceAtLeast(0.12f) else 0.08f
                    val barColor = if (pct >= 70) Color(0xFF2E7D32) else if (pct >= 30) AdminPrimaryBlue else Color(0xFFEF6C00)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("$pct%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = barColor)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .fillMaxHeight(heightFraction)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(barColor)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = regName.take(4),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF555555)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------
// TARJETA DE ENTREGA EN 2 COLUMNAS (COMPACTA)
// -----------------------------------------------------------------------
@Composable
fun AdminDeliveryCardCompact(
    delivery: Delivery,
    modifier: Modifier = Modifier,
    onOpenMap: () -> Unit
) {
    val statusColor = when (delivery.status) {
        "Entregado" -> Color(0xFF2E7D32)
        "En Ruta" -> Color(0xFF0288D1)
        "Fallida" -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = modifier.clickable { onOpenMap() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(delivery.trackingCode, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = delivery.status,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text("Cliente: ${delivery.clientName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text("${delivery.district} (${delivery.region.take(6)})", style = MaterialTheme.typography.labelSmall, color = Color.Gray)

            Button(
                onClick = onOpenMap,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Mapa", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminMetricBadge(
    label: String,
    count: Int,
    color: Color,
    icon: ImageVector
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(color.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = Color(0xFF555555))
    }
}

@Composable
fun SupervisorBlockCardProf(
    title: String,
    countDone: Int,
    countTotal: Int,
    icon: ImageVector,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val pct = if (countTotal > 0) (countDone * 100) / countTotal else 0
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) AdminPrimaryBlue.copy(alpha = 0.15f) else Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(AdminPrimaryBlue.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AdminPrimaryBlue, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text("$countDone / $countTotal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("$pct%", style = MaterialTheme.typography.bodySmall, color = AdminPrimaryBlue, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

// -----------------------------------------------------------------------
// TARJETA COMPACTA CRM EN 2 COLUMNAS
// -----------------------------------------------------------------------
@Composable
fun CrmTicketCardCompact(
    delivery: Delivery,
    modifier: Modifier = Modifier,
    onReassign: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val isIncidencia = delivery.status == "Fallida" || delivery.photoUrl.isBlank()

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#${delivery.trackingCode}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isIncidencia) Color(0xFFC62828).copy(alpha = 0.15f) else Color(0xFF2E7D32).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (isIncidencia) "🔴 Incidencia" else "🟢 Conforme",
                        color = if (isIncidencia) Color(0xFFC62828) else Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text("Cliente: ${delivery.clientName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text("📞 Tel: ${if (delivery.phone.isNotBlank()) delivery.phone else "51987654321"}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AdminPrimaryBlue)
            Text("📍 ${delivery.address.take(20)} (${delivery.district})", style = MaterialTheme.typography.labelSmall, color = Color.Gray)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isIncidencia) {
                    IconButton(onClick = onReassign) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(AdminPrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reasignar Caso", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                }

                IconButton(onClick = onWhatsApp) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF25D366), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.QuestionAnswer, contentDescription = "WhatsApp CRM", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------
// DASHBOARD PRINCIPAL DEL SUPERVISOR CON TODOS LOS MÓDULOS ACTUALES
// -----------------------------------------------------------------------
@Composable
fun SupervisorDashboardView(
    supervisorName: String,
    campaignsCount: Int,
    deliveriesCount: Int,
    deliveredCount: Int,
    failedCount: Int,
    pendingCount: Int,
    overallPercent: Int,
    couriersCount: Int,
    onOpenModule: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // TARJETA EJECUTIVA DE BIENVENIDA + RESUMEN OPERATIVO
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(AdminPrimaryBlue.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = null,
                                tint = AdminPrimaryBlue,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "¡Hola, $supervisorName!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Panel Principal · Supervisor de Flota",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Avance General de Flota",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155)
                        )
                        Text(
                            text = "$deliveredCount de $deliveriesCount entregados ($overallPercent%)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = AdminPrimaryBlue
                        )
                    }

                    LinearProgressIndicator(
                        progress = { if (deliveriesCount > 0) deliveredCount.toFloat() / deliveriesCount else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = AdminPrimaryBlue,
                        trackColor = AdminLightBg
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminMetricBadge(label = "Entregados", count = deliveredCount, color = Color(0xFF2E7D32), icon = Icons.Default.CheckCircle)
                        AdminMetricBadge(label = "Fallidas", count = failedCount, color = Color(0xFFC62828), icon = Icons.Default.Cancel)
                        AdminMetricBadge(label = "Pendientes", count = pendingCount, color = Color(0xFFEF6C00), icon = Icons.Default.LocalShipping)
                    }
                }
            }
        }

        item {
            Text(
                text = "Módulos de Gestión del Supervisor",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        // FILA 1 DE MÓDULOS: DATAS EXCEL + ENTREGAS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SupervisorDashboardModuleCard(
                    title = "Datas Excel",
                    countText = "$campaignsCount campañas",
                    subtitle = "Subir Excel y ver pedidos",
                    icon = Icons.Default.TableChart,
                    iconColor = Color(0xFF1E3A8A),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_module_datas_excel"),
                    onOpenClick = { onOpenModule(1) }
                )

                SupervisorDashboardModuleCard(
                    title = "Entregas",
                    countText = "$deliveriesCount pedidos",
                    subtitle = "Regiones, bloques y mapa",
                    icon = Icons.Default.LocalShipping,
                    iconColor = Color(0xFF2E7D32),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_module_entregas"),
                    onOpenClick = { onOpenModule(2) }
                )
            }
        }

        // FILA 2 DE MÓDULOS: REPARTIDORES + CRM OPERATIVO
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SupervisorDashboardModuleCard(
                    title = "Repartidores",
                    countText = "$couriersCount usuarios",
                    subtitle = "Flota y roles activos",
                    icon = Icons.Default.Person,
                    iconColor = Color(0xFF0288D1),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_module_repartidores"),
                    onOpenClick = { onOpenModule(3) }
                )

                SupervisorDashboardModuleCard(
                    title = "CRM Operativo",
                    countText = "$deliveriesCount casos",
                    subtitle = "Incidencias y WhatsApp",
                    icon = Icons.Default.ContactPhone,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_module_crm"),
                    onOpenClick = { onOpenModule(4) }
                )
            }
        }
    }
}

@Composable
fun SupervisorDashboardModuleCard(
    title: String,
    countText: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onOpenClick: () -> Unit
) {
    Card(
        onClick = onOpenClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(iconColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(30.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = countText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = iconColor,
                textAlign = TextAlign.Center
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onOpenClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimaryBlue)
            ) {
                Text("Ingresar", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

