package edu.ap.tobadtoostay.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import edu.ap.tobadtoostay.HomeScreen
import edu.ap.tobadtoostay.LoginScreen
import edu.ap.tobadtoostay.RegisterScreen
import edu.ap.tobadtoostay.ui.BackArrow

/**
 * Navigation of the whole app: login, register and home (customer or merchant).
 * The customer and the merchant each have their own NavHost for their tabs.
 */
@Composable
fun AppNavHost(
    startDestination: String,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                LoginScreen(
                    onLoggedIn = { navController.goHomeClearingBackStack() },
                    onRegisterClick = { navController.navigate(Routes.REGISTER) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
        composable(Routes.REGISTER) {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Column(modifier = Modifier.padding(innerPadding)) {
                    BackArrow(onClick = { navController.popBackStack() })
                    RegisterScreen(
                        onRegistered = { navController.goHomeClearingBackStack() },
                        onBackToLogin = { navController.popBackStack() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        composable(Routes.HOME) {
            HomeScreen(
                onLoggedOut = {
                    // Removing home from the back stack also clears its ViewModels,
                    // so the next user never sees the orders or favorites of this one
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}

/** After logging in or registering: back closes the app instead of going back to the form. */
private fun NavHostController.goHomeClearingBackStack() {
    navigate(Routes.HOME) {
        popUpTo(graph.id) { inclusive = true }
    }
}
