package edu.ap.tobadtoostay.ui.bag

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import edu.ap.tobadtoostay.R

private val ROW_HEIGHT = 48.dp

@Composable
fun TimeWheelDialog(
    hour: Int,
    minute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedHour by rememberSaveable { mutableIntStateOf(hour) }
    var selectedMinute by rememberSaveable { mutableIntStateOf(minute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedHour, selectedMinute) }) {
                Text(stringResource(R.string.time_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.time_cancel))
            }
        },
        text = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // grey band behind the middle row, the row that is selected
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ROW_HEIGHT)
                ) {}
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TimeWheel(count = 24, initial = selectedHour, onSelected = { selectedHour = it })
                    Text(text = ":", style = MaterialTheme.typography.headlineMedium)
                    TimeWheel(count = 60, initial = selectedMinute, onSelected = { selectedMinute = it })
                }
            }
        }
    )
}

// Two empty rows above and below let the first and last number reach the middle
@Composable
private fun TimeWheel(count: Int, initial: Int, onSelected: (Int) -> Unit) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initial)

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { onSelected(it.coerceIn(0, count - 1)) }
    }

    LazyColumn(
        state = listState,
        flingBehavior = rememberSnapFlingBehavior(listState),
        modifier = Modifier
            .width(80.dp)
            .height(ROW_HEIGHT * 5)
    ) {
        items((-2 until count + 2).toList()) { number ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ROW_HEIGHT),
                contentAlignment = Alignment.Center
            ) {
                if (number in 0 until count) {
                    Text(
                        text = String.format("%02d", number),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }
    }
}
