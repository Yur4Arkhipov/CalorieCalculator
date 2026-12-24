package com.jacqulin.calcalc.feature.profile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.feature.profile.ui.components.SectionHeader
import com.jacqulin.calcalc.feature.profile.ui.components.SettingsRow
import com.jacqulin.taskmanager.core.model.AppLanguage

private const val PROJECT_URL = "https://github.com/Yur4Arkhipov/CalorieCalculator"

@Composable
fun SettingsCard(
    versionName: String,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAiSettingsClicked: () -> Unit
) {
    var showVersionDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val versionLabel = stringResource(R.string.profile_about_version, versionName)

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
                ),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SectionHeader(
                title = stringResource(R.string.profile_settings),
                isEditable = false,
                onEditClick = { }
            )

            SettingsRow(
                icon = painterResource(R.drawable.ic_auto_awesome),
                title = stringResource(R.string.profile_ai_settings),
                subtitle = stringResource(R.string.profile_ai_settings_desc),
                onClick = onAiSettingsClicked
            )

/*
            SettingsRow(
                icon = painterResource(R.drawable.ic_bell),
                title = stringResource(R.string.profile_notifications),
                subtitle = stringResource(R.string.profile_notifications_desc),
                onClick = { }
            )
*/

            SettingsRow(
                icon = painterResource(R.drawable.ic_info_about),
                title = stringResource(R.string.profile_about),
                subtitle = versionLabel,
                onClick = { showVersionDialog = true }
            )

            SettingsRow(
                icon = painterResource(R.drawable.ic_language),
                title = stringResource(R.string.profile_lang),
                subtitle = stringResource(R.string.profile_lang_desc),
                onClick = { showLanguageDialog = true }
            )
        }
    }

    if (showVersionDialog) {
        AboutAppDialog(versionLabel) { showVersionDialog = false }
    }

    if (showLanguageDialog) {
        LanguageDialog(
            selectedLanguage = selectedLanguage,
            onDismiss = {
                showLanguageDialog = false
            },
            onLanguageSelected = { language ->
                onLanguageSelected(language)
                showLanguageDialog = false
            }
        )
    }
}

@Composable
private fun AboutAppDialog(versionLabel: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_about)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${stringResource(R.string.app_name)} - $versionLabel", style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.profile_about_dialog_text))
                val linkLabel = stringResource(R.string.profile_about_github)
                val linkStyle = TextLinkStyles(SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                ))
                Text(
                    text = buildAnnotatedString {
                        withLink(LinkAnnotation.Url(PROJECT_URL, linkStyle)) { append(linkLabel) }
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.profile_ok))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun LanguageDialog(
    selectedLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.profile_lang),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(R.string.profile_lang_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LanguageOption(
                    label = stringResource(R.string.language_russian),
                    code = "RU",
                    selected = selectedLanguage == AppLanguage.RUSSIAN,
                    onClick = { onLanguageSelected(AppLanguage.RUSSIAN) }
                )
                LanguageOption(
                    label = stringResource(R.string.language_english),
                    code = "EN",
                    selected = selectedLanguage == AppLanguage.ENGLISH,
                    onClick = { onLanguageSelected(AppLanguage.ENGLISH) }
                )
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}

@Composable
private fun LanguageOption(
    label: String,
    code: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = code,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            RadioButton(selected = selected, onClick = null)
        }
    }
}
