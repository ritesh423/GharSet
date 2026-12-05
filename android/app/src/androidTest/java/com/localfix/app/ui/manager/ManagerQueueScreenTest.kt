package com.localfix.app.ui.manager

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.localfix.app.ui.components.RequestLoadUiState
import com.localfix.app.ui.theme.LocalFixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class ManagerQueueScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun managerQueueShowsTheBackendOperationsSummary() {
        var selectedFilter: ManagerQueueFilter? = null
        composeRule.setContent {
            LocalFixTheme {
                ManagerQueueScreen(
                    uiState = ManagerQueueUiState(
                        propertyName = "Lakeview Residency",
                        summary = ManagerSummaryUiState(
                            activeRequests = 4,
                            needsAssignment = 1,
                            assigned = 1,
                            inProgress = 1,
                            blocked = 0,
                            awaitingConfirmation = 1,
                            completed = 3,
                        ),
                        selectedFilter = ManagerQueueFilter.NEEDS_ASSIGNMENT,
                        filterCounts = mapOf(
                            ManagerQueueFilter.NEEDS_ASSIGNMENT to 1,
                            ManagerQueueFilter.URGENT to 1,
                            ManagerQueueFilter.BLOCKED to 0,
                            ManagerQueueFilter.RESIDENT_REVIEW to 1,
                            ManagerQueueFilter.ALL to 4,
                        ),
                        tickets = emptyList(),
                        loadState = RequestLoadUiState.Empty,
                    ),
                    onTicketClick = {},
                    onRetry = {},
                    onFilterSelected = { selectedFilter = it },
                    onInviteResident = {},
                    onSwitchRole = {},
                )
            }
        }

        composeRule.onNodeWithText("Active requests").assertIsDisplayed()
        composeRule.onNodeWithText("1 need assignment · 0 blocked").assertIsDisplayed()
        composeRule.onNodeWithText("Needs assignment 1").assertIsDisplayed()
        composeRule.onNodeWithText("Blocked 0").assertIsDisplayed()
        composeRule.onNodeWithText("Resident review 1").assertIsDisplayed()

        composeRule.onNodeWithText("Urgent 1").performClick()
        assertEquals(ManagerQueueFilter.URGENT, selectedFilter)

        composeRule.onNodeWithTag("manager-access-menu").performClick()
        composeRule.onNodeWithText("Invite a resident").assertIsDisplayed()
        composeRule.onNodeWithText("Invite a worker").assertIsDisplayed()
    }
}
