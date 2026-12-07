package com.jacqulin.calcalc.feature.home.ui.aitext.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.extensions.displayName
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.model.MealType

@Composable
fun AiMealTypeSelector(
    selectedMealType: MealType,
    onMealTypeSelected: (MealType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val segmentShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceVariant, RoundedCornerShape(16.dp))
            .selectableGroup()
            .padding(4.dp)
    ) {
        MealType.entries.forEach { mealType ->
            val selected = selectedMealType == mealType
            val highlight = if (selected) {
                Modifier
                    .background(colors.surface)
                    .border(1.dp, colors.primary.copy(alpha = 0.22f), segmentShape)
            } else {
                Modifier
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(segmentShape)
                    .then(highlight)
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { onMealTypeSelected(mealType) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mealType.displayName(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.primary else colors.onSurfaceVariant,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiMealTypeSelectorPreview() {
    CalorieCalculatorTheme {
        AiMealTypeSelector(
            selectedMealType = MealType.BREAKFAST,
            onMealTypeSelected = {}
        )
    }
}
