package edu.ap.tobadtoostay.ui.customer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.ui.settings.SettingsScreen
import edu.ap.tobadtoostay.ui.BackArrow
import edu.ap.tobadtoostay.ui.detail.BagDetailScreen
import edu.ap.tobadtoostay.ui.detail.ReservationViewModel
import edu.ap.tobadtoostay.ui.favorites.FavoritesScreen
import edu.ap.tobadtoostay.ui.favorites.FavoritesViewModel
import edu.ap.tobadtoostay.ui.location.LocationCard
import edu.ap.tobadtoostay.ui.location.LocationUiState
import edu.ap.tobadtoostay.ui.location.LocationViewModel
import edu.ap.tobadtoostay.ui.nearby.NearbyBagsUiState
import edu.ap.tobadtoostay.ui.nearby.NearbyListScreen
import edu.ap.tobadtoostay.ui.nearby.NearbyLiveViewModel
import edu.ap.tobadtoostay.ui.nearby.NearbyMapScreen
import edu.ap.tobadtoostay.ui.navigation.Routes
import edu.ap.tobadtoostay.ui.orders.OrdersScreen
import edu.ap.tobadtoostay.ui.orders.OrdersViewModel

/** The four tabs of the customer: route, text and icon. */
private enum class CustomerTab(val route: String, val label: Int, val icon: ImageVector) {
    DISCOVER(Routes.DISCOVER, R.string.tab_discover, Icons.Filled.Home),
    MAP(Routes.MAP, R.string.tab_map, Icons.Filled.Place),
    ORDERS(Routes.ORDERS, R.string.tab_orders, Icons.Filled.ShoppingCart),
    FAVORITES(Routes.FAVORITES, R.string.tab_favorites, Icons.Filled.Favorite),
    SETTINGS(Routes.CUSTOMER_SETTINGS, R.string.tab_settings, Icons.Filled.Settings)
}

/** Start screen of a customer: bottom navigation bar with Ontdekken, Kaart, Bestellingen, Favorieten and Instellingen. */
@Composable
fun CustomerScreen(
    onLogout: () -> Unit,
    locationViewModel: LocationViewModel = viewModel(),
    nearbyViewModel: NearbyLiveViewModel = viewModel(),
    // created here (it lives as long as the home screen), so Firestore changes reach Room
    // while the customer is on any tab, not only on the orders tab
    ordersViewModel: OrdersViewModel = viewModel(),
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // The location and the bags are shared by the list and the map
    val location by locationViewModel.uiState.collectAsStateWithLifecycle()
    val nearbyState by nearbyViewModel.uiState.collectAsStateWithLifecycle()
    val ordersState by ordersViewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsStateWithLifecycle()
    val found = location as? LocationUiState.Found

    val openDetail: (String) -> Unit = { bagId -> navController.navigate(Routes.detail(bagId)) }

    LaunchedEffect(found?.point) {
        if (found != null) nearbyViewModel.load(found.point)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                CustomerTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            // saveState/restoreState: a tab comes back as it was left
                            navController.navigate(tab.route) {
                                popUpTo(CustomerTab.DISCOVER.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(tab.label),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CustomerTab.DISCOVER.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CustomerTab.DISCOVER.route) {
                Column(modifier = Modifier.padding(16.dp)) {
                    LogoutButton(onLogout)
                    if (found == null) {
                        LocationCard(viewModel = locationViewModel)
                    } else {
                        NearbyListScreen(
                            state = nearbyState,
                            onRetry = nearbyViewModel::retry,
                            onBagClick = openDetail,
                            favoriteIds = favoriteIds,
                            onFavoriteChange = favoritesViewModel::setFavorite
                        )
                    }
                }
            }
            composable(CustomerTab.MAP.route) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BackArrow(onClick = { navController.popBackStack() })
                    if (found == null) {
                        LocationCard(viewModel = locationViewModel)
                    } else {
                        NearbyMapScreen(
                            state = nearbyState,
                            location = found.point,
                            onRetry = nearbyViewModel::retry,
                            onBagClick = openDetail
                        )
                    }
                }
            }
            composable(Routes.DETAIL) { entry ->
                val bagId = entry.arguments?.getString(Routes.BAG_ID)
                val nearbyBag = (nearbyState as? NearbyBagsUiState.Loaded)
                    ?.bags?.firstOrNull { it.bag.id == bagId }
                // own ViewModel per detail screen, so every bag starts without a reservation
                val reservationViewModel: ReservationViewModel = viewModel()
                val reservationState by reservationViewModel.uiState.collectAsStateWithLifecycle()

                BagDetailScreen(
                    nearbyBag = nearbyBag,
                    isLoading = nearbyState is NearbyBagsUiState.Loading ||
                        nearbyState is NearbyBagsUiState.WaitingForLocation,
                    reservationState = reservationState,
                    onReserve = { quantity ->
                        if (nearbyBag != null) reservationViewModel.reserve(nearbyBag, quantity)
                    },
                    onBack = { navController.popBackStack() },
                    isFavorite = nearbyBag?.store?.id in favoriteIds,
                    onFavoriteChange = favoritesViewModel::setFavorite
                )
            }
            composable(CustomerTab.ORDERS.route) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BackArrow(onClick = { navController.popBackStack() })
                    OrdersScreen(state = ordersState)
                }
            }
            composable(CustomerTab.SETTINGS.route) {
                SettingsScreen()
            }
            composable(CustomerTab.FAVORITES.route) {
                val favoritesState by favoritesViewModel.uiState.collectAsStateWithLifecycle()
                Column(modifier = Modifier.padding(16.dp)) {
                    BackArrow(onClick = { navController.popBackStack() })
                    FavoritesScreen(
                        state = favoritesState,
                        snackbarHostState = snackbarHostState,
                        onRemove = favoritesViewModel::remove,
                        onUndoRemove = favoritesViewModel::restore
                    )
                }
            }
        }
    }
}

@Composable
private fun LogoutButton(onLogout: () -> Unit) {
    TextButton(onClick = onLogout) {
        Text(stringResource(R.string.logout))
    }
}
