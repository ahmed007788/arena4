package com.arena4.app.ui.screens.battle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arena4.app.data.model.ArenaModel
import com.arena4.app.ui.components.ModelSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BattleScreen(
    onBack: () -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    var modelA by remember { mutableStateOf<ArenaModel?>(null) }
    var modelB by remember { mutableStateOf<ArenaModel?>(null) }
    var showSelector by remember { mutableStateOf(false) }
    var selectorTarget by remember { mutableIntStateOf(0) } // 0 = A, 1 = B

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Battle Mode",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // VS Header
            Text(
                text = "Compare Models",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pick two models and see how they compare",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Model selection cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Model A
                ModelSelectionCard(
                    label = "Model A",
                    model = modelA,
                    onClick = {
                        selectorTarget = 0
                        showSelector = true
                    },
                    modifier = Modifier.weight(1f)
                )

                // VS Divider
                Box(
                    modifier = Modifier.padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Model B
                ModelSelectionCard(
                    label = "Model B",
                    model = modelB,
                    onClick = {
                        selectorTarget = 1
                        showSelector = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Start battle button
            Button(
                onClick = { /* Start battle */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = modelA != null && modelB != null,
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Outlined.SportsEsports, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Start Battle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Responses will appear side by side",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )
        }

        if (showSelector) {
            ModelSelector(
                models = emptyList(), // Will be loaded
                onModelSelected = { model ->
                    if (selectorTarget == 0) modelA = model
                    else modelB = model
                    showSelector = false
                },
                onDismiss = { showSelector = false }
            )
        }
    }
}

@Composable
private fun ModelSelectionCard(
    label: String,
    model: ArenaModel?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(120.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (model != null) {
                Text(
                    text = model.publicName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = model.organization ?: "",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            } else {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select $label",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
