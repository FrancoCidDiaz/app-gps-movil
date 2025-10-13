package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MapActivity : ComponentActivity() {

    private lateinit var fused: FusedLocationProviderClient
    private val depotLocation = LatLng(-33.4372, -70.6506) // Plaza de Armas
    private val reqLocation = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fused = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            MyApplicationTheme {
                var userLocation by remember { mutableStateOf<LatLng?>(null) }
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(depotLocation, 14f)
                }
                val scope = rememberCoroutineScope()

                // Obtener ubicación GPS precisa al iniciar
                LaunchedEffect(Unit) {
                    requestAccurateLocation { latLng ->
                        if (latLng != null) {
                            userLocation = latLng
                            scope.launch {
                                cameraPositionState.animate(
                                    update = com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(latLng, 15f),
                                    durationMs = 1000
                                )
                            }
                        } else {
                            Toast.makeText(
                                this@MapActivity,
                                "Activa GPS para obtener ubicación",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                MapScreen(
                    onBackPressed = { finish() },
                    userLocation = userLocation,
                    depotLocation = depotLocation,
                    cameraPositionState = cameraPositionState,
                    scope = scope,
                    onRequestLocation = {
                        requestAccurateLocation { latLng ->
                            if (latLng != null) {
                                userLocation = latLng
                                scope.launch {
                                    cameraPositionState.animate(
                                        update = com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(latLng, 15f),
                                        durationMs = 800
                                    )
                                }
                            } else {
                                Toast.makeText(
                                    this@MapActivity,
                                    "No se pudo obtener la ubicación",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                )
            }
        }
    }

    private fun requestAccurateLocation(onResult: (LatLng?) -> Unit) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), reqLocation)
            onResult(null)
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        ).setMinUpdateDistanceMeters(0f).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (result.locations.isNotEmpty()) {
                    val loc = result.locations.first()
                    onResult(LatLng(loc.latitude, loc.longitude))
                    fused.removeLocationUpdates(this)
                } else {
                    onResult(null)
                }
            }
        }

        fused.requestLocationUpdates(locationRequest, callback, mainLooper)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == reqLocation && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            requestAccurateLocation { }
        }
    }
}

// -------------------- MAP SCREEN COMPOSABLE --------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBackPressed: () -> Unit,
    userLocation: LatLng?,
    depotLocation: LatLng,
    cameraPositionState: CameraPositionState,
    scope: CoroutineScope,
    onRequestLocation: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Mapa de Ubicación") },
            navigationIcon = {
                IconButton(onClick = onBackPressed) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        )

        Box(modifier = Modifier.weight(1f)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = userLocation != null)
            ) {
                // Marcador de la bodega
                Marker(
                    state = MarkerState(position = depotLocation),
                    title = "Bodega Principal"
                )
                // Marcador de la ubicación del usuario
                userLocation?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = "Mi ubicación"
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                scope.launch {
                    cameraPositionState.animate(
                        update = com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(depotLocation, 15f),
                        durationMs = 800
                    )
                }
            }) {
                Text("Ver Bodega")
            }

            Button(onClick = onRequestLocation) {
                Text("Mi Ubicación")
            }
        }
    }
}
