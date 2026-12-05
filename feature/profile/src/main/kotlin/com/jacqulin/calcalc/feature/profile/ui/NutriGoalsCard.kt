package com.jacqulin.calcalc.feature.profile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.model.ActivityLevel
import com.jacqulin.calcalc.core.domain.model.Gender
import com.jacqulin.calcalc.core.domain.model.Goal
import com.jacqulin.calcalc.core.domain.model.UserProfile
import com.jacqulin.calcalc.feature.profile.ui.components.SectionHeader

@Composable
fun NutriGoalsCard(
    profile: UserProfile,
    onEditClick: () -> Unit,
    isHintDismissed: Boolean,
    onDismissHint: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
            )
        ) {
            SectionHeader(
                title = stringResource(R.string.profile_daily_norms),
                onEditClick = onEditClick
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    top = 2.dp,
                    bottom = 12.dp
                )
            ) {
                Text(
                    text = "${profile.caloriesGoal}",
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier.padding(start = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calories_suffix),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = stringResource(R.string.calories),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MacroItem(
                    label = stringResource(R.string.proteins),
                    value = profile.proteinGoal,
                    color = MaterialTheme.colorScheme.primary
                )

                MacroItem(
                    label = stringResource(R.string.carbs),
                    value = profile.carbsGoal,
                    color = MaterialTheme.colorScheme.primary
                )

                MacroItem(
                    label = stringResource(R.string.fats),
                    value = profile.fatGoal,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (!isHintDismissed) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_info_about),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = stringResource(R.string.profile_daily_norms_hint),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Icon(
                        painter = painterResource(R.drawable.ic_cancel),
                        contentDescription = stringResource(R.string.profile_ok),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onDismissHint),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.MacroItem(
    label: String,
    value: Int,
    color: Color
) {
    Column(
        modifier = Modifier.weight(1f)
    ) {
        Text(
            text = "$value ${stringResource(R.string.weight_suffix)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = color
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun NutriGoalsCardPreview() {
    CalorieCalculatorTheme {
        NutriGoalsCard(
            profile = UserProfile(
                age = 20,
                height = 165,
                weight = 60,
                gender = Gender.MALE,
                goal = Goal.MAINTAIN,
                activityLevel = ActivityLevel.MODERATE,
                caloriesGoal = 2458,
                proteinGoal = 117,
                carbsGoal = 351,
                fatGoal = 65
            ),
            onEditClick = {},
            isHintDismissed = false,
            onDismissHint = {}
        )
    }
}
