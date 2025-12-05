package com.example.edukit

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.SolicitudItem
import com.example.edukit.items.UserData
import com.google.firebase.database.*
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.infowindow.InfoWindow
import org.osmdroid.views.overlay.infowindow.MarkerInfoWindow
import org.osmdroid.views.overlay.infowindow.BasicInfoWindow
import android.graphics.Color
import android.location.Geocoder
import android.os.AsyncTask
import java.net.URL
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var database: FirebaseDatabase
    private lateinit var usersRef: DatabaseReference
    private lateinit var geocoder: Geocoder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Initialize Firebase
        database = FirebaseDatabase.getInstance()
        usersRef = database.getReference("Users")

        // Initialize Geocoder
        geocoder = Geocoder(this)

        // Get intent data
        val ofertaId = intent.getStringExtra("ofertaId")
        val solicitudId = intent.getStringExtra("solicitudId")

        // Initialize map
        Configuration.getInstance().load(this, getPreferences(MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = "EduKit/1.0"
        mapView = findViewById(R.id.map)
        mapView.setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
        mapView.zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
        mapView.setMultiTouchControls(true)
        mapView.setUseDataConnection(true)

        if (ofertaId != null && solicitudId != null) {
            fetchOfferAndSolicitudData(ofertaId, solicitudId)
        }
    }

    private fun fetchOfferAndSolicitudData(ofertaId: String, solicitudId: String) {
        val ofertaRef = database.getReference("Ofertas").child(ofertaId)
        val solicitudRef = database.getReference("Solicitudes").child(solicitudId)

        ofertaRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(ofertaSnapshot: DataSnapshot) {
                val oferta = ofertaSnapshot.getValue(OfertaItem::class.java)
                if (oferta != null) {
                    solicitudRef.addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(solicitudSnapshot: DataSnapshot) {
                            val solicitud = solicitudSnapshot.getValue(SolicitudItem::class.java)
                            if (solicitud != null) {
                                fetchUserLocations(oferta.ofertanteId, solicitud.solicitanteId)
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {
                            Log.e("MapActivity", "Error fetching solicitud: ${error.message}")
                        }
                    })
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("MapActivity", "Error fetching oferta: ${error.message}")
            }
        })
    }

    private fun fetchUserLocations(ofertanteId: String, solicitanteId: String) {
        usersRef.child(ofertanteId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(ofertanteSnapshot: DataSnapshot) {
                val ofertante = ofertanteSnapshot.getValue(UserData::class.java)
                usersRef.child(solicitanteId).addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(solicitanteSnapshot: DataSnapshot) {
                        val solicitante = solicitanteSnapshot.getValue(UserData::class.java)
                        if (ofertante != null && solicitante != null) {
                            displayLocations(ofertante, solicitante)
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("MapActivity", "Error fetching solicitante: ${error.message}")
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("MapActivity", "Error fetching ofertante: ${error.message}")
            }
        })
    }

    private fun displayLocations(ofertante: UserData, solicitante: UserData) {
        // Clear existing overlays
        mapView.overlays.clear()

        // Get coordinates for both addresses
        val ofertanteAddress = ofertante.address ?: "Bogotá, Colombia"
        val solicitanteAddress = solicitante.address ?: "Bogotá, Colombia"

        // Default coordinates (Bogotá, Colombia)
        val defaultLocation = GeoPoint(4.710989, -74.072092)

        // Geocode addresses to get coordinates
        try {
            val ofertanteLocations = geocoder.getFromLocationName(ofertanteAddress, 1)
            val solicitanteLocations = geocoder.getFromLocationName(solicitanteAddress, 1)

            val ofertanteLocation = if (ofertanteLocations != null && ofertanteLocations.isNotEmpty()) {
                GeoPoint(
                    ofertanteLocations[0].latitude,
                    ofertanteLocations[0].longitude
                )
            } else {
                Log.w("MapActivity", "Could not geocode ofertante address: $ofertanteAddress")
                defaultLocation
            }

            val solicitanteLocation = if (solicitanteLocations != null && solicitanteLocations.isNotEmpty()) {
                GeoPoint(
                    solicitanteLocations[0].latitude,
                    solicitanteLocations[0].longitude
                )
            } else {
                Log.w("MapActivity", "Could not geocode solicitante address: $solicitanteAddress")
                defaultLocation
            }

            // Set map view
            val mapController = mapView.controller
            mapController.setZoom(13.0)
            mapController.setCenter(ofertanteLocation)

            // Add markers
            val ofertanteMarker = Marker(mapView)
            ofertanteMarker.position = ofertanteLocation
            ofertanteMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            ofertanteMarker.title = "${ofertante.fullname ?: "Ofertante"}\n📍 $ofertanteAddress"
            mapView.overlays.add(ofertanteMarker)

            val solicitanteMarker = Marker(mapView)
            solicitanteMarker.position = solicitanteLocation
            solicitanteMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            solicitanteMarker.title = "${solicitante.fullname ?: "Solicitante"}\n📍 $solicitanteAddress"
            mapView.overlays.add(solicitanteMarker)

            // Draw route between points
            drawRoute(ofertanteLocation, solicitanteLocation)
        } catch (e: Exception) {
            Log.e("MapActivity", "Error geocoding addresses: ${e.message}")
            // Fallback to default location
            val ofertanteMarker = Marker(mapView)
            ofertanteMarker.position = defaultLocation
            ofertanteMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            ofertanteMarker.title = "${ofertante.fullname ?: "Ofertante"}\n📍 $ofertanteAddress"
            mapView.overlays.add(ofertanteMarker)

            val solicitanteMarker = Marker(mapView)
            solicitanteMarker.position = defaultLocation
            solicitanteMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            solicitanteMarker.title = "${solicitante.fullname ?: "Solicitante"}\n📍 $solicitanteAddress"
            mapView.overlays.add(solicitanteMarker)
        }
    }

    private fun drawRoute(start: GeoPoint, end: GeoPoint) {
        // Using GraphHopper routing service (more reliable than OSRM demo server)
        val url = "https://graphhopper.com/api/1/route?" +
                 "point=${start.latitude},${start.longitude}&" +
                 "point=${end.latitude},${end.longitude}&" +
                 "vehicle=car&" +
                 "key=YOUR_GRAPHHOPPER_API_KEY" // You'll need to replace this with a valid API key

        AsyncTask.execute {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = StringBuilder()
                    var line: String?

                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()

                    val jsonResponse = JSONObject(response.toString())
                    val paths = jsonResponse.getJSONArray("paths")
                    if (paths.length() > 0) {
                        val path = paths.getJSONObject(0)
                        val points = path.getJSONObject("points").getString("coordinates")

                        // Create polyline from coordinates
                        val routeLine = Polyline()
                        routeLine.setColor(Color.BLUE)
                        routeLine.setWidth(5f)

                        // Parse the coordinates string and add points
                        val coordinates = points.split(" ")
                        for (coord in coordinates) {
                            val (lon, lat) = coord.split(",")
                            routeLine.addPoint(GeoPoint(lat.toDouble(), lon.toDouble()))
                        }

                        runOnUiThread {
                            mapView.overlays.add(routeLine)
                            // Fit the map view to show the entire route
                            mapView.zoomToBoundingBox(routeLine.bounds, false, 50)
                        }
                    }
                } else {
                    Log.e("MapActivity", "Error getting route. Response code: $responseCode")
                }
            } catch (e: Exception) {
                Log.e("MapActivity", "Error drawing route: ${e.message}")
                runOnUiThread {
                    // Fallback to straight line if routing fails
                    val routeLine = Polyline()
                    routeLine.setColor(Color.BLUE)
                    routeLine.setWidth(5f)
                    routeLine.addPoint(start)
                    routeLine.addPoint(end)
                    mapView.overlays.add(routeLine)
                    mapView.zoomToBoundingBox(routeLine.bounds, false, 50)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
}
