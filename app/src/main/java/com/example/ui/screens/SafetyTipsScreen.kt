package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.OutlinedSectionCard
import com.example.ui.theme.MeghAlertTextStyles
import com.example.ui.theme.MeghAlertThemeTokens

@Composable
fun SafetyTipsScreen(
    onBackToAlerts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToAlerts)

    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "safety_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.safety_headline),
                    style = MaterialTheme.typography.headlineLarge,
                    color = colorScheme.onSurface,
                    modifier = Modifier.testTag("safety_headline_text"),
                )
                Text(
                    text = stringResource(R.string.safety_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "immediate_field_steps") {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("immediate_field_steps_section"),
            ) {
                FieldSafetyStepCard(
                    icon = Icons.Outlined.Home,
                    iconContainerColor = colorScheme.secondaryContainer,
                    iconTint = colorScheme.onSecondaryContainer,
                    title = stringResource(R.string.safety_step_1_title),
                    description = stringResource(R.string.safety_step_1_body),
                    modifier = Modifier.testTag("safety_step_concrete_building"),
                )
                FieldSafetyStepCard(
                    icon = Icons.Outlined.Agriculture,
                    iconContainerColor = extended.warningContainer,
                    iconTint = extended.onWarningContainer,
                    title = stringResource(R.string.safety_step_2_title),
                    description = stringResource(R.string.safety_step_2_body),
                    modifier = Modifier.testTag("safety_step_drop_tools"),
                )
                FieldSafetyStepCard(
                    icon = Icons.Outlined.Park,
                    iconContainerColor = colorScheme.errorContainer,
                    iconTint = colorScheme.onErrorContainer,
                    title = stringResource(R.string.safety_step_3_title),
                    description = stringResource(R.string.safety_step_3_body),
                    modifier = Modifier.testTag("safety_step_avoid_trees"),
                )
            }
        }

        item(key = "rule_30_30_banner") {
            ThirtyThirtyRuleBanner()
        }

        item(key = "emergency_contacts") {
            EmergencyContactsCard()
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FieldSafetyStepCard(
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MeghAlertTextStyles.brandTitle,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ThirtyThirtyRuleBanner() {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thirty_thirty_rule_banner"),
        shape = RoundedCornerShape(8.dp),
        color = colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, colorScheme.secondary),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.safety_rule_title),
                    style = MeghAlertTextStyles.brandTitle,
                    color = colorScheme.onSecondaryContainer,
                )
                Text(
                    text = stringResource(R.string.safety_rule_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun EmergencyContactsCard() {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    OutlinedSectionCard(modifier = Modifier.testTag("emergency_contacts_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.safety_contacts_title),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.safety_contacts_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EmergencyDialTile(
                label = stringResource(R.string.safety_contact_emergency_label),
                number = stringResource(R.string.safety_contact_emergency_number),
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")),
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_contact_112"),
            )
            EmergencyDialTile(
                label = stringResource(R.string.safety_contact_district_label),
                number = stringResource(R.string.safety_contact_district_number),
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:1077")),
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_contact_1077"),
            )
        }
    }
}

@Composable
private fun EmergencyDialTile(
    label: String,
    number: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val dialDescription = stringResource(R.string.cd_call_number, number)

    Surface(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = dialDescription },
        shape = RoundedCornerShape(6.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
            Text(
                text = number,
                style = MeghAlertTextStyles.monoLarge,
                color = colorScheme.onSurface,
            )
        }
    }
}
