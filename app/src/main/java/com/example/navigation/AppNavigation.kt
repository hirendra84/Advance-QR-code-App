package com.example.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.Dock
import com.example.ui.components.DockItem
import com.example.ui.screens.*
import com.example.viewmodel.ScanViewModel

object Screens {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val SCANNER = "scanner"
    const val GALLERY = "gallery"
    const val PROCESSING = "processing"
    const val RESULT = "result"
    const val HISTORY = "history"
    const val EXPORT = "export"
    const val SETTINGS = "settings"
    const val PROFILE = "profile"
}

@Composable
fun AppNavigation(
    viewModel: ScanViewModel,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screens.SPLASH

    val primaryRoutes = listOf(Screens.DASHBOARD, Screens.SCANNER, Screens.HISTORY, Screens.SETTINGS)
    val showDock = currentRoute in primaryRoutes

    Scaffold(
        bottomBar = {
            if (showDock) {
                val dockItems = listOf(
                    DockItem(
                        icon = Icons.Filled.Home,
                        label = "Home",
                        onClick = {
                            if (currentRoute != Screens.DASHBOARD) {
                                navController.navigate(Screens.DASHBOARD) {
                                    popUpTo(Screens.DASHBOARD) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                        route = Screens.DASHBOARD
                    ),
                    DockItem(
                        icon = Icons.Filled.QrCodeScanner,
                        label = "Scan",
                        onClick = {
                            if (currentRoute != Screens.SCANNER) {
                                navController.navigate(Screens.SCANNER) {
                                    popUpTo(Screens.DASHBOARD)
                                    launchSingleTop = true
                                }
                            }
                        },
                        route = Screens.SCANNER
                    ),
                    DockItem(
                        icon = Icons.Filled.History,
                        label = "History",
                        onClick = {
                            if (currentRoute != Screens.HISTORY) {
                                navController.navigate(Screens.HISTORY) {
                                    popUpTo(Screens.DASHBOARD)
                                    launchSingleTop = true
                                }
                            }
                        },
                        route = Screens.HISTORY
                    ),
                    DockItem(
                        icon = Icons.Filled.Settings,
                        label = "Settings",
                        onClick = {
                            if (currentRoute != Screens.SETTINGS) {
                                navController.navigate(Screens.SETTINGS) {
                                    popUpTo(Screens.DASHBOARD)
                                    launchSingleTop = true
                                }
                            }
                        },
                        route = Screens.SETTINGS
                    )
                )
                Dock(
                    items = dockItems,
                    currentRoute = currentRoute
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screens.SPLASH
            ) {
                // Splash Flow
                composable(Screens.SPLASH) {
                    SplashScreen(
                        onTimeout = {
                            navController.navigate(Screens.ONBOARDING) {
                                popUpTo(Screens.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                // Onboarding Page
                composable(Screens.ONBOARDING) {
                    OnboardingScreen(
                        onFinished = {
                            viewModel.completeOnboarding()
                            navController.navigate(Screens.LOGIN) {
                                popUpTo(Screens.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                // Login Account Channels
                composable(Screens.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = { email ->
                            viewModel.loginUser(email)
                            navController.navigate(Screens.DASHBOARD) {
                                popUpTo(Screens.LOGIN) { inclusive = true }
                            }
                        },
                        onContinueAsGuest = {
                            viewModel.loginUser("guest_user")
                            navController.navigate(Screens.DASHBOARD) {
                                popUpTo(Screens.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                // Core Dashboard Home
                composable(Screens.DASHBOARD) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToScan = {
                            navController.navigate(Screens.SCANNER) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToGallery = {
                            navController.navigate(Screens.GALLERY)
                        },
                        onNavigateToHistory = {
                            navController.navigate(Screens.HISTORY) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToExport = {
                            navController.navigate(Screens.EXPORT)
                        },
                        onNavigateToProfile = {
                            navController.navigate(Screens.PROFILE)
                        },
                        onNavigateToResult = {
                            navController.navigate(Screens.RESULT)
                        }
                    )
                }

                // Camera Scanner
                composable(Screens.SCANNER) {
                    ScannerScreen(
                        viewModel = viewModel,
                        onNavigateToHistory = {
                            navController.navigate(Screens.HISTORY) {
                                popUpTo(Screens.DASHBOARD)
                                launchSingleTop = true
                            }
                        },
                        onNavigateToSettings = {
                            navController.navigate(Screens.SETTINGS) {
                                popUpTo(Screens.DASHBOARD)
                                launchSingleTop = true
                            }
                        },
                        onNavigateToProcessing = { payload ->
                            viewModel.simulateProcessing(payload) {
                                navController.navigate(Screens.RESULT) {
                                    popUpTo(Screens.DASHBOARD)
                                }
                            }
                            navController.navigate(Screens.PROCESSING)
                        }
                    )
                }

                // Gallery Direct Input
                composable(Screens.GALLERY) {
                    GalleryScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onStartProcessing = { payload ->
                            viewModel.simulateProcessing(payload) {
                                navController.navigate(Screens.RESULT) {
                                    popUpTo(Screens.DASHBOARD)
                                }
                            }
                            navController.navigate(Screens.PROCESSING)
                        }
                    )
                }

                // High fidelity processing count checklist
                composable(Screens.PROCESSING) {
                    ProcessingScreen(viewModel = viewModel)
                }

                // Detailed Identity results
                composable(Screens.RESULT) {
                    ResultScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Search history database
                composable(Screens.HISTORY) {
                    HistoryScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToResult = {
                            navController.navigate(Screens.RESULT)
                        }
                    )
                }

                // Exports format selectors
                composable(Screens.EXPORT) {
                    ExportScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Security and Theme Settings
                composable(Screens.SETTINGS) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // User account stats profiles
                composable(Screens.PROFILE) {
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onLogout = {
                            viewModel.logoutUser()
                            navController.navigate(Screens.SPLASH) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

