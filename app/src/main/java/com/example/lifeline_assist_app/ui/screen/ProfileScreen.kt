package com.example.lifeline_assist_app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lifeline_assist_app.Routes
import com.example.lifeline_assist_app.ui.theme.LifelineRed
import com.example.lifeline_assist_app.viewModels.ProfileViewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    vm: ProfileViewModel = viewModel()
) {
    val user by vm.user.collectAsState(initial = null)
    var isEditing   by remember { mutableStateOf(false) }
    var editName    by remember { mutableStateOf("") }
    var editPhone   by remember { mutableStateOf("") }
    var editBlood   by remember { mutableStateOf("") }
    var editAllergy by remember { mutableStateOf("") }
    var editNotes   by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        user?.let {
            editName    = it.name
            editPhone   = it.phone
            editBlood   = it.bloodType
            editAllergy = it.allergies
            editNotes   = it.medicalNotes
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Filled.Edit, null)
                        }
                        IconButton(onClick = { showLogoutDialog = true }) {
                            Icon(Icons.Filled.Logout, null, tint = LifelineRed)
                        }
                    }
                }
            )
        },
        bottomBar = { LifelineBottomBar(navController, Routes.PROFILE) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Avatar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(LifelineRed.copy(alpha = 0.15f), CircleShape)
            ) {
                Text(
                    user?.name?.firstOrNull()?.toString() ?: "?",
                    fontSize = 36.sp, fontWeight = FontWeight.Bold, color = LifelineRed
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(user?.email ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(32.dp))

            if (isEditing) {
                // Editable fields
                Text("Personal Information", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(editName, { editName = it }, label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(editPhone, { editPhone = it }, label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
                Text("Medical Information", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(editBlood, { editBlood = it }, label = { Text("Blood Type") },
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(editAllergy, { editAllergy = it }, label = { Text("Allergies") },
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(editNotes, { editNotes = it }, label = { Text("Medical Notes") },
                    modifier = Modifier.fillMaxWidth(), maxLines = 3)
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { isEditing = false }, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            user?.let { u ->
                                vm.updateProfile(u.copy(
                                    name = editName, phone = editPhone,
                                    bloodType = editBlood, allergies = editAllergy,
                                    medicalNotes = editNotes
                                ))
                            }
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = LifelineRed)
                    ) { Text("Save") }
                }
            } else {
                // View mode
                ProfileInfoSection("Personal", listOf(
                    "Name" to (user?.name ?: "—"),
                    "Phone" to (user?.phone ?: "—"),
                    "Email" to (user?.email ?: "—"),
                ))
                Spacer(Modifier.height(16.dp))
                ProfileInfoSection("Medical", listOf(
                    "Blood Type" to (user?.bloodType?.ifBlank { "Not set" } ?: "Not set"),
                    "Allergies"  to (user?.allergies?.ifBlank { "None listed" } ?: "None listed"),
                    "Notes"      to (user?.medicalNotes?.ifBlank { "None" } ?: "None"),
                ))
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }) { Text("Sign Out", color = LifelineRed) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileInfoSection(title: String, fields: List<Pair<String, String>>) {
    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(10.dp))
            fields.forEachIndexed { i, (label, value) ->
                if (i > 0) HorizontalDivider(thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Text(value, style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
