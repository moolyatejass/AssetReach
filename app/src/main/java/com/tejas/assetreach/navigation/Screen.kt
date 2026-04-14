package com.tejas.assetreach.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations for AssetReach.
 */
sealed interface Screen {

    @Serializable
    data object Login : Screen

    @Serializable
    data object Register : Screen

    @Serializable
    data object ForgotPassword : Screen

    @Serializable
    data object Home : Screen

    @Serializable
    data object ReportItem : Screen

    @Serializable
    data class ItemDetail(val itemId: String) : Screen

    @Serializable
    data object OrgSetup : Screen

    @Serializable
    data object CreateOrg : Screen

    @Serializable
    data object JoinOrg : Screen

    @Serializable
    data object AdminDashboard : Screen
}
