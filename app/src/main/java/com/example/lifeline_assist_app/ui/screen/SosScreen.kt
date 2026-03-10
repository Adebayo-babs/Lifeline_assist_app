package com.example.lifeline_assist_app.ui.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lifeline_assist_app.Routes
import com.example.lifeline_assist_app.SosLogEntity
import com.example.lifeline_assist_app.SosViewModel
import com.example.lifeline_assist_app.ui.theme.LifelineRed
import com.example.lifeline_assist_app.ui.theme.LifelineTeal
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosScreen(
    navController: NavHostController,
    vm: SosViewModel = viewModel()
) {
    val context    = LocalContext.current
    val sosState   by vm.sosState.collectAsState()
    val scope      = rememberCoroutineScope()

    // Permission launchers
    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val smsGranted  = permissions[Manifest.permission.SEND_SMS] == true
        if (fineGranted && smsGranted) {
            scope.launch { triggerSos(context, vm) }
        } else {
            Toast.makeText(context, "Location and SMS permissions are required for SOS.", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOS Alert", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            null,
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LifelineRed)
            )
        },
        bottomBar = { LifelineBottomBar(navController, Routes.SOS) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
        ) {

            when (val state = sosState) {

                is SosViewModel.SosState.Idle -> {
                    Text("Emergency?", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text(
                        "Tap the SOS button to instantly send your GPS location to all emergency contacts via SMS.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(16.dp))
                    SosButton(onClick = {
                        locationPermLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.SEND_SMS
                            )
                        )
                    })
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { navController.navigate(Routes.SOS_HISTORY) }) {
                        Icon(Icons.Filled.History, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("View SOS History")
                    }
                }

                is SosViewModel.SosState.Locating -> {
                    CircularProgressIndicator(color = LifelineRed, modifier = Modifier.size(56.dp))
                    Text("Getting your location…", fontWeight = FontWeight.Medium)
                }

                is SosViewModel.SosState.Sending -> {
                    CircularProgressIndicator(color = LifelineRed, modifier = Modifier.size(56.dp))
                    Text("Sending alerts…", fontWeight = FontWeight.Medium)
                }

                is SosViewModel.SosState.Sent -> {
                    Icon(Icons.Filled.CheckCircle, null,
                        tint = LifelineTeal, modifier = Modifier.size(80.dp))
                    Text("SOS Sent!", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = LifelineTeal)
                    Text(
                        "Alert sent to ${state.contactCount} contact(s) with your live GPS location.",
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = { vm.resetState() },
                        colors = ButtonDefaults.buttonColors(containerColor = LifelineRed)) {
                        Text("Done")
                    }
                }

                is SosViewModel.SosState.Error -> {
                    Icon(Icons.Filled.ErrorOutline, null,
                        tint = LifelineRed, modifier = Modifier.size(64.dp))
                    Text(state.message, textAlign = TextAlign.Center, color = LifelineRed)
                    Button(onClick = { vm.resetState() }) { Text("Try Again") }
                }
            }
        }
    }
}

/** Obtains location and sends SMS to all saved emergency contacts */
private suspend fun triggerSos(context: Context, vm: SosViewModel) {
    try {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val cancellationToken = CancellationTokenSource()

        val location = fusedClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationToken.token
        ).await()

        if (location == null) {
            // Fall back to last known
            val last = fusedClient.lastLocation.await()
            if (last != null) {
                sendSosMessages(context, vm, last.latitude, last.longitude)
            } else {
                Toast.makeText(context, "Could not get location. Please enable GPS.", Toast.LENGTH_LONG).show()
            }
            return
        }

        sendSosMessages(context, vm, location.latitude, location.longitude)

    } catch (e: SecurityException) {
        Toast.makeText(context, "Location permission denied.", Toast.LENGTH_SHORT).show()
    }
}

private suspend fun sendSosMessages(context: Context, vm: SosViewModel, lat: Double, lng: Double) {
    val contacts = vm.getEmergencyContacts()

    if (contacts.isEmpty()) {
        Toast.makeText(context, "No emergency contacts saved. Add contacts first.", Toast.LENGTH_LONG).show()
        return
    }

    val mapsLink = "https://maps.google.com/?q=$lat,$lng"
    val message  = "🚨 EMERGENCY SOS from Lifeline Assist!\n" +
            "I need immediate help. My current location:\n$mapsLink\n" +
            "Please contact me or emergency services right away."

    @Suppress("DEPRECATION")
    val smsManager = SmsManager.getDefault()
    var sentCount = 0

    contacts.forEach { contact ->
        try {
            smsManager.sendTextMessage(contact.phone, null, message, null, null)
            sentCount++
        } catch (e: Exception) {
            // Log failed send per contact
        }
    }

    vm.recordSosEvent(lat, lng, sentCount)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosHistoryScreen(navController: NavHostController, vm: SosViewModel = viewModel()) {
    val logs by vm.sosHistory.collectAsState(initial = emptyList())
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOS History", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        if (logs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.History, null, Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))
                    Spacer(Modifier.height(8.dp))
                    Text("No SOS alerts sent yet",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(logs, key = { it.id }) { log ->
                    SosLogCard(log, dateFormat)
                }
            }
        }
    }
}


@Composable
private fun SosLogCard(log: SosLogEntity, dateFormat: SimpleDateFormat) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(LifelineRed.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Filled.Notifications, null, tint = LifelineRed)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(dateFormat.format(Date(log.timestamp)), fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium)
                Text("${log.contactsNotified} contact(s) notified",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                if (log.address.isNotBlank()) {
                    Text(log.address, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1)
                }
            }
            // View on map
            IconButton(onClick = {
                val uri = Uri.parse("https://maps.google.com/?q=${log.latitude},${log.longitude}")
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }) {
                Icon(Icons.Filled.Map, null, tint = LifelineTeal)
            }
        }
    }
}