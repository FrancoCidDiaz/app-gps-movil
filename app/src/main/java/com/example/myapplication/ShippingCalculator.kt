package com.example.myapplication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import kotlin.math.*

@Composable
fun ShippingCalculator(
    userLocation: LatLng?,
    depotLocation: LatLng,
    modifier: Modifier = Modifier
) {
    var purchaseAmount by remember { mutableStateOf("") }
    var calculatedDistance by remember { mutableStateOf(0.0) }
    var shippingCost by remember { mutableStateOf(0.0) }

    // Calcular distancia cuando cambia la ubicación
    LaunchedEffect(userLocation) {
        userLocation?.let {
            calculatedDistance = calculateDistance(it, depotLocation)
        }
    }

    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Título
            Text(
                text = "Calculadora de Despacho",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Input del monto de compra
            OutlinedTextField(
                value = purchaseAmount,
                onValueChange = {
                    if (it.isEmpty() || it.toDoubleOrNull() != null) {
                        purchaseAmount = it
                    }
                },
                label = { Text("Monto de compra ($)") },
                leadingIcon = {
                    Icon(Icons.Filled.AttachMoney, contentDescription = "Pesos")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ej: 35000") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para calcular - TEXTO BLANCO
            Button(
                onClick = {
                    val amount = purchaseAmount.toDoubleOrNull() ?: 0.0
                    shippingCost = calculateShippingCost(amount, calculatedDistance)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = purchaseAmount.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.White // Texto blanco
                )
            ) {
                Icon(
                    Icons.Filled.Calculate,
                    contentDescription = "Calcular",
                    tint = Color.White // Ícono blanco
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Calcular Despacho",
                    color = Color.White // Texto blanco
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mostrar resultados
            ResultsSection(
                distance = calculatedDistance,
                purchaseAmount = purchaseAmount,
                shippingCost = shippingCost
            )
        }
    }
}

@Composable
fun ResultsSection(
    distance: Double,
    purchaseAmount: String,
    shippingCost: Double
) {
    val purchaseAmountNum = purchaseAmount.toDoubleOrNull() ?: 0.0
    val totalAmount = purchaseAmountNum + shippingCost

    // Determinar si aplica despacho gratis
    val freeShipping = purchaseAmountNum > 50000

    Column {
        // Información de distancia
        Text(
            text = "📏 Distancia a la bodega: ${"%.2f".format(distance)} km",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Monto de compra
        if (purchaseAmount.isNotEmpty()) {
            Text(
                text = "💰 Monto de compra: $${purchaseAmountNum.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Mostrar resultados solo si se calculó algo
        if (purchaseAmountNum > 0) {
            val finalShipping = if (freeShipping) 0 else shippingCost
            val finalTotal = if (freeShipping) purchaseAmountNum else totalAmount

            // Costo de despacho
            Text(
                text = "🚚 Costo de despacho: $${finalShipping.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                thickness = 1.dp,
                color = Color.LightGray
            )

            // TOTAL
            Text(
                text = "💳 TOTAL A PAGAR: $${finalTotal.toInt()}",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                ),
                modifier = Modifier.padding(top = 8.dp)
            )

            // Regla aplicada
            val rule = when {
                freeShipping -> "DESPACHO GRATIS"
                purchaseAmountNum >= 25000 -> "$150 por kilómetro"
                else -> "$300 por kilómetro"
            }

            Text(
                text = "📋 Regla aplicada: $rule",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

// Función principal de cálculo de costo de despacho
fun calculateShippingCost(purchaseAmount: Double, distanceKm: Double): Double {
    return when {
        purchaseAmount > 50000 -> {
            if (distanceKm <= 20) 0.0 else (distanceKm - 20) * 150
        }
        purchaseAmount >= 25000 -> {
            distanceKm * 150
        }
        else -> {
            distanceKm * 300
        }
    }
}

// Función para mostrar la regla aplicada
fun getShippingRule(purchaseAmount: Double): String {
    return when {
        purchaseAmount > 50000 -> "GRATIS (hasta 20km) + $150/km adicional"
        purchaseAmount >= 25000 -> "$150 por kilómetro"
        else -> "$300 por kilómetro"
    }
}