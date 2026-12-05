package com.localfix.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.localfix.app.ui.components.GharSetHeaderLine
import com.localfix.app.ui.theme.LocalFixRadius
import com.localfix.app.ui.theme.LocalFixSpacing
import com.localfix.app.ui.theme.LocalFixTheme

@Composable
fun ResidentProfileScreen(
    uiState: ResidentProfileUiState,
    onSwitchRole: () -> Unit,
    modifier: Modifier = Modifier,
    canSwitchWorkspace: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                start = LocalFixSpacing.large,
                end = LocalFixSpacing.large,
                top = LocalFixSpacing.medium,
                bottom = LocalFixSpacing.large,
            ),
    ) {
        GharSetHeaderLine(label = "My account")

        Spacer(modifier = Modifier.height(LocalFixSpacing.large))
        ResidentIdentityCard(uiState)

        Spacer(modifier = Modifier.height(LocalFixSpacing.extraLarge))
        Text(
            text = "Contact details",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(LocalFixSpacing.medium))
        ResidentContactDetails(uiState)

        Spacer(modifier = Modifier.height(LocalFixSpacing.extraLarge))
        OutlinedButton(
            onClick = onSwitchRole,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(LocalFixRadius.medium),
        ) {
            Icon(
                imageVector = if (canSwitchWorkspace) Icons.Outlined.SwapHoriz else Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(LocalFixSpacing.small))
            Text(if (canSwitchWorkspace) "Switch workspace" else "Sign out")
        }
    }
}

@Composable
private fun ResidentIdentityCard(uiState: ResidentProfileUiState) {
    val displayName = uiState.name.ifBlank { "Resident" }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(LocalFixRadius.extraLarge),
    ) {
        Column(modifier = Modifier.padding(LocalFixSpacing.large)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = displayName.trim().take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(LocalFixSpacing.medium))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (uiState.statusLabel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
                        Text(
                            text = uiState.statusLabel,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(LocalFixSpacing.large))
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f))
            Spacer(modifier = Modifier.height(LocalFixSpacing.medium))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Apartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(LocalFixSpacing.medium))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.propertyName.ifBlank { "Property unavailable" },
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (uiState.unitLabel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
                        Text(
                            text = uiState.unitLabel,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResidentContactDetails(uiState: ResidentProfileUiState) {
    val hasEmail = uiState.email.isNotBlank()
    val hasPhone = uiState.phone.isNotBlank()
    if (!hasEmail && !hasPhone) {
        Text(
            text = "No contact details are available for this account.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(LocalFixRadius.large),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            if (hasEmail) ContactRow(Icons.Outlined.Email, "Email", uiState.email)
            if (hasEmail && hasPhone) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 68.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
            if (hasPhone) ContactRow(Icons.Outlined.Phone, "Phone", uiState.phone)
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(LocalFixSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = RoundedCornerShape(LocalFixRadius.small),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(LocalFixSpacing.medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
            Text(
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ResidentProfilePreview() {
    LocalFixTheme(darkTheme = false) {
        ResidentProfileScreen(
            uiState = ResidentProfileUiState.sample,
            onSwitchRole = {},
            canSwitchWorkspace = false,
        )
    }
}
