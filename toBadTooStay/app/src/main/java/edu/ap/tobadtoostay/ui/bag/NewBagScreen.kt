package edu.ap.tobadtoostay.ui.bag

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.ap.tobadtoostay.R

@Composable
fun NewBagScreen(
    snackbarHostState: SnackbarHostState,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewBagViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val messageText = state.message?.let { stringResource(it) }

    // gallery picker of Android (H4), needs no extra permission
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onPhotoPicked(uri)
    }

    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            viewModel.onMessageShown()
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    if (state.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.loadFailed) {
        Column(modifier = modifier.padding(24.dp)) {
            Text(
                text = stringResource(R.string.store_error_generic),
                color = MaterialTheme.colorScheme.error
            )
            OutlinedButton(
                onClick = viewModel::loadStore,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(stringResource(R.string.location_retry))
            }
        }
        return
    }

    if (!state.hasStore) {
        Text(
            text = stringResource(R.string.bag_need_store),
            modifier = modifier.padding(24.dp)
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.bag_title_new),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.title,
            onValueChange = viewModel::onTitleChange,
            label = { Text(stringResource(R.string.bag_field_title)) },
            isError = state.titleError != null,
            supportingText = { ErrorText(state.titleError) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChange,
            label = { Text(stringResource(R.string.bag_field_description)) },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.price,
                onValueChange = viewModel::onPriceChange,
                label = { Text(stringResource(R.string.bag_field_price)) },
                isError = state.priceError != null,
                supportingText = { ErrorText(state.priceError) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = state.originalValue,
                onValueChange = viewModel::onOriginalValueChange,
                label = { Text(stringResource(R.string.bag_field_original_value)) },
                isError = state.originalValueError != null,
                supportingText = { ErrorText(state.originalValueError) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = state.quantity,
            onValueChange = viewModel::onQuantityChange,
            label = { Text(stringResource(R.string.bag_field_quantity)) },
            isError = state.quantityError != null,
            supportingText = { ErrorText(state.quantityError) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.bag_pickup_today),
            style = MaterialTheme.typography.titleSmall
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PickupTimeField(
                label = stringResource(R.string.bag_field_from),
                time = state.pickupFrom,
                error = state.pickupFromError,
                onTimePicked = viewModel::onPickupFromChange,
                modifier = Modifier.weight(1f)
            )
            PickupTimeField(
                label = stringResource(R.string.bag_field_until),
                time = state.pickupUntil,
                error = state.pickupUntilError,
                onTimePicked = viewModel::onPickupUntilChange,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.bag_photo),
            style = MaterialTheme.typography.titleSmall
        )
        PhotoSection(
            state = state,
            onPick = {
                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemove = viewModel::onPhotoRemove
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = viewModel::onSaveClick,
            enabled = !state.isSaving && !state.isPhotoLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.bag_save))
            }
        }
    }
}

@Composable
private fun PhotoSection(state: NewBagUiState, onPick: () -> Unit, onRemove: () -> Unit) {
    val photo = state.photo
    if (state.isPhotoLoading) {
        CircularProgressIndicator(modifier = Modifier.padding(vertical = 8.dp))
    } else if (photo != null) {
        Image(
            bitmap = photo.asImageBitmap(),
            contentDescription = stringResource(R.string.bag_photo_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(12.dp))
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onPick, enabled = !state.isPhotoLoading) {
            Text(
                stringResource(if (photo == null) R.string.bag_photo_pick else R.string.bag_photo_change)
            )
        }
        if (photo != null) {
            TextButton(onClick = onRemove, enabled = !state.isPhotoLoading) {
                Text(stringResource(R.string.bag_photo_remove))
            }
        }
    }
}

@Composable
private fun PickupTimeField(
    label: String,
    time: String,
    @StringRes error: Int?,
    onTimePicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val hour = time.substringBefore(":").toInt()
    val minute = time.substringAfter(":").toInt()

    Column(modifier = modifier) {
        OutlinedButton(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: $time")
        }
        ErrorText(error)
    }

    if (showDialog) {
        val onConfirm = { newHour: Int, newMinute: Int ->
            onTimePicked(String.format("%02d:%02d", newHour, newMinute))
            showDialog = false
        }
        TimeWheelDialog(hour, minute, onConfirm, onDismiss = { showDialog = false })
    }
}

@Composable
private fun ErrorText(@StringRes error: Int?) {
    if (error != null) {
        Text(
            text = stringResource(error),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}
