package edu.ap.tobadtoostay.ui.merchant

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.ui.BackArrow
import edu.ap.tobadtoostay.ui.bag.MyBagsScreen
import edu.ap.tobadtoostay.ui.bag.NewBagScreen
import edu.ap.tobadtoostay.ui.navigation.Routes
import edu.ap.tobadtoostay.ui.settings.SettingsScreen
import edu.ap.tobadtoostay.ui.store.MyStoreScreen
import kotlinx.coroutines.launch

/** The three tabs of the merchant: route, text and icon. */
private enum class MerchantTab(val route: String, val label: Int, val icon: ImageVector) {
    BAGS(Routes.MY_BAGS, R.string.my_bags_title, Icons.Filled.ShoppingCart),
    STORE(Routes.MY_STORE, R.string.my_store, Icons.Filled.Place),
    SETTINGS(Routes.MERCHANT_SETTINGS, R.string.tab_settings, Icons.Filled.Settings)
}

/** Start screen of a merchant: bottom navigation bar with Mijn pakketten, Mijn winkel and Instellingen. */
@Composable
fun MerchantScreen(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // no tabs on the new bag form, so a tap on a tab cannot lose what was typed
            if (currentRoute != Routes.NEW_BAG) {
                NavigationBar {
                    MerchantTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                // saveState/restoreState: a tab keeps what was typed and its ViewModel
                                navController.navigate(tab.route) {
                                    popUpTo(MerchantTab.BAGS.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MerchantTab.BAGS.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MerchantTab.BAGS.route) {
                Column {
                    TextButton(onClick = onLogout, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(stringResource(R.string.logout))
                    }
                    MyBagsScreen(onNewBag = { navController.navigate(Routes.NEW_BAG) })
                }
            }
            composable(MerchantTab.STORE.route) {
                MyStoreScreen(
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            composable(MerchantTab.SETTINGS.route) {
                SettingsScreen()
            }
            composable(Routes.NEW_BAG) {
                Column {
                    BackArrow(onClick = { navController.popBackStack() })
                    NewBagScreen(
                        snackbarHostState = snackbarHostState,
                        onSaved = {
                            navController.popBackStack()
                            val message = context.getString(R.string.bag_saved)
                            scope.launch { snackbarHostState.showSnackbar(message) }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
