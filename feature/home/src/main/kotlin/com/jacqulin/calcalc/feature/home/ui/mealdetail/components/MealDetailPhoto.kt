package com.jacqulin.calcalc.feature.home.ui.mealdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.jacqulin.calcalc.core.designsystem.R
import java.io.File

@Composable
internal fun MealDetailPhoto(
    imagePath: String?,
    mealName: String,
    onPhotoClick: () -> Unit,
    onRemovePhoto: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var loadFailed by remember(imagePath) { mutableStateOf(false) }

    if (imagePath.isNullOrBlank() || loadFailed) {
        Button(
            onClick = onPhotoClick,
            enabled = enabled,
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE6EFFF),
                contentColor = Color(0xFF1957D8)
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_camera_outline),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = stringResource(R.string.detail_add_photo),
                style = MaterialTheme.typography.labelLarge
            )
        }
    } else {
        var confirmRemoval by rememberSaveable(imagePath) { mutableStateOf(false) }
        if (confirmRemoval) {
            AlertDialog(
                onDismissRequest = { confirmRemoval = false },
                title = { Text(stringResource(R.string.detail_remove_photo_confirm)) },
                confirmButton = {
                    TextButton(
                        enabled = enabled,
                        onClick = {
                            confirmRemoval = false
                            onRemovePhoto()
                        }
                    ) {
                        Text(stringResource(R.string.home_remove), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmRemoval = false }) {
                        Text(stringResource(R.string.home_dialog_cancel))
                    }
                }
            )
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1.9f)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = File(imagePath),
                contentDescription = mealName,
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier.matchParentSize()
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { confirmRemoval = true },
                    enabled = enabled,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_remove),
                        contentDescription = stringResource(R.string.detail_remove_photo),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onPhotoClick,
                    enabled = enabled,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera_outline),
                        contentDescription = stringResource(R.string.detail_change_photo),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
