package com.jacqulin.calcalc.feature.profile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.model.ActivityLevel
import com.jacqulin.calcalc.core.domain.model.Gender
import com.jacqulin.calcalc.core.domain.model.Goal
import com.jacqulin.calcalc.core.domain.model.UserProfile
import com.jacqulin.calcalc.feature.profile.ui.components.SectionHeader
import com.jacqulin.calcalc.feature.profile.ui.components.StatItem

@Composable
fun ProfileStatsCard(
    profile: UserProfile,
    onEditClick: () -> Unit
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
                title = stringResource(R.string.profile_my_parameters),
                onEditClick = onEditClick
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatItem(
                    icon = painterResource(R.drawable.ic_person),
                    label = stringResource(R.string.profile_age),
                    value = stringResource(R.string.profile_age_suffix, profile.age),
                    modifier = Modifier.weight(1f)
                )

                StatItem(
                    icon = painterResource(R.drawable.ic_height),
                    label = stringResource(R.string.profile_height),
                    value = stringResource(R.string.profile_height_suffix, profile.height),
                    modifier = Modifier.weight(1f)
                )

                StatItem(
                    icon = painterResource(R.drawable.ic_weight),
                    label = stringResource(R.string.profile_weight),
                    value = stringResource(R.string.profile_weight, profile.weight),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatItem(
                    icon = painterResource(R.drawable.ic_genders),
                    label = stringResource(R.string.profile_gender),
                    value = if (profile.gender == Gender.MALE)
                        stringResource(R.string.profile_gender_male)
                    else
                        stringResource(R.string.profile_gender_female),
                    modifier = Modifier.weight(1f)
                )

                StatItem(
                    icon = painterResource(R.drawable.ic_target),
                    label = stringResource(R.string.profile_goal),
                    value = when (profile.goal) {
                        Goal.LOSE_WEIGHT -> stringResource(R.string.profile_goal_lose)
                        Goal.MAINTAIN    -> stringResource(R.string.profile_goal_maintain)
                        Goal.GAIN_WEIGHT -> stringResource(R.string.profile_goal_gain)
                    },
                    modifier = Modifier.weight(1f)
                )

                StatItem(
                    icon = painterResource(R.drawable.ic_bolt),
                    label = stringResource(R.string.profile_activity),
                    value = activityShortName(profile.activityLevel),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun activityShortName(level: ActivityLevel) = when (level) {
    ActivityLevel.SEDENTARY   -> stringResource(R.string.profile_activity_short_sedentary)
    ActivityLevel.LIGHT       -> stringResource(R.string.profile_activity_short_light)
    ActivityLevel.MODERATE    -> stringResource(R.string.profile_activity_short_moderate)
    ActivityLevel.ACTIVE      -> stringResource(R.string.profile_activity_short_active)
    ActivityLevel.VERY_ACTIVE -> stringResource(R.string.profile_activity_short_max)
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ProfileStatsCardPreview() {
    CalorieCalculatorTheme {
        ProfileStatsCard(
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
            onEditClick = {}
        )
    }
}
