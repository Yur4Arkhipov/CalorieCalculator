package com.jacqulin.calcalc.feature.home.ui.manual.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.feature.home.ui.manual.model.MealPortion
import com.jacqulin.taskmanager.core.model.CatalogProduct

@Composable
internal fun DatabaseProductRow(
    product: CatalogProduct,
    onDetails: () -> Unit,
    modifier: Modifier = Modifier,
    portion: MealPortion? = null,
    onToggle: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val selected = portion != null

    Surface(
        onClick = onDetails,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = if (selected) BorderStroke(1.dp, colors.primary.copy(alpha = 0.4f)) else null
    ) {
        Row(
            modifier = Modifier.padding(
                vertical = 8.dp,
                horizontal = 16.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val detail = listOf(product.brand, product.quantity).filter { it.isNotBlank() }.joinToString(" · ")
                if (detail.isNotEmpty()) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = if (portion == null) {
                        stringResource(
                            R.string.ingredient_macros,
                            product.kcal100, product.protein100, product.fat100, product.carbs100
                        )
                    } else {
                        val item = portion.toIngredient()
                        stringResource(R.string.home_manual_ingredient_amount, item.weight) + " · " +
                            stringResource(
                                R.string.ingredient_macros,
                                item.calories.toDouble(), item.protein.toDouble(),
                                item.fat.toDouble(), item.carb.toDouble()
                            )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }

            Icon(
                painter = painterResource(if (selected) R.drawable.ic_check else R.drawable.ic_add),
                contentDescription = stringResource(
                    if (selected) R.string.home_manual_remove_ingredient else R.string.ingredient_add_product,
                    product.name
                ),
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.primary else colors.primary.copy(alpha = 0.1f))
                    .toggleable(value = selected, onValueChange = { onToggle() })
                    .padding(6.dp),
                tint = if (selected) colors.onPrimary else colors.primary
            )
        }
    }
}

@Preview
@Composable
fun DatabaseProductRowPreview() = DatabaseProductRow(
    product = CatalogProduct(
        barcode = "fdsf",
        name = "Apple",
        brand = "Organic",
        quantity = "1 piece",
        kcal100 = 52.2,
        protein100 = 0.3,
        fat100 = 0.2,
        carbs100 = 13.8
    ),
    onDetails = {},
    onToggle = {}
)
