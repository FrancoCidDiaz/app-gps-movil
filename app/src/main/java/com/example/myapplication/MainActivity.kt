package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlin.math.*

class MainActivity : ComponentActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseDatabase.getInstance().reference }
    private lateinit var fused: FusedLocationProviderClient

    // Coordenadas de la bodega (Plaza de Armas, Santiago)
    private val depotLocation = LatLng(-33.4372, -70.6506)

    private val requestLocPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        val fine = granted[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            getAccurateLocation(saveToDb = true)
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado.", Toast.LENGTH_SHORT).show()
        }
    }

    private val saving = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fused = LocationServices.getFusedLocationProviderClient(this)
        val user = auth.currentUser
        val nameFromDb = mutableStateOf<String?>(null)

        setContent {
            MyApplicationTheme {
                val email = user?.email.orEmpty()
                val name = remember { mutableStateOf(user?.displayName ?: (nameFromDb.value ?: "Usuario")) }
                val lat = remember { mutableStateOf<Double?>(null) }
                val lng = remember { mutableStateOf<Double?>(null) }
                val userLocation = remember(lat.value, lng.value) {
                    if (lat.value != null && lng.value != null) LatLng(lat.value!!, lng.value!!) else null
                }

                // Al iniciar, obtener ubicación real
                LaunchedEffect(Unit) {
                    getAccurateLocation(
                        saveToDb = true,
                        onResult = { la, lo -> lat.value = la; lng.value = lo },
                        onSaving = { saving.value = it }
                    )
                }

                // Estado para controlar qué sección mostrar
                var showShippingCalculator by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header con información del usuario
                    UserInfoSection(
                        name = name.value,
                        email = email,
                        lat = lat.value,
                        lng = lng.value
                    )

                    Spacer(Modifier.height(16.dp))

                    // Botón para alternar entre vistas - TEXTO BLANCO
                    Button(
                        onClick = { showShippingCalculator = !showShippingCalculator },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            contentColor = Color.White // Texto blanco
                        )
                    ) {
                        Icon(
                            if (showShippingCalculator) Icons.Filled.Person else Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Color.White // Ícono blanco
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (showShippingCalculator) "Ver Mi Ubicación" else "Calcular Despacho",
                            color = Color.White // Texto blanco
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    if (showShippingCalculator) {
                        // MOSTRAR CALCULADORA DE DESPACHO
                        ShippingCalculatorSection(
                            userLocation = userLocation,
                            depotLocation = depotLocation
                        )
                    } else {
                        // MOSTRAR MAPA Y UBICACIÓN ACTUAL
                        LocationSection(
                            userLocation = userLocation,
                            depotLocation = depotLocation,
                            onUpdateLocation = {
                                getAccurateLocation(
                                    saveToDb = true,
                                    onResult = { la, lo -> lat.value = la; lng.value = lo },
                                    onSaving = { saving.value = it }
                                )
                            },
                            saving = saving.value
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun UserInfoSection(name: String, email: String, lat: Double?, lng: Double?) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("¡Hola, ${name}!", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("Correo: $email", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text("Ubicación actual:", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Lat: ${lat ?: "-"} | Lng: ${lng ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    @Composable
    fun LocationSection(
        userLocation: LatLng?,
        depotLocation: LatLng,
        onUpdateLocation: () -> Unit,
        saving: Boolean
    ) {
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(
                userLocation ?: depotLocation, 14f
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mapa
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true)
                ) {
                    // Marcador de la bodega
                    Marker(
                        state = MarkerState(position = depotLocation),
                        title = "Bodega Principal"
                    )
                    // Marcador del usuario
                    userLocation?.let {
                        Marker(
                            state = MarkerState(position = it),
                            title = "Mi ubicación actual"
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Botón para actualizar ubicación - TEXTO BLANCO
            Button(
                onClick = onUpdateLocation,
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.White // Texto blanco
                )
            ) {
                Text(
                    if (saving) "Guardando ubicación..." else "Actualizar mi ubicación",
                    color = Color.White // Texto blanco
                )
            }

            // Información de distancia
            userLocation?.let {
                val distance = calculateDistance(it, depotLocation)
                Text(
                    text = "📏 Distancia a la bodega: ${"%.2f".format(distance)} km",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }

    @Composable
    fun ShippingCalculatorSection(
        userLocation: LatLng?,
        depotLocation: LatLng
    ) {
        ShippingCalculator(
            userLocation = userLocation,
            depotLocation = depotLocation,
            modifier = Modifier.fillMaxWidth()
        )
    }

    private fun getAccurateLocation(
        saveToDb: Boolean,
        onResult: (Double?, Double?) -> Unit = { _, _ -> },
        onSaving: (Boolean) -> Unit = {}
    ) {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            requestLocPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            return
        }

        onSaving(true)
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        ).setMinUpdateDistanceMeters(0f).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (result.locations.isNotEmpty()) {
                    val loc = result.locations.first()
                    val uid = auth.currentUser?.uid
                    onResult(loc.latitude, loc.longitude)

                    if (saveToDb && uid != null) {
                        val data = mapOf(
                            "lat" to loc.latitude,
                            "lng" to loc.longitude,
                            "accuracy" to loc.accuracy.toDouble(),
                            "at" to System.currentTimeMillis()
                        )
                        db.child("users").child(uid).child("lastLocation").setValue(data)
                            .addOnCompleteListener {
                                if (it.isSuccessful) Toast.makeText(this@MainActivity, "Ubicación guardada.", Toast.LENGTH_SHORT).show()
                                onSaving(false)
                            }
                    } else {
                        onSaving(false)
                    }
                    fused.removeLocationUpdates(this)
                } else {
                    onSaving(false)
                    Toast.makeText(this@MainActivity, "No hay ubicación disponible.", Toast.LENGTH_SHORT).show()
                    onResult(null, null)
                }
            }
        }

        fused.requestLocationUpdates(locationRequest, callback, mainLooper)
    }
}

// Función para calcular distancia (debe estar fuera de la clase)
fun calculateDistance(start: LatLng, end: LatLng): Double {
    val earthRadius = 6371.0 // Radio de la Tierra en kilómetros

    val dLat = Math.toRadians(end.latitude - start.latitude)
    val dLon = Math.toRadians(end.longitude - start.longitude)

    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(start.latitude)) * cos(Math.toRadians(end.latitude)) *
            sin(dLon / 2) * sin(dLon / 2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return earthRadius * c
}