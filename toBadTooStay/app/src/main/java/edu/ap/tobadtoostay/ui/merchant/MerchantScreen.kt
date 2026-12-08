package edu.ap.tobadtoostay.ui.merchant

import android.content.Intent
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import edu.ap.tobadtoostay.NewBagActivity
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.ui.bag.MyBagsScreen
import edu.ap.tobadtoostay.ui.settings.SettingsScreen
import edu.ap.tobadtoostay.ui.store.MyStoreScreen

/** The three tabs of the merchant: text and icon. */
private enum class MerchantTab(val label: Int, val icon: ImageVector) {
    BAGS(R.string.my_bags_title, Icons.Filled.ShoppingCart),
    STORE(R.string.my_store, Icons.Filled.Place),
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings)
}

/** Start screen of a merchant: bottom navigation bar with Mijn pakketten, Mijn winkel and Instellingen. */
@Composable
fun MerchantScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    // the tab is saved as a number, so it survives a rotation
    var selectedTab by rememberSaveable { mutableStateOf(MerchantTab.BAGS.ordinal) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                MerchantTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.ordinal,
                        onClick = { selectedTab = tab.ordinal },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (selectedTab == MerchantTab.BAGS.ordinal) {
                TextButton(onClick = onLogout, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(stringResource(R.string.logout))
                }
                MyBagsScreen(
                    onNewBag = { context.startActivity(Intent(context, NewBagActivity::class.java)) }
                )
            } else if (selectedTab == MerchantTab.STORE.ordinal) {
                MyStoreScreen(
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                SettingsScreen()
            }
        }
    }
}
