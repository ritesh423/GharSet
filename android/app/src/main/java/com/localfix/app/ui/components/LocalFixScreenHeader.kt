package com.localfix.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.localfix.app.ui.requests.RequestStatusTone
import com.localfix.app.ui.theme.LocalFixSpacing
import com.localfix.app.ui.theme.LocalScreenColors

@Composable
fun LocalFixScreenHeader(
    title: String,
    subtitle: String,
    eyebrow: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier.padding(
                start = LocalFixSpacing.large,
                end = LocalFixSpacing.large,
                top = LocalFixSpacing.medium,
                bottom = LocalFixSpacing.medium,
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LocalFixSpacing.small),
            ) {
                GharSetWordmark(width = 100.dp)
                Text(
                    text = eyebrow,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(LocalFixSpacing.small))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
            Text(
                text = subtitle,
                color = LocalScreenColors.current.mutedText,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun LocalFixTaskHeader(
    title: String,
    reference: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    statusLabel: String? = null,
    statusTone: RequestStatusTone? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = LocalFixSpacing.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LocalFixSpacing.small),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = reference,
                modifier = Modifier.weight(1f),
                color = LocalScreenColors.current.mutedText,
                style = MaterialTheme.typography.labelMedium,
            )
            if (statusLabel != null && statusTone != null) {
                RequestStatusBadge(label = statusLabel, tone = statusTone)
            }
        }
        Text(
            text = title,
            modifier = Modifier.padding(
                start = LocalFixSpacing.large,
                end = LocalFixSpacing.large,
                top = LocalFixSpacing.small,
                bottom = LocalFixSpacing.large,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
