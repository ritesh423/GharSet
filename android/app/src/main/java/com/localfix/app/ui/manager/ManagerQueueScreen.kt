package com.localfix.app.ui.manager

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.localfix.app.ui.components.LocalFixScreenHeader
import com.localfix.app.ui.components.RequestLoadUiState
import com.localfix.app.ui.components.RequestStatePanel
import com.localfix.app.ui.components.RequestStatusBadge
import com.localfix.app.ui.components.RequestSyncNotice
import com.localfix.app.ui.requests.RequestStatusTone
import com.localfix.app.ui.theme.LocalFixRadius
import com.localfix.app.ui.theme.LocalFixSpacing
import com.localfix.app.ui.theme.LocalFixTheme

@Composable
fun ManagerQueueScreen(
    uiState: ManagerQueueUiState,
    onTicketClick: (String) -> Unit,
    onRetry: () -> Unit,
    onFilterSelected: (ManagerQueueFilter) -> Unit,
    onInviteResident: () -> Unit,
    onInviteWorker: () -> Unit = {},
    onSwitchRole: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onSwitchRole)
    var accessMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val emptyCopy = when (uiState.selectedFilter) {
        ManagerQueueFilter.NEEDS_ASSIGNMENT -> "No requests need assignment" to
            "New resident requests will appear here."
        ManagerQueueFilter.URGENT -> "No urgent requests" to
            "Urgent resident suggestions and priorities will appear here."
        ManagerQueueFilter.BLOCKED -> "No blocked repairs" to
            "Repairs that need manager intervention will appear here."
        ManagerQueueFilter.RESIDENT_REVIEW -> "No repairs awaiting review" to
            "Completed work waiting for a resident response will appear here."
        ManagerQueueFilter.ALL -> "The active queue is clear" to
            "New resident requests will appear here."
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("manager-queue"),
    ) {
        item {
            LocalFixScreenHeader(
                eyebrow = uiState.propertyName,
                title = "Property queue",
                subtitle = "Prioritize requests and send the right worker.",
            )
        }
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(LocalFixSpacing.medium),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(LocalFixRadius.large),
            ) {
                Column(modifier = Modifier.padding(LocalFixSpacing.medium)) {
                    Text(
                        text = "TODAY'S OVERVIEW",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = uiState.summary.activeRequests.toString(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Column(modifier = Modifier.padding(start = LocalFixSpacing.small)) {
                            Text(
                                text = "Active requests",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${uiState.summary.needsAssignment} need assignment · " +
                                    "${uiState.summary.blocked} blocked",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(top = LocalFixSpacing.medium),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Box(modifier = Modifier.align(Alignment.End)) {
                        TextButton(
                            onClick = { accessMenuExpanded = true },
                            modifier = Modifier.testTag("manager-access-menu"),
                        ) {
                            Icon(Icons.Outlined.PersonAdd, contentDescription = null)
                            Text(
                                text = "Manage access",
                                modifier = Modifier.padding(start = LocalFixSpacing.extraSmall),
                            )
                        }
                        DropdownMenu(
                            expanded = accessMenuExpanded,
                            onDismissRequest = { accessMenuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Invite a resident") },
                                onClick = {
                                    accessMenuExpanded = false
                                    onInviteResident()
                                },
                                modifier = Modifier.testTag("manager-invite-resident"),
                            )
                            DropdownMenuItem(
                                text = { Text("Invite a worker") },
                                onClick = {
                                    accessMenuExpanded = false
                                    onInviteWorker()
                                },
                                modifier = Modifier.testTag("manager-invite-worker"),
                            )
                        }
                    }
                }
            }
        }
        item {
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = LocalFixSpacing.medium,
                ),
                horizontalArrangement = Arrangement.spacedBy(LocalFixSpacing.small),
            ) {
                items(
                    items = ManagerQueueFilter.entries,
                    key = ManagerQueueFilter::name,
                ) { filter ->
                    FilterChip(
                        selected = uiState.selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        modifier = Modifier.testTag(
                            "manager-filter-${filter.name.lowercase()}",
                        ),
                        label = {
                            Text("${filter.label} ${uiState.filterCounts[filter] ?: 0}")
                        },
                    )
                }
            }
        }
        item {
            Text(
                text = uiState.selectedFilter.label,
                modifier = Modifier.padding(
                    start = LocalFixSpacing.large,
                    end = LocalFixSpacing.large,
                    top = LocalFixSpacing.medium,
                    bottom = LocalFixSpacing.small,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        if (uiState.loadState is RequestLoadUiState.Refreshing ||
            uiState.loadState is RequestLoadUiState.Stale
        ) {
            item {
                RequestSyncNotice(
                    state = uiState.loadState,
                    onRetry = onRetry,
                    modifier = Modifier.padding(
                        horizontal = LocalFixSpacing.medium,
                        vertical = LocalFixSpacing.extraSmall,
                    ),
                )
            }
        }
        if (uiState.loadState is RequestLoadUiState.Loading ||
            uiState.loadState is RequestLoadUiState.Failed ||
            uiState.tickets.isEmpty()
        ) {
            item {
                RequestStatePanel(
                    state = when {
                        uiState.loadState is RequestLoadUiState.Loading -> uiState.loadState
                        uiState.loadState is RequestLoadUiState.Failed -> uiState.loadState
                        else -> RequestLoadUiState.Empty
                    },
                    emptyTitle = emptyCopy.first,
                    emptyMessage = emptyCopy.second,
                    onRetry = onRetry,
                    modifier = Modifier.padding(horizontal = LocalFixSpacing.medium),
                )
            }
        } else {
            items(
                items = uiState.tickets,
                key = ManagerTicketItem::id,
            ) { ticket ->
                ManagerTicketCard(
                    ticket = ticket,
                    onClick = { onTicketClick(ticket.id) },
                    modifier = Modifier.padding(
                        horizontal = LocalFixSpacing.medium,
                        vertical = LocalFixSpacing.extraSmall,
                    ),
                )
            }
        }
        item {
            OutlinedButton(
                onClick = onSwitchRole,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(LocalFixSpacing.medium),
                shape = RoundedCornerShape(LocalFixRadius.medium),
            ) {
                Text("Switch workspace")
            }
        }
        item { Spacer(modifier = Modifier.height(LocalFixSpacing.large)) }
    }
}

@Composable
private fun ManagerTicketCard(
    ticket: ManagerTicketItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("manager-ticket-${ticket.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(LocalFixRadius.large),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(LocalFixSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = ticket.reference,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = ticket.unitLabel,
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    RequestStatusBadge(
                        label = ticket.statusLabel,
                        tone = ticket.statusTone,
                    )
                }
                Spacer(modifier = Modifier.height(LocalFixSpacing.small))
                Text(text = ticket.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
                Text(
                    text = "${ticket.categoryLabel} · Resident suggested ${ticket.urgencyLabel.lowercase()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(LocalFixSpacing.small))
                Text(
                    text = ticket.assignedWorker?.let { "Assigned to $it" }
                        ?: "Awaiting worker assignment",
                    color = if (ticket.assignedWorker == null) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = ticket.updatedLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ManagerQueuePreview() {
    LocalFixTheme(darkTheme = false) {
        ManagerQueueScreen(
            uiState = ManagerQueueUiState(
                propertyName = "Lakeview Residency",
                summary = ManagerSummaryUiState(
                    activeRequests = 2,
                    needsAssignment = 1,
                    assigned = 1,
                    inProgress = 0,
                    blocked = 0,
                    awaitingConfirmation = 0,
                    completed = 0,
                ),
                tickets = listOf(
                    ManagerTicketItem(
                        id = "1",
                        reference = "LF-90000000",
                        unitLabel = "Apartment A-204",
                        title = "Bathroom pipe is leaking",
                        categoryLabel = "Plumbing",
                        urgencyLabel = "Soon",
                        statusLabel = "Needs assignment",
                        statusTone = RequestStatusTone.ACTIVE,
                        assignedWorker = null,
                        updatedLabel = "Updated 12 min ago",
                    ),
                ),
                loadState = RequestLoadUiState.Content,
            ),
            onTicketClick = {},
            onRetry = {},
            onFilterSelected = {},
            onInviteResident = {},
            onSwitchRole = {},
        )
    }
}
