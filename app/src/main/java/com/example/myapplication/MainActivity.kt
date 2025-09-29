package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : ComponentActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseDatabase.getInstance().reference }
    private val fused by lazy { LocationServices.getFusedLocationProviderClient(this) }

    // launcher para pedir permisos de ubicación en tiempo de ejecución
    private val requestLocPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        val fine = granted[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            updateLocation(saveToDb = true)
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val user = auth.currentUser
        val nameFromDb = mutableStateOf<String?>(null) // por si luego quieres leer 'name' de /users/{uid}

        setContent {
            MyApplicationTheme {
                val email = user?.email.orEmpty()
                val name = remember { mutableStateOf(user?.displayName ?: (nameFromDb.value ?: "Usuario")) }
                val lat = remember { mutableStateOf<Double?>(null) }
                val lng = remember { mutableStateOf<Double?>(null) }
                val saving = remember { mutableStateOf(false) }

                // Al entrar, intenta guardar la ubicación automáticamente
                LaunchedEffect(Unit) {
                    updateLocation(
                        saveToDb = true,
                        onResult = { la, lo ->
                            lat.value = la; lng.value = lo
                        },
                        onSaving = { saving.value = it }
                    )
                }

                Box(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("¡Hola!", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Text("Nombre: ${name.value}")
                        Text("Correo: $email")

                        Spacer(Modifier.height(16.dp))
                        Text("Ubicación actual:")
                        Text("Lat: ${lat.value ?: "-"}  |  Lng: ${lng.value ?: "-"}")

                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                updateLocation(
                                    saveToDb = true,
                                    onResult = { la, lo -> lat.value = la; lng.value = lo },
                                    onSaving = { saving.value = it }
                                )
                            },
                            enabled = !saving.value
                        ) {
                            Text(if (saving.value) "Guardando..." else "Actualizar ubicación")
                        }
                    }
                }
            }
        }
    }

    /**
     * Obtiene la última ubicación disponible (o solicita permisos) y, si saveToDb=true,
     * la guarda en /users/{uid}/lastLocation { lat, lng, accuracy?, at }.
     */
    private fun updateLocation(
        saveToDb: Boolean,
        onResult: (Double?, Double?) -> Unit = { _, _ -> },
        onSaving: (Boolean) -> Unit = {}
    ) {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        val hasPermission = fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            requestLocPermission.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
            return
        }

        onSaving(true)
        fused.lastLocation
            .addOnSuccessListener { loc ->
                val uid = auth.currentUser?.uid
                if (loc == null || uid == null) {
                    onSaving(false)
                    Toast.makeText(this, "No hay ubicación disponible.", Toast.LENGTH_SHORT).show()
                    onResult(null, null)
                    return@addOnSuccessListener
                }

                val lat = loc.latitude
                val lng = loc.longitude
                onResult(lat, lng)

                if (!saveToDb) {
                    onSaving(false)
                    return@addOnSuccessListener
                }

                val data = mapOf(
                    "lat" to lat,
                    "lng" to lng,
                    "accuracy" to (loc.accuracy.toDouble()),
                    "at" to System.currentTimeMillis()
                )
                db.child("users").child(uid).child("lastLocation").setValue(data)
                    .addOnCompleteListener { t ->
                        onSaving(false)
                        if (t.isSuccessful) {
                            Toast.makeText(this, "Ubicación guardada.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, t.exception?.localizedMessage ?: "No se guardó ubicación.", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
            .addOnFailureListener {
                onSaving(false)
                Toast.makeText(this, it.localizedMessage ?: "Error obteniendo ubicación.", Toast.LENGTH_SHORT).show()
                onResult(null, null)
            }
    }
}
