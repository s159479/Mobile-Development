package edu.ap.tobadtoostay.ui.bag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.data.model.MyBagItem
import edu.ap.tobadtoostay.ui.BagPhoto
import edu.ap.tobadtoostay.ui.formatTime

@Composable
fun MyBagsScreen(
    onNewBag: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyBagsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.my_bags_title),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        item {
            Button(onClick = onNewBag, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.bag_title_new))
            }
        }
        item {
            CodeCheck(
                state = state,
                onCodeChange = viewModel::onCodeChange,
                onCheck = viewModel::markCollected,
                onScanned = viewModel::onCodeScanned
            )
        }

        val loadError = state.loadError
        if (state.isLoading) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (loadError != null) {
            item {
                Text(text = stringResource(loadError), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = viewModel::load, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.location_retry))
                }
            }
        } else if (state.items.isEmpty()) {
            item { Text(stringResource(R.string.my_bags_empty)) }
        } else {
            items(state.items, key = { it.bag.id }) { item -> MyBagCard(item) }
        }
    }
}

@Composable
private fun CodeCheck(
    state: MyBagsUiState,
    onCodeChange: (String) -> Unit,
    onCheck: () -> Unit,
    onScanned: (String) -> Unit
) {
    val codeError = state.codeError
    val scanner = rememberQrScanner(onScanned)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.code_title),
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = { Text(stringResource(R.string.code_field)) },
                singleLine = true,
                isError = codeError != null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            if (codeError != null) {
                Text(text = stringResource(codeError), color = MaterialTheme.colorScheme.error)
            }
            if (state.collectedTitle != null) {
                Text(
                    text = stringResource(R.string.code_collected, state.collectedQuantity, state.collectedTitle),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Button(
                onClick = onCheck,
                enabled = !state.isChecking,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                if (state.isChecking) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp))
                } else {
                    Text(stringResource(R.string.code_check))
                }
            }
            OutlinedButton(
                onClick = scanner::scan,
                enabled = !state.isChecking,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (scanner.isPermanentlyDenied) R.string.code_open_settings else R.string.code_scan
                    )
                )
            }
            Text(
                text = stringResource(
                    when {
                        scanner.isPermanentlyDenied -> R.string.code_camera_permanently_denied
                        scanner.isDenied -> R.string.code_camera_denied
                        else -> R.string.code_scan_rationale
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MyBagCard(item: MyBagItem) {
    val bag = item.bag
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp)) {
            BagPhoto(
                photoBase64 = bag.photoBase64,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column {
                Text(text = bag.title, style = MaterialTheme.typography.titleMedium)
                Text(text = stringResource(R.string.bag_price, bag.price))
                val start = bag.pickupStart
                val end = bag.pickupEnd
                if (start != null && end != null) {
                    Text(text = stringResource(R.string.bag_pickup, formatTime(start), formatTime(end)))
                }
                Text(text = stringResource(R.string.bag_left, bag.quantityLeft))
                Text(
                    text = stringResource(R.string.my_bags_reservations, item.reservedCount, item.collectedCount),
                    style = MaterialTheme.typography.bodyLarge
                )
                if (item.isPast) {
                    Text(
                        text = stringResource(R.string.my_bags_past),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
