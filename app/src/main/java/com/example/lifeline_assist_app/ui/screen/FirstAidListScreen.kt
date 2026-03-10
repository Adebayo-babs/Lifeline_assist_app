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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lifeline_assist_app.FirstAidGuideEntity
import com.example.lifeline_assist_app.Routes
import com.example.lifeline_assist_app.ui.theme.LifelineRed
import com.example.lifeline_assist_app.ui.theme.LifelineTeal
import com.example.lifeline_assist_app.viewModels.FirstAidViewModel
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirstAidListScreen(
    navController: NavHostController,
    vm: FirstAidViewModel = viewModel()
) {
    val guides       by vm.guides.collectAsState()
    val categories   by vm.categories.collectAsState()
    val searchQuery  by vm.searchQuery.collectAsState()
    var selectedCat  by remember { mutableStateOf("All") }

    val displayed = if (selectedCat == "All") guides
    else guides.filter { it.category == selectedCat }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "First Aid Guides",
                        fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                }
            )
        },
        bottomBar = { LifelineBottomBar(navController, Routes.FIRST_AID_LIST) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { vm.setSearchQuery(it) },
                placeholder = { Text("Search symptoms or condition…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank())
                        IconButton(onClick = { vm.setSearchQuery("") }) {
                            Icon(Icons.Filled.Close, null)
                        }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement =  Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                val allCats = listOf("All") + categories
                items(allCats) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LifelineRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (displayed.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.SearchOff, null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                        Spacer(Modifier.height(8.dp))
                        Text("No guides found", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayed, key = { it.id }) { guide ->
                        FirstAidGuideCard(guide) {
                            navController.navigate(Routes.firstAidDetail(guide.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirstAidGuideCard(guide: FirstAidGuideEntity, onClick: () -> Unit) {
    val severityColor = when (guide.severity) {
        "HIGH"   -> LifelineRed
        "MEDIUM" -> Color(0xFFF57C00)
        else     -> LifelineTeal
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Severity indicator bar
            Box(
                Modifier
                    .width(4.dp)
                    .height(50.dp)
                    .background(severityColor, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(guide.title, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(4.dp))
                Text(guide.category, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Spacer(Modifier.width(8.dp))
            // Offline badge
            if (guide.isOfflineAvailable) {
                Icon(Icons.Filled.WifiOff, null,
                    tint = LifelineTeal, modifier = Modifier.size(18.dp))
            }
            Icon(Icons.Filled.ChevronRight, null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirstAidDetailScreen(
    navController: NavHostController,
    guideId: Int,
    vm: FirstAidViewModel = viewModel()
) {
    LaunchedEffect(guideId) { vm.loadGuide(guideId) }
    val guide by vm.selectedGuide.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(guide?.title ?: "First Aid", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LifelineRed,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        guide?.let { g ->
            val steps = remember(g.steps) {
                try {
                    val arr = JSONArray(g.steps)
                    (0 until arr.length()).map { arr.getString(it) }
                } catch (e: Exception) { emptyList() }
            }
            val symptoms = g.symptoms.split("|").filter { it.isNotBlank() }

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Severity chip
                val severityColor = when (g.severity) {
                    "HIGH"   -> LifelineRed
                    "MEDIUM" -> Color(0xFFF57C00)
                    else     -> LifelineTeal
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("${g.severity} SEVERITY", fontSize = 11.sp) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = severityColor.copy(alpha = 0.1f),
                            labelColor = severityColor
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    SuggestionChip(
                        onClick = {},
                        label = { Text(g.category, fontSize = 11.sp) }
                    )
                    if (g.isOfflineAvailable) {
                        Spacer(Modifier.width(8.dp))
                        SuggestionChip(
                            onClick = {},
                            label = { Text("Available Offline", fontSize = 11.sp) },
                            icon = { Icon(Icons.Filled.WifiOff, null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Symptoms section
                if (symptoms.isNotEmpty()) {
                    Text("⚠️  Symptoms to Look For",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            symptoms.forEach { symptom ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Circle, null,
                                        tint = Color(0xFFF57C00), modifier = Modifier.size(8.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(symptom.replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // Steps section
                Text("🩺  Step-by-Step Guide",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                steps.forEachIndexed { index, step ->
                    StepCard(stepNumber = index + 1, text = step)
                    Spacer(Modifier.height(10.dp))
                }

                Spacer(Modifier.height(24.dp))
                // Emergency call reminder
                Card(
                    colors = CardDefaults.cardColors(containerColor = LifelineRed.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Phone, null, tint = LifelineRed)
                        Spacer(Modifier.width(12.dp))
                        Text("For life-threatening emergencies, always call your local emergency number immediately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LifelineRed)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LifelineRed)
        }
    }
}

@Composable
private fun StepCard(stepNumber: Int, text: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .background(LifelineRed, CircleShape)
            ) {
                Text("$stepNumber", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterVertically))
        }
    }
}