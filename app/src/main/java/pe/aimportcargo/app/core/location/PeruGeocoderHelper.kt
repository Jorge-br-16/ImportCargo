package pe.aimportcargo.app.core.location

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

data class GeoPoint(val lat: Double, val lon: Double)

data class MapMarkerPoint(
    val index: Int,
    val trackingCode: String,
    val clientName: String,
    val address: String,
    val district: String,
    val region: String,
    val status: String,
    val lat: Double,
    val lon: Double
)

object PeruGeocoderHelper {
    private val cache = ConcurrentHashMap<String, GeoPoint>()

    // Coordenadas base de ciudades, distritos y regiones operativas de Perú
    private val peruLocations = listOf(
        // Ucayali / Pucallpa
        "CALLERIA" to GeoPoint(-8.3791, -74.5539),
        "PUCALLPA" to GeoPoint(-8.3791, -74.5539),
        "MANANTAY" to GeoPoint(-8.4042, -74.5444),
        "YARINACOCHA" to GeoPoint(-8.3536, -74.5764),
        "CAMPO VERDE" to GeoPoint(-8.4944, -74.8056),
        "NESHUYA" to GeoPoint(-8.6386, -74.9606),
        "RAYMONDI" to GeoPoint(-10.7289, -73.7547),
        "ATALAYA" to GeoPoint(-10.7289, -73.7547),
        "SEPAHUA" to GeoPoint(-11.1475, -73.0469),
        "CURIMANA" to GeoPoint(-8.4319, -75.1567),
        "UCAYALI" to GeoPoint(-8.3791, -74.5539),

        // Loreto / San Martín
        "CONTAMANA" to GeoPoint(-7.3500, -75.0167),
        "TARAPOTO" to GeoPoint(-6.4869, -76.3647),
        "MORALES" to GeoPoint(-6.4731, -76.3822),
        "BANDA DE SHILCAYO" to GeoPoint(-6.4947, -76.3517),
        "MOYOBAMBA" to GeoPoint(-6.0342, -76.9717),
        "RIOJA" to GeoPoint(-6.0589, -77.1667),
        "JUANJUI" to GeoPoint(-7.1764, -76.7278),
        "TOCACHE" to GeoPoint(-8.1886, -76.5125),
        "BELLAVISTA" to GeoPoint(-7.0586, -76.5881),
        "LAMAS" to GeoPoint(-6.4228, -76.5150),
        "YURIMAGUAS" to GeoPoint(-5.9019, -76.1025),
        "IQUITOS" to GeoPoint(-3.7491, -73.2538),
        "SAN MARTIN" to GeoPoint(-6.4869, -76.3647),
        "SAN MARTÍN" to GeoPoint(-6.4869, -76.3647),

        // Huánuco
        "HUANUCO" to GeoPoint(-9.9306, -76.2422),
        "HUÁNUCO" to GeoPoint(-9.9306, -76.2422),
        "AMARILIS" to GeoPoint(-9.9367, -76.2400),
        "PILLCO MARCA" to GeoPoint(-9.9597, -76.2511),
        "RUPA-RUPA" to GeoPoint(-9.2953, -75.9975),
        "RUPA RUPA" to GeoPoint(-9.2953, -75.9975),
        "TINGO MARIA" to GeoPoint(-9.2953, -75.9975),
        "JOSE CRESPO Y CASTIL" to GeoPoint(-8.9306, -76.1139),
        "AUCAYACU" to GeoPoint(-8.9306, -76.1139),
        "LA UNION" to GeoPoint(-9.8275, -76.8017),
        "LA UNIÓN" to GeoPoint(-9.8275, -76.8017),

        // Amazonas / Cajamarca / Lambayeque
        "CHACHAPOYAS" to GeoPoint(-6.2317, -77.8690),
        "BAGUA GRANDE" to GeoPoint(-5.7564, -78.4408),
        "BAGUA" to GeoPoint(-5.6372, -78.5311),
        "AMAZONAS" to GeoPoint(-6.2317, -77.8690),
        "JAEN" to GeoPoint(-5.7089, -78.8078),
        "CAJAMARCA" to GeoPoint(-7.1617, -78.5128),
        "CHICLAYO" to GeoPoint(-6.7714, -79.8409),
        "JOSE LEONARDO ORTIZ" to GeoPoint(-6.7522, -79.8394),
        "LA VICTORIA" to GeoPoint(-6.7917, -79.8369),
        "LAMBAYEQUE" to GeoPoint(-6.7011, -79.9061),

        // Lima & otras ciudades principales
        "AV. ARGENTINA" to GeoPoint(-12.0464, -77.0428),
        "ALMACEN CENTRAL" to GeoPoint(-12.0464, -77.0428),
        "ALMACÉN CENTRAL" to GeoPoint(-12.0464, -77.0428),
        "CALLAO" to GeoPoint(-12.0566, -77.1181),
        "MIRAFLORES" to GeoPoint(-12.1111, -77.0316),
        "SAN ISIDRO" to GeoPoint(-12.0977, -77.0365),
        "SURCO" to GeoPoint(-12.1391, -76.9936),
        "LOS OLIVOS" to GeoPoint(-11.9600, -77.0714),
        "SAN JUAN DE LURIGANCHO" to GeoPoint(-11.9917, -77.0072),
        "ATE" to GeoPoint(-12.0264, -76.9189),
        "COMAS" to GeoPoint(-11.9333, -77.0500),
        "CHORRILLOS" to GeoPoint(-12.1744, -77.0156),
        "TRUJILLO" to GeoPoint(-8.1116, -79.0287),
        "AREQUIPA" to GeoPoint(-16.4090, -71.5375),
        "PIURA" to GeoPoint(-5.1945, -80.6328),
        "CUSCO" to GeoPoint(-13.5319, -71.9675),
        "LIMA" to GeoPoint(-12.0464, -77.0428)
    )

    private fun deterministicOffset(seed: String): Pair<Double, Double> {
        val h1 = abs(seed.hashCode())
        val h2 = abs((seed + "_lon").hashCode())
        val dLat = ((h1 % 140) - 70) * 0.00012 // +/- ~0.0084 deg (~900m)
        val dLon = ((h2 % 140) - 70) * 0.00012
        return dLat to dLon
    }

    fun fallbackPeruCoordinate(
        address: String,
        district: String,
        region: String,
        seed: String
    ): GeoPoint {
        val combined = "${district.uppercase()} ${address.uppercase()} ${region.uppercase()}"
        val base = peruLocations.firstOrNull { (key, _) -> combined.contains(key) }?.second
            ?: GeoPoint(-12.0464, -77.0428)
        val (dLat, dLon) = deterministicOffset(seed.ifBlank { combined })
        return GeoPoint(base.lat + dLat, base.lon + dLon)
    }

    @Suppress("DEPRECATION")
    suspend fun resolveCoordinate(
        context: Context,
        address: String,
        district: String,
        region: String,
        seed: String
    ): GeoPoint = withContext(Dispatchers.IO) {
        val cacheKey = "${address.trim()}|${district.trim()}|${region.trim()}"
        cache[cacheKey]?.let { return@withContext it }

        val cleanAddr = address
            .replace("Almacén Central", "", ignoreCase = true)
            .replace("(", "")
            .replace(")", "")
            .trim()

        if (Geocoder.isPresent()) {
            val queries = listOfNotNull(
                listOf(cleanAddr, district, region, "Perú")
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                    .takeIf { it.isNotBlank() },
                listOf(district, region, "Perú")
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                    .takeIf { it.isNotBlank() }
            )
            val geocoder = Geocoder(context, Locale("es", "PE"))
            for (q in queries) {
                try {
                    val results = geocoder.getFromLocationName(q, 1)
                    if (!results.isNullOrEmpty()) {
                        val loc = results[0]
                        if (loc.latitude in -19.0..0.5 && loc.longitude in -82.0..-68.0) {
                            val point = GeoPoint(loc.latitude, loc.longitude)
                            cache[cacheKey] = point
                            return@withContext point
                        }
                    }
                } catch (_: Exception) { }
            }
        }

        val fallback = fallbackPeruCoordinate(address, district, region, seed)
        cache[cacheKey] = fallback
        fallback
    }

    fun buildLeafletMultiMarkerHtml(points: List<MapMarkerPoint>): String {
        val jsonArray = JSONArray()
        for (p in points) {
            val colorHex = when (p.status) {
                "Entregado" -> "#2E7D32"
                "Fallida" -> "#C62828"
                "Devolucion" -> "#E65100"
                else -> "#0288D1"
            }
            val obj = JSONObject().apply {
                put("idx", p.index)
                put("code", p.trackingCode)
                put("client", p.clientName)
                put("addr", p.address)
                put("dist", p.district)
                put("reg", p.region)
                put("status", p.status)
                put("color", colorHex)
                put("lat", p.lat)
                put("lon", p.lon)
            }
            jsonArray.put(obj)
        }

        val pointsJson = jsonArray.toString()

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8" />
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
                <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                <style>
                    html, body, #map {
                        height: 100%;
                        width: 100%;
                        margin: 0;
                        padding: 0;
                        background-color: #E8EEF5;
                        background-image:
                            linear-gradient(to right, rgba(11,87,208,0.06) 1px, transparent 1px),
                            linear-gradient(to bottom, rgba(11,87,208,0.06) 1px, transparent 1px);
                        background-size: 28px 28px;
                        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                    }
                    .leaflet-container { background: #E8EEF5; }
                    .marker-pin {
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        width: 28px;
                        height: 28px;
                        border-radius: 50%;
                        border: 2.5px solid #FFFFFF;
                        color: #FFFFFF;
                        font-size: 11px;
                        font-weight: 700;
                        box-shadow: 0 2px 8px rgba(0,0,0,0.38);
                    }
                    #fallback-overlay {
                        display: none;
                        position: absolute;
                        inset: 0;
                        padding: 16px;
                        overflow-y: auto;
                        background: #F4F7FB;
                    }
                </style>
            </head>
            <body>
                <div id="map"></div>
                <div id="fallback-overlay"></div>
                <script>
                    var POINTS = $pointsJson;

                    function initMap() {
                        if (typeof L === 'undefined') {
                            renderFallback();
                            return;
                        }

                        var defaultCenter = POINTS.length > 0 ? [POINTS[0].lat, POINTS[0].lon] : [-9.5, -75.5];
                        var map = L.map('map', { zoomControl: true }).setView(defaultCenter, 12);

                        var primaryTiles = L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png', {
                            subdomains: 'abcd',
                            maxZoom: 19,
                            attribution: '© OpenStreetMap · CARTO'
                        });

                        var fallbackAdded = false;
                        primaryTiles.on('tileerror', function() {
                            if (!fallbackAdded) {
                                fallbackAdded = true;
                                L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                                    maxZoom: 19,
                                    attribution: '© OpenStreetMap'
                                }).addTo(map);
                            }
                        });
                        primaryTiles.addTo(map);

                        var markersGroup = L.featureGroup();

                        POINTS.forEach(function(pt) {
                            var icon = L.divIcon({
                                className: 'custom-pin-wrapper',
                                html: '<div class="marker-pin" style="background-color:' + pt.color + ';">' + pt.idx + '</div>',
                                iconSize: [28, 28],
                                iconAnchor: [14, 14],
                                popupAnchor: [0, -14]
                            });

                            var marker = L.marker([pt.lat, pt.lon], { icon: icon });
                            var popupHtml =
                                '<div style="min-width:170px;line-height:1.35;">' +
                                '<b style="color:#0B57D0;">Guía: ' + pt.code + '</b><br/>' +
                                '<b>Cliente:</b> ' + pt.client + '<br/>' +
                                '<b>Dirección:</b> ' + pt.addr + '<br/>' +
                                '<b>Distrito:</b> ' + pt.dist + ' (' + pt.reg + ')<br/>' +
                                '<b>Estado:</b> <span style="color:' + pt.color + ';font-weight:bold;">' + pt.status + '</span>' +
                                '</div>';
                            marker.bindPopup(popupHtml);
                            marker.addTo(markersGroup);
                        });

                        markersGroup.addTo(map);

                        setTimeout(function() {
                            map.invalidateSize();
                            if (POINTS.length > 1) {
                                map.fitBounds(markersGroup.getBounds(), { padding: [36, 36], maxZoom: 15 });
                            } else if (POINTS.length === 1) {
                                map.setView([POINTS[0].lat, POINTS[0].lon], 14);
                            }
                        }, 250);
                    }

                    function renderFallback() {
                        var overlay = document.getElementById('fallback-overlay');
                        overlay.style.display = 'block';
                        var html = '<h3 style="margin:0 0 8px 0;color:#0B57D0;">Puntos del Manifiesto Excel (' + POINTS.length + ')</h3>';
                        POINTS.forEach(function(pt) {
                            html += '<div style="background:#fff;border-radius:10px;padding:10px;margin-bottom:8px;border-left:4px solid ' + pt.color + ';box-shadow:0 1px 3px rgba(0,0,0,0.1);">' +
                                '<b>#' + pt.idx + ' · Guía ' + pt.code + '</b> (' + pt.status + ')<br/>' +
                                '<small>' + pt.client + ' — ' + pt.addr + ', ' + pt.dist + ' (' + pt.lat.toFixed(4) + ', ' + pt.lon.toFixed(4) + ')</small>' +
                                '</div>';
                        });
                        overlay.innerHTML = html;
                    }

                    window.addEventListener('load', initMap);
                </script>
            </body>
            </html>
        """.trimIndent()
    }

    fun buildLeafletRouteHtml(
        originLabel: String,
        originPoint: GeoPoint,
        destLabel: String,
        destPoint: GeoPoint
    ): String {
        val objA = JSONObject().apply {
            put("label", originLabel)
            put("lat", originPoint.lat)
            put("lon", originPoint.lon)
        }.toString()
        val objB = JSONObject().apply {
            put("label", destLabel)
            put("lat", destPoint.lat)
            put("lon", destPoint.lon)
        }.toString()

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8" />
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
                <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                <style>
                    html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; background: #E8EEF5; }
                    .custom-badge {
                        display: flex; align-items: center; justify-content: center;
                        width: 32px; height: 32px; border-radius: 50%; color: white;
                        font-weight: bold; font-family: sans-serif; font-size: 14px;
                        border: 2.5px solid white; box-shadow: 0 3px 8px rgba(0,0,0,0.4);
                    }
                    .badge-a { background-color: #0B57D0; }
                    .badge-b { background-color: #D32F2F; }
                </style>
            </head>
            <body>
                <div id="map"></div>
                <script>
                    var POINT_A = $objA;
                    var POINT_B = $objB;

                    window.addEventListener('load', function() {
                        if (typeof L === 'undefined') return;
                        var map = L.map('map', { zoomControl: true }).setView([POINT_B.lat, POINT_B.lon], 12);

                        var primaryTiles = L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png', {
                            subdomains: 'abcd',
                            maxZoom: 19,
                            attribution: '© OpenStreetMap · CARTO'
                        });
                        var fallbackAdded = false;
                        primaryTiles.on('tileerror', function() {
                            if (!fallbackAdded) {
                                fallbackAdded = true;
                                L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                                    maxZoom: 19,
                                    attribution: '© OpenStreetMap'
                                }).addTo(map);
                            }
                        });
                        primaryTiles.addTo(map);

                        var iconA = L.divIcon({ className: 'custom-badge badge-a', html: 'A', iconSize: [32, 32], iconAnchor: [16, 16] });
                        var iconB = L.divIcon({ className: 'custom-badge badge-b', html: 'B', iconSize: [32, 32], iconAnchor: [16, 16] });

                        L.marker([POINT_A.lat, POINT_A.lon], { icon: iconA }).addTo(map)
                            .bindPopup('<b>Punto A (Origen):</b><br/>' + POINT_A.label);
                        L.marker([POINT_B.lat, POINT_B.lon], { icon: iconB }).addTo(map)
                            .bindPopup('<b>Punto B (Destino):</b><br/>' + POINT_B.label).openPopup();

                        var line = L.polyline([[POINT_A.lat, POINT_A.lon], [POINT_B.lat, POINT_B.lon]], {
                            color: '#0B57D0',
                            weight: 5,
                            opacity: 0.85,
                            dashArray: '8, 8'
                        }).addTo(map);

                        setTimeout(function() {
                            map.invalidateSize();
                            map.fitBounds(line.getBounds(), { padding: [50, 50], maxZoom: 14 });
                        }, 250);
                    });
                </script>
            </body>
            </html>
        """.trimIndent()
    }
}
