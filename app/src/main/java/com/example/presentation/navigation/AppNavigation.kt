package com.example.presentation.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.User
import com.example.presentation.screen.*
import com.example.presentation.viewmodel.AdminViewModel
import com.example.presentation.viewmodel.AuthViewModel
import com.example.presentation.viewmodel.ReportViewModel
import com.example.presentation.viewmodel.VillageViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    reportViewModel: ReportViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    adminViewModel: AdminViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    villageViewModel: VillageViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val navController = rememberNavController()

    val currentUserState by authViewModel.currentUser.collectAsState(initial = null)

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    if (currentUserState != null) {
                        if (currentUserState?.role == "admin") {
                            navController.navigate("dashboard_admin") {
                                popUpTo("splash") { inclusive = true }
                            }
                        } else {
                            navController.navigate("dashboard_warga") {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    } else {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { role ->
                    if (role == "admin") {
                        navController.navigate("dashboard_admin") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("dashboard_warga") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    authViewModel.resetAuthState()
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable("dashboard_warga") {
            val user = currentUserState
            if (user != null) {
                DashboardWargaScreen(
                    user = user,
                    reportViewModel = reportViewModel,
                    onNavigate = { route -> navController.navigate(route) },
                    onReportClick = { reportId -> navController.navigate("detail_laporan/$reportId") },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable("dashboard_admin") {
            val user = currentUserState
            if (user != null && user.role == "admin") {
                AdminDashboardScreen(
                    user = user,
                    adminViewModel = adminViewModel,
                    onNavigate = { route -> navController.navigate(route) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable("buat_laporan") {
            BuatLaporanScreen(
                reportViewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() },
                onReportSubmitted = { navController.popBackStack() }
            )
        }

        composable("riwayat_laporan") {
            RiwayatLaporanScreen(
                reportViewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() },
                onReportClick = { reportId -> navController.navigate("detail_laporan/$reportId") }
            )
        }

        composable(
            route = "detail_laporan/{reportId}",
            arguments = listOf(navArgument("reportId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 1
            DetailLaporanScreen(
                reportId = reportId,
                reportViewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("informasi_desa") {
            InformasiDesaScreen(
                villageViewModel = villageViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("surat_online") {
            SuratOnlineScreen(
                villageViewModel = villageViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("panic_button") {
            PanicButtonScreen(
                villageViewModel = villageViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("pasar_desa") {
            PasarDesaScreen(
                villageViewModel = villageViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("usulan_warga") {
            val user = currentUserState
            if (user != null) {
                UsulanWargaScreen(
                    user = user,
                    villageViewModel = villageViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable("polling") {
            PollingScreen(
                villageViewModel = villageViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("peta_desa") {
            PetaDesaScreen(
                villageViewModel = villageViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("profile") {
            val user = currentUserState
            if (user != null) {
                ProfileScreen(
                    user = user,
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLoggedOut = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onRoleSwitched = { targetRole ->
                        if (targetRole == "admin") {
                            navController.navigate("dashboard_admin") {
                                popUpTo(0) { inclusive = true }
                            }
                        } else {
                            navController.navigate("dashboard_warga") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    }
}
