package com.example.lifeline_assist_app.ui.screen

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lifeline_assist_app.Routes
import com.example.lifeline_assist_app.ui.theme.LifelineRed
import com.example.lifeline_assist_app.ui.theme.LifelineTeal
import com.example.lifeline_assist_app.viewModels.AuthViewModel
import com.example.lifeline_assist_app.viewModels.HomeViewModel


data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

@Composable
fun HomeScreen(
    navController: NavHostController,
    vm: HomeViewModel = viewModel()
)
{
    val user by vm.currentUser.collectAsState(initial = null)
    val contactCount by vm.contactCount.collectAsState(initial = 0)

    Scaffold(
        bottomBar = { LifelineBottomBar(navController, Routes.HOME) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // Greeting
            Text("Hello, ${user?.name?.split(" ")?.firstOrNull() ?: "there"} 👋",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Stay prepared. Stay safe.",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

            Spacer(Modifier.height(24.dp))

            // BIG SOS Button
            SosButton(onClick = { navController.navigate(Routes.SOS) })

            Spacer(Modifier.height(24.dp))

            // Quick action grid
            Text("Quick Actions", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.MedicalServices,
                    title = "First Aid",
                    subtitle = "Guides & tips",
                    color = LifelineTeal,
                    onClick = { navController.navigate(Routes.FIRST_AID_LIST) }
                )
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Contacts,
                    title = "Contacts",
                    subtitle = "$contactCount saved",
                    color = Color(0xFF7B1FA2),
                    onClick = { navController.navigate(Routes.CONTACTS) }
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.LocalHospital,
                    title = "Nearby",
                    subtitle = "Hospitals & clinics",
                    color = Color(0xFFF57C00),
                    onClick = { navController.navigate(Routes.NEARBY) }
                )
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.History,
                    title = "SOS History",
                    subtitle = "Past alerts",
                    color = Color(0xFF0288D1),
                    onClick = { navController.navigate(Routes.SOS_HISTORY) }
                )
            }

            Spacer(Modifier.height(24.dp))

            // Warning if no contacts
            if (contactCount == 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            null,
                            tint = Color(0xFFF57C00)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("No Emergency Contacts", fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium)
                            Text("Add contacts so SOS alerts can reach someone.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(
                icon,
                null,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun SosButton(onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Pulse ring
        Box(
            Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(LifelineRed.copy(alpha = 0.15f))
        )
        Button(
            onClick = onClick,
            modifier = Modifier.size(130.dp).clip(CircleShape),
            colors = ButtonDefaults.buttonColors(containerColor = LifelineRed),
            shape = CircleShape
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Notifications, null,
                    tint = Color.White, modifier = Modifier.size(36.dp))
                Text("SOS", color = Color.White, fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun LifelineBottomBar(navController: NavHostController, currentRoute: String) {
    val items = listOf(
        BottomNavItem(Routes.HOME,           Icons.Filled.Home,          "Home"),
        BottomNavItem(Routes.FIRST_AID_LIST, Icons.Filled.MedicalServices,"First Aid"),
        BottomNavItem(Routes.SOS,            Icons.Filled.Notifications,  "SOS"),
        BottomNavItem(Routes.CONTACTS,       Icons.Filled.Contacts,       "Contacts"),
        BottomNavItem(Routes.PROFILE,        Icons.Filled.Person,         "Profile")
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route)
                        navController.navigate(item.route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                },
                icon = { Icon(item.icon, null) },
                label = { Text(item.label) }
            )
        }
    }
}