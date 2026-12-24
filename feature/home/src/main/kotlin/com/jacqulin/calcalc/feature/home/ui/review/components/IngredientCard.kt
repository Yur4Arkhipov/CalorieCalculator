package com.jacqulin.calcalc.feature.home.ui.review.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.component.MacroBadge
import com.jacqulin.calcalc.core.designsystem.theme.AppColors
import com.jacqulin.calcalc.feature.home.ui.review.IngredientUi

@Composable
fun IngredientCard(ingredient: IngredientUi, onEdit: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .then(if (onEdit != null) Modifier.clickable(onClick = onEdit) else Modifier)
            .padding(2.dp)
    ) {
        if (onEdit != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = ingredient.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    IngredientMacros(ingredient)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.home_ai_text_calories_suffix, ingredient.calories.toIntOrNull() ?: 0),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        stringResource(R.string.home_manual_ingredient_amount, ingredient.weight.toIntOrNull() ?: 0),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.ai_edit_ingredient),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(36.dp)
                        .background(MaterialTheme.colorScheme.background, CircleShape)
                        .padding(10.dp)
                )
            }
        } else Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "${ingredient.weight} ${stringResource(R.string.weight_suffix)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IngredientMacros(ingredient)
                Row {
                    Text(
                        text = "${ingredient.calories} ${stringResource(R.string.calories_suffix)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun IngredientMacros(ingredient: IngredientUi) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MacroBadge(
            stringResource(R.string.macro_protein_short),
            ingredient.protein.toDoubleOrNull()?.toInt() ?: 0,
            AppColors.proteinMain
        )
        MacroBadge(
            stringResource(R.string.macro_fat_short),
            ingredient.fat.toDoubleOrNull()?.toInt() ?: 0,
            AppColors.fatMain
        )
        MacroBadge(
            stringResource(R.string.macro_carbs_short),
            ingredient.carb.toDoubleOrNull()?.toInt() ?: 0,
            AppColors.carbsMain
        )
    }
}
