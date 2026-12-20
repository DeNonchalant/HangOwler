// Discovery map rendering reliability update; vertical scrolling and user-triggered tile recovery included for NativeBeta 2.0.
// Discovery data sources now load independently so map outages do not hide events or hotspots.
package com.hangowler.nativebeta

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.view.MotionEvent
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import android.webkit.JavascriptInterface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.json.JSONObject

private data class DiscoveryCategory(val id: String, val label: String)
private val discoveryCategories = listOf(
    DiscoveryCategory("all", "All"),
    DiscoveryCategory("hotspots", "Hotspots"),
    DiscoveryCategory("events", "Events & venues"),
    DiscoveryCategory("nightlife", "Pubs & nightlife"),
    DiscoveryCategory("beaches", "Beaches"),
    DiscoveryCategory("cinema", "Movie theatres"),
    DiscoveryCategory("games", "Gaming lounges"),
    DiscoveryCategory("food", "Restaurants & cafés"),
    DiscoveryCategory("activities", "Activities")
)

private fun discoveryMapCenter(context: Context): Pair<Double,Double> {
    return try {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return Pair(-5.726, 39.298)
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val locations = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
        val best = locations.maxByOrNull { it.time }
        if (best != null) Pair(best.latitude, best.longitude) else Pair(-5.726, 39.298)
    } catch (_: Exception) { Pair(-5.726, 39.298) }
}

/**
 * Leaflet is bundled into the APK at build time (app/src/main/assets/leaflet) so the map no longer depends on a
 * CDN being reachable: with the CDN down or blocked the page used to come up as an empty grey box. When the
 * bundled files are missing (a local build that skipped the fetch step) the CDN links in the page are used.
 */
private fun withBundledLeaflet(html: String, js: String?, css: String?): String {
    if (js.isNullOrBlank() || css.isNullOrBlank()) return html
    val link = Regex("<link rel=\"stylesheet\" href=\"https://unpkg\\.com/leaflet[^>]*>").find(html) ?: return html
    val scriptTag = "<script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>"
    if (!html.contains(scriptTag)) return html
    return html.replaceRange(link.range, "<style>" + css + "</style>").replace(scriptTag, "<script>" + js + "</script>")
}

private fun readAsset(context: Context, name: String): String? =
    runCatching { context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() } }.getOrNull()

private fun discoveryMapHtml(latitude: Double, longitude: Double): String = """
<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" onerror="this.onerror=null;this.href='https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css'">
<style>
html,body,#map{height:100%;width:100%;margin:0;background:#f5f3fa;font-family:Arial,sans-serif}
.leaflet-popup-content-wrapper{border-radius:14px}.leaflet-popup-content{margin:12px;min-width:145px}
.pin{width:30px;height:30px;border-radius:50% 50% 50% 0;transform:rotate(-45deg);border:2px solid white;box-shadow:0 2px 7px #0004;display:flex;align-items:center;justify-content:center;color:white;font-size:13px}
.pin span{transform:rotate(45deg)}.name{font-weight:700;font-size:14px;margin-bottom:5px}.meta{color:#6e687a;font-size:11px;margin-bottom:7px}
a{color:#6d4aff;font-weight:700;text-decoration:none}
.mapRetry{border:0;border-radius:8px;background:#6d4aff;color:#fff;font-weight:700;padding:7px 12px;margin-left:8px}
</style></head><body><div id="map"></div><div id="tileNotice" style="display:none;position:absolute;z-index:1000;top:12px;left:12px;right:12px;padding:9px 12px;border-radius:10px;background:#fff;color:#625b70;font-size:12px;text-align:center;box-shadow:0 2px 8px #0002">Map imagery is temporarily unavailable. <button class="mapRetry" onclick="window.retryMap && window.retryMap()">Retry map</button></div>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>if(!window.L)document.write('<script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"><\/script>');</script>
<script>if(!window.L)document.write('<script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.js"><\/script>');</script>
<script>
if(!window.L){
 document.getElementById('map').innerHTML='<div style="padding:24px;color:#625b70;text-align:center">Map library could not load. Check your connection and retry.<br><button class="mapRetry" onclick="location.reload()">Retry map</button></div>';
}else{
const map=L.map('map',{zoomControl:true}).setView([$latitude,$longitude],14);
const tileSources=[
 {url:'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',attribution:'&copy; OpenStreetMap contributors'},
 {url:'https://tile.openstreetmap.de/{z}/{x}/{y}.png',attribution:'&copy; OpenStreetMap contributors'},
 {url:'https://{s}.tile.openstreetmap.fr/osmfr/{z}/{x}/{y}.png',attribution:'&copy; OpenStreetMap contributors'},
 {url:'https://basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png',attribution:'&copy; OpenStreetMap contributors &copy; CARTO'}
];
let tileSourceIndex=-1,activeTileLayer=null;
function useNextTileSource(){
 if(activeTileLayer){map.removeLayer(activeTileLayer);activeTileLayer=null;}
 tileSourceIndex++;
 if(tileSourceIndex>=tileSources.length){const notice=document.getElementById('tileNotice');if(notice)notice.style.display='block';return;}
 const source=tileSources[tileSourceIndex];let tileFailures=0,successfulTiles=0;
 // No crossOrigin: tiles are only displayed, never read back, and requiring CORS headers makes servers that omit them fail outright.
 activeTileLayer=L.tileLayer(source.url,{maxZoom:19,attribution:source.attribution}).addTo(map);
 activeTileLayer.on('tileload',function(){successfulTiles++;if(successfulTiles>0){const notice=document.getElementById('tileNotice');if(notice)notice.style.display='none';}});
 activeTileLayer.on('tileerror',function(){tileFailures++;if(tileFailures>=3&&successfulTiles===0){if(tileSourceIndex<tileSources.length-1)useNextTileSource();else{const notice=document.getElementById('tileNotice');if(notice)notice.style.display='block';}}});
}
window.retryMap=function(){const notice=document.getElementById('tileNotice');if(notice)notice.style.display='none';tileSourceIndex=-1;useNextTileSource();};
useNextTileSource();
const layer=L.layerGroup().addTo(map);
let discoveryEvents=[];
let discoveryHotspots=[];
let discoveryPlaces=[];
let selectedCategory='all';
// The app pushes its full state on every Compose update. Ignore pushes that change nothing, so the map does not
// snap back to the centre, rebuild its pins or close the popup the person is reading each time data refreshes.
let lastPlacesRaw=null,lastEventsRaw=null,lastHotspotsRaw=null,lastCenterKey='$latitude,$longitude',openPlaceId=null,rendering=false;
map.on('popupclose',function(){if(!rendering)openPlaceId=null;});
window.setHotspots=function(raw){if(raw===lastHotspotsRaw)return;lastHotspotsRaw=raw;try{discoveryHotspots=JSON.parse(raw)||[]}catch(e){discoveryHotspots=[];}window.renderPlaces();};
window.setEvents=function(raw){if(raw===lastEventsRaw)return;lastEventsRaw=raw;try{discoveryEvents=JSON.parse(raw)||[]}catch(e){discoveryEvents=[];}window.renderPlaces();};
const colors={events:'#6D4AFF',nightlife:'#D94685',beaches:'#0D9FC2',cinema:'#7656C9',games:'#E08B26',food:'#299B70',activities:'#6373A6'};
const symbols={events:'★',nightlife:'♫',beaches:'≈',cinema:'▶',games:'◆',food:'☕',activities:'●'};
function safe(v){return String(v||'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
window.setCenter=function(lat,lon){const key=lat+','+lon;if(key===lastCenterKey)return;lastCenterKey=key;map.setView([lat,lon],15,{animate:true});};
window.setCategory=function(value){const next=value||'all';if(next===selectedCategory)return;selectedCategory=next;window.renderPlaces();};
window.setPlaces=function(raw){if(raw===lastPlacesRaw)return;lastPlacesRaw=raw;try{discoveryPlaces=JSON.parse(raw)||[]}catch(e){discoveryPlaces=[];}window.renderPlaces();};
window.renderPlaces=function(){
 rendering=true;
 let reopenMarker=null;
 layer.clearLayers();
 const list=discoveryPlaces.filter(p=>selectedCategory==='all'||(selectedCategory==='hotspots'?['nightlife','food','games','activities'].includes(p.category):p.category===selectedCategory));
 list.forEach(p=>{
  const color=colors[p.category]||'#6D4AFF';
  const icon=L.divIcon({className:'',html:'<div class="pin" style="background:'+color+'"><span>'+(symbols[p.category]||'•')+'</span></div>',iconSize:[30,36],iconAnchor:[15,34],popupAnchor:[0,-32]});
  const marker=L.marker([p.latitude,p.longitude],{icon}).addTo(layer);
  const addr=p.address?'<div class="meta">'+safe(p.address)+'</div>':'';
  const matchingEvents=discoveryEvents.filter(e=>String(e.venue||'').trim().toLowerCase()===String(p.name||'').trim().toLowerCase());
  const eventInfo=matchingEvents.map(e=>'<div class="meta">Upcoming: '+safe(e.title)+' · '+safe(e.starts_at)+'</div>').join('');
  const activity=discoveryHotspots.find(h=>h.place_id===p.id);
  const activityInfo=activity?'<div class="meta">'+safe(activity.checkin_count)+' checked in during the last 2 hours</div>':'';
  const checkin=['nightlife','food','games','activities'].includes(p.category)?'<button class="checkin" style="border:0;border-radius:9px;padding:8px 12px;background:#6d4aff;color:white;font-weight:700;margin-top:8px">I’m here · Check in</button>':'';
  const hours=p.openingHours?'<div class="meta">'+safe(p.openingHours)+'</div>':'';
  const website=p.website&&/^https?:\/\//i.test(p.website)?'<a target="_blank" rel="noopener" href="'+safe(p.website)+'">Website ↗</a>':'';
  const directions='<a target="_blank" rel="noopener" href="https://www.google.com/maps/dir/?api=1&destination='+p.latitude+','+p.longitude+'">Directions ↗</a>';
  marker.bindPopup('<div class="name">'+safe(p.name)+'</div>'+activityInfo+eventInfo+addr+hours+website+(website?' · ':'')+directions+checkin);
  marker.on('popupopen',function(){openPlaceId=p.id;const btn=document.querySelector('.leaflet-popup .checkin');if(btn)btn.onclick=()=>{if(window.HangOwler)window.HangOwler.checkIn(p.id,p.name,p.category,p.latitude,p.longitude);};});
  if(openPlaceId&&p.id===openPlaceId)reopenMarker=marker;
 });
 rendering=false;
 if(reopenMarker)reopenMarker.openPopup();else openPlaceId=null;
};
}
</script></body></html>
""".trimIndent()

@Composable
fun DiscoveryMapPanel(api: HangOwlerApi, onOpenEvents: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalOwlPalette.current
    val scope = rememberCoroutineScope()
    var checkInMessage by remember { mutableStateOf<String?>(null) }
    var hotspotCounts by remember { mutableStateOf("[]") }
    var center by remember(context) { mutableStateOf(discoveryMapCenter(context)) }
    var refreshKey by remember { mutableIntStateOf(0) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasLocation) {
            center = discoveryMapCenter(context)
            refreshKey++
        }
    }
    val mapBridge = remember(api) {
        object {
            @JavascriptInterface
            fun checkIn(placeId: String, placeName: String, category: String, latitude: Double, longitude: Double) {
                scope.launch {
                    val result = api.checkInDiscoveryPlace(placeId, placeName, category, latitude, longitude)
                    checkInMessage = if (result.isSuccess) {
                        val count = result.json?.optInt("checkinCount", 1) ?: 1
                        "You're checked in · $count here recently"
                    } else result.errorMessage ?: "Could not check in. Try again."
                    if (result.isSuccess) {
                        val fresh = api.discoveryHotspots(center.first, center.second)
                        if (fresh.isSuccess) hotspotCounts = fresh.json?.optJSONArray("hotspots")?.toString() ?: "[]"
                    }
                }
            }
        }
    }
    var category by rememberSaveable { mutableStateOf("all") }
    var places by remember { mutableStateOf("[]") }
    var eventMarkers by remember { mutableStateOf("[]") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var eventsError by remember { mutableStateOf<String?>(null) }
    var hotspotsError by remember { mutableStateOf<String?>(null) }
    var mapReady by remember { mutableStateOf(false) }
    var filtersExpanded by remember { mutableStateOf(false) }

    val liveHotspotItems = remember(hotspotCounts) {
        runCatching {
            val array = org.json.JSONArray(hotspotCounts)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                item.optString("place_name") to item.optInt("checkin_count")
            }
        }.getOrDefault(emptyList())
    }
    val upcomingEventItems = remember(eventMarkers) {
        runCatching {
            val array = org.json.JSONArray(eventMarkers)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                item.optString("title") to item.optString("venue")
            }
        }.getOrDefault(emptyList())
    }
    val lateNightPlaces = remember(places) {
        runCatching {
            val array = org.json.JSONArray(places)
            (0 until array.length()).map { index -> array.getJSONObject(index) }
                .filter { it.optString("category") == "nightlife" || it.optString("category") == "food" || it.optString("category") == "games" }
                .take(3).map { it.optString("name") }
        }.getOrDefault(emptyList())
    }

    LaunchedEffect(refreshKey) {
        loading = true
        error = null
        eventsError = null
        hotspotsError = null
        try {
            // Load each Discovery source independently. A slow or unavailable Overpass
            // server must never prevent community events or recent check-ins from appearing.
            coroutineScope {
                val placesRequest = async { runCatching { api.discoveryPlaces(center.first, center.second, 7000, "all") } }
                val eventsRequest = async { runCatching { api.discoveryEvents() } }
                val hotspotsRequest = async { runCatching { api.discoveryHotspots(center.first, center.second) } }

                // Apply the fast sources first. Places can take many seconds when the public Overpass servers are
                // busy, and the event and hotspot cards must not sit on "unavailable" while they wait for it.
                val eventsOutcome = eventsRequest.await()
                val eventsResult = eventsOutcome.getOrNull()
                if (eventsResult?.isSuccess == true) {
                    eventMarkers = eventsResult.json?.optJSONArray("events")?.toString() ?: "[]"
                } else {
                    eventsError = eventsResult?.errorMessage ?: eventsOutcome.exceptionOrNull()?.message ?: "Community events are temporarily unavailable."
                }

                val hotspotsOutcome = hotspotsRequest.await()
                val hotspotsResult = hotspotsOutcome.getOrNull()
                if (hotspotsResult?.isSuccess == true) {
                    hotspotCounts = hotspotsResult.json?.optJSONArray("hotspots")?.toString() ?: "[]"
                } else {
                    hotspotsError = hotspotsResult?.errorMessage ?: hotspotsOutcome.exceptionOrNull()?.message ?: "Hotspot activity is temporarily unavailable."
                }

                val placesOutcome = placesRequest.await()
                val placesResult = placesOutcome.getOrNull()
                if (placesResult?.isSuccess == true) {
                    places = placesResult.json?.optJSONArray("places")?.toString() ?: "[]"
                } else {
                    error = placesResult?.errorMessage ?: placesOutcome.exceptionOrNull()?.message ?: "Could not load nearby places."
                    // Keep the last successful map visible during temporary upstream failures.
                }
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            error = failure.message ?: "Could not refresh Discovery."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(palette.canvas).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(appText("Discover", activeAppLanguage), color = palette.ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(appText("Real places around you, on a live map.", activeAppLanguage), color = palette.muted, fontSize = 12.sp)
            }
            IconButton(onClick = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                if (granted) { center = discoveryMapCenter(context); refreshKey++ }
                else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }) {
                Icon(Icons.Filled.MyLocation, contentDescription = appText("Use my location", activeAppLanguage), tint = palette.primary)
            }
            Box {
                IconButton(onClick = { filtersExpanded = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = appText("Discovery filters", activeAppLanguage), tint = palette.primary)
                }
                DropdownMenu(
                    expanded = filtersExpanded,
                    onDismissRequest = { filtersExpanded = false },
                    containerColor = palette.surface
                ) {
                    Text("Filter places", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    discoveryCategories.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(appText(item.label, activeAppLanguage), color = palette.ink) },
                            trailingIcon = { if (category == item.id) Text("✓", color = palette.primary, fontWeight = FontWeight.Bold) },
                            onClick = { category = item.id; filtersExpanded = false }
                        )
                    }
                }
            }
            IconButton(onClick = { refreshKey++ }, enabled = !loading) {
                Icon(Icons.Filled.Refresh, contentDescription = appText("Refresh map", activeAppLanguage), tint = palette.primary)
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            OrionSelectCard(
                title = appText("Trending Nearby", activeAppLanguage),
                subtitle = liveHotspotItems.firstOrNull()?.let { "${it.first} · ${it.second} check-ins in the last 2 hours" }
                            ?: hotspotsError?.let { "Trending activity is temporarily unavailable. Refresh to try again." }
                            ?: "Places start trending when people check in nearby.",
                icon = Icons.Filled.Star,
                modifier = Modifier.width(280.dp),
                selected = category == "hotspots",
                onClick = { category = "hotspots" }
            )
            OrionSelectCard(
                title = appText("Happening Right Now", activeAppLanguage),
                subtitle = upcomingEventItems.firstOrNull()?.let { "${it.first} · ${it.second}" }
                            ?: eventsError?.let { "Community events are temporarily unavailable. Refresh to try again." }
                            ?: "No community events are listed right now. Share an event to get it discovered.",
                icon = Icons.Filled.Event,
                modifier = Modifier.width(280.dp),
                onClick = { onOpenEvents() }
            )
            OrionSelectCard(
                title = appText("Active Hotspots", activeAppLanguage),
                subtitle = if (liveHotspotItems.isNotEmpty()) "${liveHotspotItems.size} places with check-ins in the last 2 hours · " + liveHotspotItems.take(2).joinToString { it.first }
                        else hotspotsError?.let { "Hotspot activity is temporarily unavailable. Refresh to try again." }
                        ?: "No active check-ins nearby yet. Check in when you arrive somewhere.",
                icon = Icons.Filled.Place,
                modifier = Modifier.width(280.dp),
                selected = category == "hotspots",
                onClick = { category = "hotspots" }
            )
            OrionSelectCard(
                title = appText("Curated Late Night Guide", activeAppLanguage),
                subtitle = lateNightPlaces.takeIf { it.isNotEmpty() }?.joinToString(" · ")
                            ?: "Explore nearby pubs, lounges, late-night cafés and gaming spots on the map.",
                icon = Icons.Filled.Favorite,
                modifier = Modifier.width(280.dp),
                selected = category == "nightlife",
                onClick = { category = "nightlife" }
            )
        }
        Box(Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(20.dp)).background(palette.surface)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        addJavascriptInterface(mapBridge, "HangOwler")
                        // The map sits inside a vertically scrolling page. Without this the page scroll takes over
                        // every vertical drag and the map can only be panned sideways. While a finger is on the map
                        // the map keeps the gesture; the page still scrolls from anywhere outside it.
                        setOnTouchListener { touched, event ->
                            when (event.actionMasked) {
                                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> touched.parent?.requestDisallowInterceptTouchEvent(true)
                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> touched.parent?.requestDisallowInterceptTouchEvent(false)
                            }
                            false
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView, url: String?) {
                                mapReady = true
                                view.evaluateJavascript("window.setEvents && window.setEvents(" + JSONObject.quote(eventMarkers) + ");", null)
                                view.evaluateJavascript("window.setCategory && window.setCategory(" + JSONObject.quote(category) + ");", null)
                                view.evaluateJavascript("window.setHotspots && window.setHotspots(" + JSONObject.quote(hotspotCounts) + ");", null)
                                view.evaluateJavascript("window.setPlaces && window.setPlaces(" + JSONObject.quote(places) + ");", null)
                            }
                        }
                        loadDataWithBaseURL("https://www.openstreetmap.org/", withBundledLeaflet(discoveryMapHtml(center.first, center.second), readAsset(ctx, "leaflet/leaflet.js"), readAsset(ctx, "leaflet/leaflet.css")), "text/html", "UTF-8", null)
                    }
                },
                update = { view ->
                    if (mapReady) {
                        view.evaluateJavascript("window.setCenter && window.setCenter(${center.first},${center.second});", null)
                        view.evaluateJavascript("window.setEvents && window.setEvents(" + JSONObject.quote(eventMarkers) + ");", null)
                        view.evaluateJavascript("window.setCategory && window.setCategory(" + JSONObject.quote(category) + ");", null)
                        view.evaluateJavascript("window.setHotspots && window.setHotspots(" + JSONObject.quote(hotspotCounts) + ");", null)
                        view.evaluateJavascript("window.setPlaces && window.setPlaces(" + JSONObject.quote(places) + ");", null)
                    }
                }
            )
            if (loading) {
                Surface(Modifier.align(Alignment.TopCenter).padding(10.dp), color = palette.surface, shape = RoundedCornerShape(50)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = palette.primary)
                        Text(appText("Finding real places…", activeAppLanguage), color = palette.ink, fontSize = 11.sp)
                    }
                }
            }
            if (error != null) {
                Surface(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(10.dp), color = palette.surface, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(error!!, color = palette.danger, fontSize = 11.sp)
                        TextButton(onClick = { refreshKey++ }) { Text(appText("Try again", activeAppLanguage)) }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(appText("Map data © OpenStreetMap contributors", activeAppLanguage), color = palette.muted, fontSize = 9.sp)
                checkInMessage?.let { Text(it, color = palette.primary, fontSize = 10.sp) }
            }
            TextButton(onClick = onOpenEvents) {
                Icon(Icons.Filled.Event, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(appText("Community events", activeAppLanguage), fontSize = 11.sp)
            }
        }
    }
}


/**
 * Orion Store style selection card: a round icon tile, a bold title with a short description, and a chevron,
 * on a softly rounded surface. The selected card is tinted and outlined so the active choice is obvious.
 */
@Composable
internal fun OrionSelectCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalOwlPalette.current
    Surface(
        modifier = modifier.clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick),
        color = if (selected) palette.lilac else palette.surface,
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) palette.primary else palette.line)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(androidx.compose.foundation.shape.CircleShape).background(if (selected) palette.surface else palette.lilac),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = null, tint = palette.primary, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                if (subtitle.isNotBlank()) Text(subtitle, color = palette.muted, fontSize = 12.sp, maxLines = 2, lineHeight = 16.sp)
            }
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = palette.muted, modifier = Modifier.size(20.dp))
        }
    }
}
