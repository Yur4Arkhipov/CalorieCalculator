package com.jacqulin.calcalc.feature.home.ui.mealdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MealPhotoSheet(
    hasPhoto: Boolean,
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
        MealPhotoOptions(hasPhoto, onDismiss, onTakePhoto, onChoosePhoto, onRemovePhoto)
    }
}

@Composable
private fun MealPhotoOptions(
    hasPhoto: Boolean,
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier.align(Alignment.CenterHorizontally)
                .size(width = 36.dp, height = 4.dp)
                .background(colors.onSurfaceVariant.copy(alpha = 0.4f), CircleShape)
        )
        Row(
            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(if (hasPhoto) R.string.detail_photo_title else R.string.detail_add_photo),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(
                        if (hasPhoto) R.string.detail_photo_edit_hint else R.string.detail_photo_add_hint
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    painterResource(R.drawable.ic_cancel),
                    contentDescription = stringResource(R.string.home_alert_dialog_close),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(36.dp).background(colors.background, CircleShape).padding(11.dp)
                )
            }
        }
        PhotoOption(
            icon = R.drawable.ic_camera_outline,
            title = R.string.home_add_meal_camera_title,
            subtitle = R.string.detail_photo_camera_hint,
            onClick = onTakePhoto
        )
        PhotoOption(
            icon = R.drawable.ic_image,
            title = R.string.home_add_meal_gallery_title,
            subtitle = R.string.detail_photo_gallery_hint,
            onClick = onChoosePhoto
        )
        if (hasPhoto) {
            PhotoOption(
                icon = R.drawable.ic_remove,
                title = R.string.detail_remove_photo,
                subtitle = R.string.detail_photo_remove_hint,
                destructive = true,
                onClick = onRemovePhoto
            )
        }
    }
}

@Composable
private fun PhotoOption(
    icon: Int,
    title: Int,
    subtitle: Int,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (destructive) colors.error else colors.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (destructive) colors.error.copy(alpha = 0.055f) else colors.background
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (destructive) colors.error else colors.onSurface
                )
                Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Icon(
                painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Preview(name = "Add photo", locale = "en", showBackground = true, widthDp = 390)
@Composable
private fun AddPhotoPreview() {
    CalorieCalculatorTheme { MealPhotoOptions(false, {}, {}, {}, {}) }
}

@Preview(name = "Фото блюда", locale = "ru", showBackground = true, widthDp = 390)
@Composable
private fun MealPhotoPreview() {
    CalorieCalculatorTheme { MealPhotoOptions(true, {}, {}, {}, {}) }
}
