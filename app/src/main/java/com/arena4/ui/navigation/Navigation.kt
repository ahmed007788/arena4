package com.arena4.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arena4.ui.auth.AuthScreen
import com.arena4.ui.auth.AuthViewModel
import com.arena4.ui.battle.BattleScreen
import com.arena4.ui.chat.ChatScreen
import com.arena4.ui.codearena.CodeArenaScreen
import com.arena4.ui.home.HomeScreen
import com.arena4.ui.agent.AgentScreen
import com.arena4.ui.leaderboard.LeaderboardScreen
import com.arena4.ui.settings.SettingsScreen
import com.arena4.ui.sidebyside.SideBySideScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Outlined.Home)
    data object Battle : Screen("battle", "Battle", Icons.Outlined.SportsKabaddi)
    data object Chat : Screen("chat/{modelId}", "Chat", Icons.Outlined.Chat)
    data object DirectChat : Screen("direct", "Direct Chat", Icons.Outlined.Forum)
    data object SideBySide : Screen("sidebyside", "Side by Side", Icons.Outlined.Compare)
    data object CodeArena : Screen("codearena", "Code Arena", Icons.Outlined.Code)
    data object Agent : Screen("agent", "Agent Mode", Icons.Outlined.SmartToy)
    data object Leaderboard : Screen("leaderboard", "Leaderboard", Icons.Outlined.Leaderboard)
    data object Settings : Screen("settings", "Settings", Icons.Outlined.Settings)
    data object Auth : Screen("auth", "Sign In", Icons.Outlined.Login)
}

data class SidebarItem(
    val screen: Screen,
    val badge: String? = null
)

val sidebarItems = listOf(
    SidebarItem(Screen.Home),
    SidebarItem(Screen.Battle),
    SidebarItem(Screen.DirectChat),
    SidebarItem(Screen.SideBySide),
    SidebarItem(Screen.CodeArena),
    SidebarItem(Screen.Agent),
    SidebarItem(Screen.Leaderboard),
)

val bottomItems = listOf(
    SidebarItem(Screen.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showSidebar = currentRoute != Screen.Auth.route

    if (!isLoggedIn && currentRoute != Screen.Auth.route) {
        LaunchedEffect(Unit) {
            navController.navigate(Screen.Auth.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    if (showSidebar) {
        ArenaSidebarLayout(
            navController = navController,
            currentRoute = currentRoute,
            onLogout = {
                authViewModel.logout()
                navController.navigate(Screen.Auth.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    } else {
        NavHost(
            navController = navController,
            startDestination = Screen.Auth.route
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ArenaSidebarLayout(
    navController: NavHostController,
    currentRoute: String?,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(280.dp)
            ) {
                SidebarContent(
                    currentRoute = currentRoute,
                    onItemClick = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onLogout = onLogout
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (currentRoute != Screen.Home.route) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = getScreenTitle(currentRoute),
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { /* open drawer */ }) {
                                Icon(Icons.Outlined.Menu, contentDescription = "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.screen.icon, contentDescription = item.screen.title) },
                            label = { Text(item.screen.title, style = MaterialTheme.typography.labelSmall) },
                            selected = currentRoute == item.screen.route,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        onNavigateToMode = { screen ->
                            navController.navigate(screen.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(Screen.Battle.route) {
                    BattleScreen()
                }
                composable(
                    Screen.Chat.route,
                    arguments = listOf(navArgument("modelId") { type = NavType.StringType })
                ) {
                    ChatScreen()
                }
                composable(Screen.DirectChat.route) {
                    ChatScreen(modelId = null)
                }
                composable(Screen.SideBySide.route) {
                    SideBySideScreen()
                }
                composable(Screen.CodeArena.route) {
                    CodeArenaScreen()
                }
                composable(Screen.Agent.route) {
                    AgentScreen()
                }
                composable(Screen.Leaderboard.route) {
                    LeaderboardScreen()
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(onLogout = onLogout)
                }
            }
        }
    }
}

@Composable
fun SidebarContent(
    currentRoute: String?,
    onItemClick: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        // Logo
        Row(
            modifier = Modifier.padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "▲",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Arena4",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(16.dp))

        // Main items
        sidebarItems.forEach { item ->
            NavigationDrawerItem(
                icon = { Icon(item.screen.icon, contentDescription = null) },
                label = {
                    Row {
                        Text(item.screen.title)
                        if (item.badge != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Badge { Text(item.badge) }
                        }
                    }
                },
                selected = currentRoute == item.screen.route,
                onClick = { onItemClick(item.screen) },
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Bottom items
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(8.dp))

        bottomItems.forEach { item ->
            NavigationDrawerItem(
                icon = { Icon(item.screen.icon, contentDescription = null) },
                label = { Text(item.screen.title) },
                selected = currentRoute == item.screen.route,
                onClick = { onItemClick(item.screen) },
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(8.dp))

        // Logout
        NavigationDrawerItem(
            icon = { Icon(Icons.Outlined.Logout, contentDescription = null) },
            label = { Text("Sign Out") },
            selected = false,
            onClick = onLogout,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}

private fun getScreenTitle(route: String?): String {
    return when (route) {
        Screen.Battle.route -> "Battle Mode"
        Screen.DirectChat.route -> "Direct Chat"
        Screen.SideBySide.route -> "Side by Side"
        Screen.CodeArena.route -> "Code Arena"
        Screen.Agent.route -> "Agent Mode"
        Screen.Leaderboard.route -> "Leaderboard"
        Screen.Settings.route -> "Settings"
        else -> "Arena4"
    }
}
