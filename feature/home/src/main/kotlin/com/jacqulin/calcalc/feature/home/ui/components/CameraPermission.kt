package com.jacqulin.calcalc.feature.home.ui.components

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import com.jacqulin.calcalc.core.designsystem.R

private enum class CameraPermissionDialog {
    RATIONALE, SETTINGS
}

@Composable
internal fun rememberCameraPermissionRequest(onGranted: () -> Unit): () -> Unit {
    val activity = LocalActivity.current
    val context = LocalContext.current
    var dialog by rememberSaveable { mutableStateOf<CameraPermissionDialog?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onGranted()
        } else if (activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
        ) {
            dialog = CameraPermissionDialog.RATIONALE
        } else {
            dialog = CameraPermissionDialog.SETTINGS
        }
    }

    val requestPermission = { launcher.launch(Manifest.permission.CAMERA) }
    if (dialog != null) {
        val retry = dialog == CameraPermissionDialog.RATIONALE
        val title = if (retry) R.string.home_alert_dialog_access_required else R.string.home_alert_dialog_access_block
        val message = if (retry) R.string.home_alert_dialog_description else R.string.home_alert_dialog_access_description
        val confirm = if (retry) R.string.home_alert_dialog_try_again else R.string.home_alert_dialog_open_settings
        val dismiss = if (retry) R.string.home_dialog_cancel else R.string.home_alert_dialog_close

        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(title)) },
            text = { Text(stringResource(message)) },
            confirmButton = {
                TextButton(onClick = {
                    dialog = null
                    if (retry) {
                        requestPermission()
                    } else {
                        val uri = Uri.fromParts("package", context.packageName, null)
                        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
                    }
                }) { Text(stringResource(confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) { Text(stringResource(dismiss)) }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
    return requestPermission
}
