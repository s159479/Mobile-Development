package edu.ap.tobadtoostay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.ap.tobadtoostay.ui.customer.CustomerScreen
import edu.ap.tobadtoostay.ui.merchant.MerchantScreen

/** Start screen: first the role is loaded, then a customer or a merchant gets their own screen (A2). */
@Composable
fun HomeScreen(
    onLoggedOut: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val logout = { viewModel.logout(onDone = onLoggedOut) }

    when (state) {
        HomeUiState.Loading -> {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        HomeUiState.Failed -> {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.role_error),
                        color = MaterialTheme.colorScheme.error
                    )
                    OutlinedButton(
                        onClick = viewModel::loadRole,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.location_retry))
                    }
                }
            }
        }

        // Customers get their own screen with tabs (Ontdekken, Kaart, Bestellingen, Favorieten)
        HomeUiState.Customer -> CustomerScreen(onLogout = logout)

        // Merchants get their own screen with tabs (Mijn pakketten, Mijn winkel)
        is HomeUiState.Merchant -> MerchantScreen(onLogout = logout)
    }
}
