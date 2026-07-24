package com.arena4.app.ui.screens.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arena4.app.data.model.ArenaModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    onBack: () -> Unit,
    onModelClick: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Text", "Code", "Image", "Agent")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Leaderboard", fontWeight = FontWeight.SemiBold)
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
        ) {
            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Leaderboard content
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                item {
                    Text(
                        text = "${tabs[selectedTab]} Arena",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Community-powered model rankings",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Top 3
                items(getDummyLeaderboard(selectedTab).take(3)) { entry ->
                    TopLeaderboardCard(
                        rank = entry.rank,
                        name = entry.name,
                        org = entry.org,
                        score = entry.score,
                        isTop3 = true
                    )
                }

                // Divider
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Rest
                items(getDummyLeaderboard(selectedTab).drop(3)) { entry ->
                    LeaderboardRow(
                        rank = entry.rank,
                        name = entry.name,
                        org = entry.org,
                        score = entry.score,
                        onClick = { onModelClick(entry.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopLeaderboardCard(
    rank: Int,
    name: String,
    org: String,
    score: Double,
    isTop3: Boolean
) {
    val medalColors = listOf(Color(0xFFFFD700), Color(0xFFC0C0C0), Color(0xFFCD7F32))
    val medalColor = medalColors.getOrElse(rank - 1) { MaterialTheme.colorScheme.primary }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = medalColor.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(medalColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = org,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Text(
                text = score.toInt().toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    name: String,
    org: String,
    score: Double,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.width(48.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = org,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Text(
                text = score.toInt().toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val org: String,
    val score: Double
)

private fun getDummyLeaderboard(tabIndex: Int): List<LeaderboardEntry> {
    val entries = when (tabIndex) {
        0 -> listOf(
            LeaderboardEntry(1, "Claude Opus 4.6 (Thinking)", "Anthropic", 1502.0),
            LeaderboardEntry(2, "Claude Opus 4.6", "Anthropic", 1500.0),
            LeaderboardEntry(3, "Gemini 3.1 Pro Preview", "Google", 1494.0),
            LeaderboardEntry(4, "Grok 4.20 Beta1", "xAI", 1492.0),
            LeaderboardEntry(5, "Gemini 3 Pro", "Google", 1487.0),
            LeaderboardEntry(6, "GPT-5.4 High", "OpenAI", 1486.0),
            LeaderboardEntry(7, "Grok 4.20 Beta Reasoning", "xAI", 1483.0),
            LeaderboardEntry(8, "GPT-5.2 Chat", "OpenAI", 1480.0),
            LeaderboardEntry(9, "Gemini 3 Flash", "Google", 1475.0),
            LeaderboardEntry(10, "Claude Opus 4.5 (Thinking)", "Anthropic", 1474.0),
            LeaderboardEntry(11, "DeepSeek V5", "DeepSeek", 1468.0),
            LeaderboardEntry(12, "Mistral Large 4", "Mistral AI", 1462.0),
        )
        1 -> listOf(
            LeaderboardEntry(1, "Claude Opus 4.6", "Anthropic", 1547.0),
            LeaderboardEntry(2, "Claude Opus 4.6 (Thinking)", "Anthropic", 1547.0),
            LeaderboardEntry(3, "Claude Sonnet 4.6", "Anthropic", 1521.0),
            LeaderboardEntry(4, "Claude Opus 4.5 (Thinking)", "Anthropic", 1490.0),
            LeaderboardEntry(5, "Claude Opus 4.5", "Anthropic", 1467.0),
            LeaderboardEntry(6, "GPT-5.4 High", "OpenAI", 1458.0),
            LeaderboardEntry(7, "Gemini 3.1 Pro Preview", "Google", 1456.0),
            LeaderboardEntry(8, "MiniMax M2.7", "MiniMax", 1452.0),
            LeaderboardEntry(9, "GLM-5", "Zhipu AI", 1448.0),
            LeaderboardEntry(10, "DeepSeek Coder V3", "DeepSeek", 1442.0),
        )
        2 -> listOf(
            LeaderboardEntry(1, "Gemini 3 Pro Vision", "Google", 1520.0),
            LeaderboardEntry(2, "GPT-5 Vision", "OpenAI", 1510.0),
            LeaderboardEntry(3, "Claude Opus 4.6 Vision", "Anthropic", 1505.0),
            LeaderboardEntry(4, "Grok 4.20 Vision", "xAI", 1495.0),
            LeaderboardEntry(5, "DALL-E 5", "OpenAI", 1488.0),
            LeaderboardEntry(6, "Midjourney 7", "Midjourney", 1480.0),
            LeaderboardEntry(7, "Stable Diffusion 4", "Stability AI", 1470.0),
        )
        3 -> listOf(
            LeaderboardEntry(1, "Claude Opus 4.6 Agent", "Anthropic", 1580.0),
            LeaderboardEntry(2, "Gemini 3 Pro Agent", "Google", 1565.0),
            LeaderboardEntry(3, "GPT-5.4 Agent", "OpenAI", 1550.0),
            LeaderboardEntry(4, "Claude Sonnet 4.6 Agent", "Anthropic", 1540.0),
            LeaderboardEntry(5, "Grok 4.20 Agent", "xAI", 1525.0),
        )
        else -> emptyList()
    }
    return entries
}
