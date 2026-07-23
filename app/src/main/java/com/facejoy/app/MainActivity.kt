package com.facejoy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.facejoy.app.ui.screens.*
import com.facejoy.app.ui.theme.DarkSurface
import com.facejoy.app.ui.theme.FaceJoyTheme
import com.facejoy.app.ui.theme.NeonCyan
import com.facejoy.app.ui.theme.TextMuted
import com.facejoy.app.ui.theme.VoidBlack
import com.facejoy.app.ui.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Splash : Screen("splash", "Splash", Icons.Default.AutoAwesome)
    object Home : Screen("home", "Live Studio", Icons.Default.AutoAwesome)
    object Reveal : Screen("reveal", "Reveal", Icons.Default.AutoAwesome)
    object Gallery : Screen("gallery", "My Avatars", Icons.Default.Collections)
    object Wallet : Screen("wallet", "Credits", Icons.Default.ElectricBolt)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FaceJoyTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Splash.route

                val bottomNavItems = listOf(
                    Screen.Home,
                    Screen.Gallery,
                    Screen.Wallet
                )

                val showBottomBar = currentRoute != Screen.Splash.route

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = DarkSurface,
                                tonalElevation = 8.dp
                            ) {
                                bottomNavItems.forEach { screen ->
                                    val selected = currentRoute == screen.route
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                imageVector = screen.icon,
                                                contentDescription = screen.title,
                                                tint = if (selected) NeonCyan else TextMuted
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = screen.title,
                                                color = if (selected) NeonCyan else TextMuted,
                                                fontSize = 11.sp
                                            )
                                        },
                                        selected = selected,
                                        onClick = {
                                            if (currentRoute != screen.route) {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = VoidBlack
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Splash.route
                        ) {
                            composable(Screen.Splash.route) {
                                GalXSplashScreen(
                                    onSplashComplete = {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(Screen.Splash.route) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Screen.Home.route) {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToReveal = { navController.navigate(Screen.Reveal.route) },
                                    onNavigateToWallet = { navController.navigate(Screen.Wallet.route) },
                                    onNavigateToGallery = { navController.navigate(Screen.Gallery.route) }
                                )
                            }
                            composable(Screen.Reveal.route) {
                                RevealScreen(
                                    viewModel = viewModel,
                                    onNavigateToGallery = { navController.navigate(Screen.Gallery.route) }
                                )
                            }
                            composable(Screen.Gallery.route) {
                                GalleryScreen(
                                    viewModel = viewModel,
                                    onNavigateToStudio = { navController.navigate(Screen.Home.route) }
                                )
                            }
                            composable(Screen.Wallet.route) {
                                WalletScreen(viewModel = viewModel)
                            }
                            composable(Screen.Settings.route) {
                                SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
