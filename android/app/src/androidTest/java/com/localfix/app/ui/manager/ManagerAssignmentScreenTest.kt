package com.localfix.app.ui.manager

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.localfix.app.data.model.ServiceCategory
import com.localfix.app.ui.theme.LocalFixTheme
import org.junit.Rule
import org.junit.Test

class ManagerAssignmentScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun managerSeesWhenAvailableWorkerDoesNotMatchRequestCategory() {
        composeRule.setContent {
            LocalFixTheme(darkTheme = false) {
                ManagerAssignmentScreen(
                    uiState = ManagerAssignmentUiState(
                        ticket = ManagerAssignmentTicket(
                            id = "ticket-1",
                            reference = "LF-00000001",
                            unitLabel = "Apartment A-204",
                            title = "Switch board shock",
                            description = "The switch board gives a shock when touched.",
                            categoryLabel = "Appliance",
                            urgencyLabel = "Urgent",
                            accessWindowLabel = "Afternoon · 12–4 PM",
                            statusLabel = "Open",
                            assignedWorker = null,
                            canBeAssigned = true,
                            version = 1,
                        ),
                        workers = listOf(
                            ManagerWorkerItem(
                                id = "worker-1",
                                name = "Pratap Singh",
                                specialty = ServiceCategory.PLUMBING,
                                specialtyLabel = "Plumbing",
                                isRecommended = false,
                            ),
                        ),
                    ),
                    onBack = {},
                    onPrioritySelected = {},
                    onWorkerSelected = {},
                    onAssign = {},
                )
            }
        }

        composeRule.onNodeWithTag("manager-assignment").performScrollToNode(
            hasText(
                "No appliance specialist is available. Choose another worker only if they can handle this issue.",
            ),
        )
        composeRule.onNodeWithText(
            "No appliance specialist is available. Choose another worker only if they can handle this issue.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Pratap Singh").assertIsDisplayed()
        composeRule.onNodeWithText("Plumbing").assertIsDisplayed()
    }

    @Test
    fun managerSeesHowToProceedWhenNoWorkersAreAvailable() {
        composeRule.setContent {
            LocalFixTheme(darkTheme = false) {
                ManagerAssignmentScreen(
                    uiState = ManagerAssignmentUiState(
                        ticket = ManagerAssignmentTicket(
                            id = "ticket-1",
                            reference = "LF-00000001",
                            unitLabel = "Apartment A-204",
                            title = "Switch board shock",
                            description = "The switch board gives a shock when touched.",
                            categoryLabel = "Appliance",
                            urgencyLabel = "Urgent",
                            accessWindowLabel = "Afternoon · 12–4 PM",
                            statusLabel = "Open",
                            assignedWorker = null,
                            canBeAssigned = true,
                            version = 1,
                        ),
                    ),
                    onBack = {},
                    onPrioritySelected = {},
                    onWorkerSelected = {},
                    onAssign = {},
                )
            }
        }

        composeRule.onNodeWithTag("manager-assignment").performScrollToNode(
            hasText("No workers are available yet. Invite a worker from the property queue."),
        )
        composeRule.onNodeWithText(
            "No workers are available yet. Invite a worker from the property queue.",
        ).assertIsDisplayed()
    }
}
