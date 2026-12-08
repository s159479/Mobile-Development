package edu.ap.tobadtoostay.ui.bag

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.ui.location.findActivity
import edu.ap.tobadtoostay.ui.location.startActivitySafely

class QrScannerState(
    /** The user said no to the camera; typing the code still works. */
    val isDenied: Boolean,
    /** Android no longer shows the dialog, the camera can only be allowed in the app settings. */
    val isPermanentlyDenied: Boolean,
    private val onScan: () -> Unit
) {
    /** Opens the scanner, asks the camera first, or opens the app settings when the dialog is blocked. */
    fun scan() = onScan()
}

/**
 * Scans the QR code of a customer with the camera (ZXing, no Google Play Services needed).
 * The camera permission is only asked when the merchant taps "Scan QR-code".
 * Blocked dialog is detected the same way as for the location (see rememberLocationPermissionState).
 */
@Composable
fun rememberQrScanner(onScanned: (String) -> Unit): QrScannerState {
    val context = LocalContext.current
    val prompt = stringResource(R.string.code_scan_prompt)

    var denied by rememberSaveable { mutableStateOf(false) }
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }
    var rationaleBefore by remember { mutableStateOf(false) }

    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        // contents is null when the merchant pressed back
        result.contents?.let(onScanned)
    }

    fun launchScanner() {
        scanLauncher.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt(prompt)
                .setBeepEnabled(false)
                .setOrientationLocked(false)
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            denied = false
            permanentlyDenied = false
            launchScanner()
        } else {
            denied = true
            permanentlyDenied = !context.shouldShowCameraRationale() && (rationaleBefore || askedBefore)
        }
        askedBefore = true
    }

    return QrScannerState(
        isDenied = denied,
        isPermanentlyDenied = permanentlyDenied,
        onScan = {
            when {
                context.hasCameraPermission() -> {
                    // allowed again in the settings
                    denied = false
                    permanentlyDenied = false
                    launchScanner()
                }
                permanentlyDenied -> context.startActivitySafely(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                )
                else -> {
                    rationaleBefore = context.shouldShowCameraRationale()
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        }
    )
}

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.shouldShowCameraRationale(): Boolean {
    val activity = findActivity() ?: return false
    return ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
}
