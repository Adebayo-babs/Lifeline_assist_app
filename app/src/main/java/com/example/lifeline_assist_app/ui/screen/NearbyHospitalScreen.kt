package com.example.lifeline_assist_app.ui.screen

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lifeline_assist_app.NearbyLocationEntity
import com.example.lifeline_assist_app.Routes
import com.example.lifeline_assist_app.ui.theme.LifelineRed
import com.example.lifeline_assist_app.ui.theme.LifelineTeal
import com.example.lifeline_assist_app.viewModels.NearbyViewModel
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyHospitalScreen(
    navController: NavHostController,
    vm: NearbyViewModel = viewModel()
) {
    val context    = LocalContext.current
    val locations  by vm.locations.collectAsState()
    val isLoading  by vm.isLoading.collectAsState()
    val error      by vm.error.collectAsState()
    var typeFilter by remember { mutableStateOf("ALL") }

    val displayed = if (typeFilter == "ALL") locations
    else locations.filter { it.type == typeFilter }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchUserLocationAndLoad(context, vm)
        } else {
            Toast.makeText(context, "Location permission needed.", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        permLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Medical Facilities", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                },
                actions = {
                    IconButton(onClick = { fetchUserLocationAndLoad(context, vm) }) {
                        Icon(Icons.Filled.Refresh, null)
                    }
                }
            )
        },
        bottomBar = { LifelineBottomBar(navController, Routes.NEARBY) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            // Filter chips — always visible
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "HOSPITAL", "CLINIC", "PHARMACY").forEach { type ->
                    item {
                        FilterChip(
                            selected = typeFilter == type,
                            onClick = { typeFilter = type },
                            label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LifelineTeal,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Content area — switch between loading / error / empty / list
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {

                    isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = LifelineTeal)
                            Spacer(Modifier.height(12.dp))
                            Text("Finding nearby facilities…")
                        }
                    }

                    error != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                Icons.Filled.ErrorOutline, null,
                                modifier = Modifier.size(56.dp),
                                tint = LifelineRed
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                error ?: "Unknown error",
                                textAlign = TextAlign.Center,
                                color = LifelineRed
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { fetchUserLocationAndLoad(context, vm) },
                                colors = ButtonDefaults.buttonColors(containerColor = LifelineTeal)
                            ) { Text("Retry") }
                        }
                    }

                    displayed.isEmpty() -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.LocalHospital, null,
                                modifier = Modifier.size(72.dp),
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No facilities found nearby",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { fetchUserLocationAndLoad(context, vm) },
                                colors = ButtonDefaults.buttonColors(containerColor = LifelineTeal)
                            ) { Text("Search Again") }
                        }
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayed, key = { it.placeId }) { loc ->
                                NearbyLocationCard(loc, context)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Gets the device location then triggers the Places search
private fun fetchUserLocationAndLoad(context: Context, vm: NearbyViewModel) {
    try {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                vm.fetchNearbyPlaces(context, location.latitude, location.longitude)
            } else {
                Toast.makeText(context, "Could not get location. Make sure GPS is on.", Toast.LENGTH_LONG).show()
            }
        }
    } catch (e: SecurityException) {
        Toast.makeText(context, "Location permission denied.", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun NearbyLocationCard(
    loc: NearbyLocationEntity,
    context: Context
) {
    val iconColor = when (loc.type) {
        "HOSPITAL" -> LifelineRed
        "CLINIC"   -> LifelineTeal
        else       -> Color(0xFF7B1FA2)
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(46.dp).background(iconColor.copy(0.12f), CircleShape)
            ) {
                Icon(Icons.Filled.LocalHospital, null, tint = iconColor)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(loc.name, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge)
                Text(loc.address, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), maxLines = 2)
                if (loc.distanceKm > 0.0)
                    Text("${"%.1f".format(loc.distanceKm)} km away",
                        style = MaterialTheme.typography.bodySmall,
                        color = iconColor, fontWeight = FontWeight.Medium)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Navigate button
                IconButton(onClick = {
                    val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${loc.latitude},${loc.longitude}")
                    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                    try {
                        context.startActivity(mapIntent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, "No maps app found on this device.", Toast.LENGTH_SHORT).show()
                    }
                }) { Icon(Icons.Filled.Directions, null, tint = LifelineTeal) }
                // Call button
                if (loc.phone.isNotBlank()) {
                    IconButton(onClick = {
                        try {
                            val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${loc.phone}"))
                            context.startActivity(callIntent)
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(context, "No phone app found on this device.", Toast.LENGTH_SHORT).show()
                        }
                    }) { Icon(Icons.Filled.Call, null, tint = LifelineRed) }
                }
            }
        }
    }
}