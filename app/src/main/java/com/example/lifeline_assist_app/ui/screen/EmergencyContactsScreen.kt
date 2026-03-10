package com.example.lifeline_assist_app.ui.screen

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lifeline_assist_app.EmergencyContactEntity
import com.example.lifeline_assist_app.Routes
import com.example.lifeline_assist_app.ui.theme.LifelineRed
import com.example.lifeline_assist_app.ui.theme.LifelineTeal
import com.example.lifeline_assist_app.viewModels.ContactsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyContactsScreen(
    navController: NavHostController,
    vm: ContactsViewModel = viewModel()
) {
    val contacts by vm.contacts.collectAsState()
    var showAddDialog  by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Contacts", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, null) } })
        },
        bottomBar = { LifelineBottomBar(navController, Routes.CONTACTS) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = LifelineRed
            ) { Icon(Icons.Filled.Add, null, tint = Color.White) }
        }
    ) { padding ->
        if (contacts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.PersonAdd, null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))
                    Spacer(Modifier.height(12.dp))
                    Text("No emergency contacts yet",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LifelineRed)) {
                        Text("Add Contact")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(contacts, key = { it.id }) { contact ->
                    ContactCard(
                        contact = contact,
                        onEdit = { editingContact = contact },
                        onDelete = { vm.deleteContact(contact) }
                    )
                }
            }
        }
    }

    // Add dialog
    if (showAddDialog) {
        ContactFormDialog(
            title = "Add Emergency Contact",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, phone, rel, priority ->
                vm.addContact(name, phone, rel, priority)
                showAddDialog = false
            }
        )
    }

    // Edit dialog
    editingContact?.let { c ->
        ContactFormDialog(
            title = "Edit Contact",
            initialName = c.name,
            initialPhone = c.phone,
            initialRel = c.relationship,
            initialPriority = c.priority,
            onDismiss = { editingContact = null },
            onConfirm = { name, phone, rel, priority ->
                vm.updateContact(c.copy(name = name, phone = phone, relationship = rel, priority = priority))
                editingContact = null
            }
        )
    }
}

@Composable
private fun ContactCard(
    contact: EmergencyContactEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .background(LifelineTeal.copy(alpha = 0.15f), CircleShape)
            ) {
                Text(
                    contact.name.firstOrNull()?.toString() ?: "?",
                    fontWeight = FontWeight.Bold, fontSize = 18.sp, color = LifelineTeal
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(contact.name, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge)
                Text(contact.phone, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("${contact.relationship} • Priority ${contact.priority}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, null, tint = LifelineTeal)
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(Icons.Filled.Delete, null, tint = LifelineRed.copy(alpha = 0.7f))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove Contact") },
            text = { Text("Remove ${contact.name} from emergency contacts?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteConfirm = false }) {
                    Text("Remove", color = LifelineRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ContactFormDialog(
    title: String,
    initialName: String = "",
    initialPhone: String = "",
    initialRel: String = "",
    initialPriority: Int = 1,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int) -> Unit
) {
    var name     by remember { mutableStateOf(initialName) }
    var phone    by remember { mutableStateOf(initialPhone) }
    var rel      by remember { mutableStateOf(initialRel) }
    var priority by remember { mutableStateOf(initialPriority.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, null) }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone") },
                    leadingIcon = { Icon(Icons.Filled.Phone, null) }, singleLine = true)
                OutlinedTextField(rel, { rel = it }, label = { Text("Relationship") },
                    leadingIcon = { Icon(Icons.Filled.PeopleAlt, null) }, singleLine = true)
                OutlinedTextField(priority, { priority = it.filter(Char::isDigit) },
                    label = { Text("Priority (1 = highest)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name, phone, rel, priority.toIntOrNull() ?: 1)
                },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = LifelineRed)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}