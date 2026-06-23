package com.example.medlcx.ui.navigation

import androidx.compose.runtime.Composable
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.example.medlcx.MainActivity
import com.example.medlcx.ui.input.MedicationInputScreen
import com.example.medlcx.ui.monitor.LiveMonitorScreen
import com.example.medlcx.ui.review.ReviewScreen
import com.example.medlcx.ui.settings.SettingsScreen

object Routes {
    const val INPUT = "input"
    const val MONITOR = "monitor/{sessionId}"
    const val REVIEW = "review/{sessionId}"
    const val SETTINGS = "settings"

    fun monitor(sessionId: Long) = "monitor/$sessionId"
    fun review(sessionId: Long) = "review/$sessionId"
}

@Composable
fun AppNavGraph(
    initialSessionId: Long? = null,
    showReview: Boolean = false
) {
    val navController = rememberSwipeDismissableNavController()

    val startRoute = when {
        showReview && initialSessionId != null -> Routes.review(initialSessionId)
        initialSessionId != null -> Routes.monitor(initialSessionId)
        else -> Routes.INPUT
    }

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = startRoute
    ) {
        composable(Routes.INPUT) {
            MedicationInputScreen(
                onSessionCreated = { sessionId, medicationName ->
                    MainActivity.startSensorService(
                        navController.context,
                        sessionId,
                        medicationName
                    )
                    navController.navigate(Routes.monitor(sessionId))
                }
            )
        }

        composable(Routes.MONITOR) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId")?.toLongOrNull() ?: return@composable
            LiveMonitorScreen(
                sessionId = sessionId,
                onSessionEnded = {
                    navController.navigate(Routes.review(sessionId)) {
                        popUpTo(Routes.INPUT)
                    }
                }
            )
        }

        composable(Routes.REVIEW) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId")?.toLongOrNull() ?: return@composable
            ReviewScreen(sessionId = sessionId)
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
