package com.localfix.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.localfix.app.data.AppContainer
import com.localfix.app.data.model.TicketStatus
import com.localfix.app.data.draft.InMemoryRequestDraftRepository
import com.localfix.app.data.draft.RequestDraftRepository
import com.localfix.app.data.manager.ManagerRepository
import com.localfix.app.data.manager.SampleManagerRepository
import com.localfix.app.data.resident.ResidentRepository
import com.localfix.app.data.resident.SampleResidentRepository
import com.localfix.app.data.worker.SampleWorkerRepository
import com.localfix.app.data.worker.WorkerRepository
import org.junit.Rule
import org.junit.Test

class LocalFixNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun residentCanMoveBetweenMainDestinationsAndSwitchWorkspace() {
        composeRule.setContent {
            LocalFixApp(testAppContainer())
        }

        composeRule.onNodeWithText("Choose your workspace").assertIsDisplayed()
        composeRule.onNodeWithText("Resident").performClick()
        composeRule.onNodeWithText("Home repairs, handled.").assertIsDisplayed()
        composeRule.onNodeWithText("Leaking kitchen tap").performClick()
        composeRule.onNodeWithText("The tap keeps dripping even when fully closed.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Morning · 8 AM–12 PM").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Home repairs, handled.").assertIsDisplayed()
        composeRule.onNodeWithText("Report an issue").performClick()
        composeRule.onNodeWithText("Describe the problem").assertIsDisplayed()
        composeRule.onNodeWithTag("request-category-plumbing").performClick()
        composeRule.onNodeWithTag("request-title").performTextInput("Water dripping below sink")
        composeRule.onNodeWithTag("request-description").performTextInput(
            "Water collects below the kitchen sink after using the tap.",
        )
        composeRule.onNodeWithTag("next-request-step").performScrollTo().performClick()
        composeRule.onNodeWithText("Add evidence").assertIsDisplayed()
        composeRule.onNodeWithTag("next-request-step").performScrollTo().performClick()
        composeRule.onNodeWithText("Plan the visit").assertIsDisplayed()
        composeRule.onNodeWithTag("submit-request").performScrollTo().performClick()
        composeRule.onNodeWithText("My requests").assertIsDisplayed()
        composeRule.onNodeWithText("Water dripping below sink").assertIsDisplayed()
        composeRule.onNodeWithText("Water dripping below sink").performClick()
        composeRule.onNodeWithText(
            "Water collects below the kitchen sink after using the tap.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("The property manager has received your request.")
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithTag("resident-nav-resident/requests").performClick()
        composeRule.onNodeWithText("My requests").assertIsDisplayed()
        composeRule.onNodeWithTag("request-filter-history").performClick()
        composeRule.onNodeWithText("Washing machine vibration").assertIsDisplayed()

        composeRule.onNodeWithTag("resident-nav-resident/profile").performClick()
        composeRule.onNodeWithText("Your apartment and contact details.").assertIsDisplayed()
        composeRule.onNodeWithText("Switch workspace").performClick()

        composeRule.onNodeWithText("Choose your workspace").assertIsDisplayed()
    }

    @Test
    fun residentCanReviewWorkerEvidenceAndConfirmTheRepair() {
        val container = testAppContainer()
        composeRule.setContent {
            LocalFixApp(container)
        }

        composeRule.onNodeWithText("Resident").performClick()
        composeRule.onNodeWithTag("resident-nav-resident/requests").performClick()
        composeRule.onNodeWithText("Bedroom switch sparking").performClick()
        composeRule.onNodeWithText("Replaced the damaged switch and tested it safely.")
            .assertIsDisplayed()

        composeRule.onNodeWithTag("request-detail").performScrollToIndex(5)
        composeRule.onNodeWithTag("resident-review-confirm").performClick()
        composeRule.onNodeWithTag("resident-rating-5").performClick()
        composeRule.onNodeWithTag("resident-submit-review").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            container.residentRepository.residentData.value.requests.any {
                it.id == "LF-1018" && it.status == TicketStatus.COMPLETED
            }
        }
        composeRule.onNodeWithTag("request-detail").performScrollToIndex(7)
        composeRule.onNodeWithText("Your review").assertIsDisplayed()
        composeRule.onNodeWithText("5 out of 5").assertIsDisplayed()
    }

    @Test
    fun managerCanAssignAnOpenRequestAndReturnToQueue() {
        composeRule.setContent {
            LocalFixApp(testAppContainer())
        }

        composeRule.onNodeWithText("Property manager").performClick()
        composeRule.onNodeWithText("Property queue").assertIsDisplayed()
        composeRule.onNodeWithText("Bathroom pipe is leaking").performClick()
        composeRule.onNodeWithText("Set final priority").assertIsDisplayed()
        composeRule.onNodeWithTag("manager-priority-soon").performClick()
        composeRule.onNodeWithText("Arun Kumar").performClick()
        composeRule.onNodeWithTag("manager-assignment").performScrollToIndex(8)
        composeRule.onNodeWithTag("manager-assign-ticket").performClick()

        composeRule.onNodeWithText("Property queue").assertIsDisplayed()
        composeRule.onNodeWithText("No requests need assignment").assertIsDisplayed()
    }

    @Test
    fun workerCanOpenAnAssignedJobAndStartWork() {
        composeRule.setContent {
            LocalFixApp(testAppContainer())
        }

        composeRule.onNodeWithText("Maintenance worker").performClick()
        composeRule.onNodeWithText("My jobs").assertIsDisplayed()
        composeRule.onNodeWithText("Bathroom pipe is leaking").performClick()
        composeRule.onNodeWithText("Morning · 8 AM–12 PM").assertIsDisplayed()
        composeRule.onNodeWithText(
            "The lower pipe joint is still dripping after using the sink.",
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("worker-start-job").performClick()

        composeRule.onNodeWithTag("worker-job-detail").performScrollToIndex(3)
        composeRule.onNodeWithText("Work started").assertIsDisplayed()
        composeRule.onNodeWithTag("worker-job-detail").performScrollToIndex(0)
        composeRule.onNodeWithText("In progress").assertIsDisplayed()
        composeRule.onNodeWithTag("worker-job-detail").performScrollToIndex(5)
        composeRule.onNodeWithTag("worker-history").assertIsDisplayed()
    }

    private fun testAppContainer(): AppContainer = object : AppContainer {
        override val residentRepository: ResidentRepository = SampleResidentRepository()
        override val managerRepository: ManagerRepository = SampleManagerRepository()
        override val workerRepository: WorkerRepository = SampleWorkerRepository()
        override val requestDraftRepository: RequestDraftRepository =
            InMemoryRequestDraftRepository()
    }
}
