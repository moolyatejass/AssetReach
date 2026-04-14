package com.tejas.assetreach.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.tejas.assetreach.feature.admin.AdminDashboardScreen
import com.tejas.assetreach.feature.auth.ForgotPasswordScreen
import com.tejas.assetreach.feature.auth.LoginScreen
import com.tejas.assetreach.feature.auth.RegisterScreen
import com.tejas.assetreach.feature.detail.ItemDetailScreen
import com.tejas.assetreach.feature.home.HomeScreen
import com.tejas.assetreach.feature.org.CreateOrgScreen
import com.tejas.assetreach.feature.org.JoinOrgScreen
import com.tejas.assetreach.feature.org.OrgSetupScreen
import com.tejas.assetreach.feature.report.ReportItemScreen

@Composable
fun AssetReachNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login
    ) {
        composable<Screen.Login> {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword)
                },
                onLoginSuccess = {
                    // After login, go to OrgSetup (it auto-redirects to Home if user has an org)
                    navController.navigate(Screen.OrgSetup) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    // After registration, go to OrgSetup (new users always need to create/join)
                    navController.navigate(Screen.OrgSetup) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.ForgotPassword> {
            ForgotPasswordScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Organization Setup Flow ---

        composable<Screen.OrgSetup> {
            OrgSetupScreen(
                onNavigateToCreateOrg = {
                    navController.navigate(Screen.CreateOrg)
                },
                onNavigateToJoinOrg = {
                    navController.navigate(Screen.JoinOrg)
                },
                onAlreadyHasOrg = {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.OrgSetup) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.CreateOrg> {
            CreateOrgScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onOrgCreated = {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.OrgSetup) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.JoinOrg> {
            JoinOrgScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onOrgJoined = {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.OrgSetup) { inclusive = true }
                    }
                }
            )
        }

        // --- Main App Flow ---

        composable<Screen.Home> {
            HomeScreen(
                onSignOut = {
                    navController.navigate(Screen.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToReport = {
                    navController.navigate(Screen.ReportItem)
                },
                onNavigateToItemDetail = { itemId ->
                    navController.navigate(Screen.ItemDetail(itemId))
                },
                onNavigateToAdmin = {
                    navController.navigate(Screen.AdminDashboard)
                }
            )
        }

        composable<Screen.ReportItem> {
            ReportItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<Screen.ItemDetail> { backStackEntry ->
            ItemDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<Screen.AdminDashboard> {
            AdminDashboardScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
