package com.localfix.app.ui.create

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.localfix.app.ui.theme.LocalFixTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreateRequestScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectedPhotoCanBePreviewedAndRemoved() {
        var removeCalled = false
        composeRule.setContent {
            LocalFixTheme {
                CreateRequestScreen(
                    uiState = CreateRequestUiState(
                        draft = RequestDraft(
                            photoUri = "content://localfix/photo/test",
                        ),
                        step = CreateRequestStep.EVIDENCE,
                    ),
                    onBack = {},
                    onDiscard = {},
                    onCategorySelected = {},
                    onTitleChanged = {},
                    onDescriptionChanged = {},
                    onUrgencySelected = {},
                    onAccessWindowSelected = {},
                    onPhotoSelected = {},
                    onPhotoRemoved = { removeCalled = true },
                    onPhotoSelectionFailed = {},
                    onNext = {},
                    onPrevious = {},
                    onSubmit = {},
                )
            }
        }

        composeRule.onNodeWithText("Photo attached").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("request-photo-preview").assertIsDisplayed()
        composeRule.onNodeWithTag("remove-request-photo").performClick()

        assertTrue(removeCalled)
    }

    @Test
    fun visitStepShowsFinalReviewAndSubmitAction() {
        composeRule.setContent {
            LocalFixTheme {
                CreateRequestScreen(
                    uiState = CreateRequestUiState(
                        draft = RequestDraft(
                            category = com.localfix.app.data.model.ServiceCategory.PLUMBING,
                            title = "Water dripping below sink",
                            description = "Water collects below the kitchen sink after using the tap.",
                        ),
                        step = CreateRequestStep.VISIT,
                    ),
                    onBack = {},
                    onDiscard = {},
                    onCategorySelected = {},
                    onTitleChanged = {},
                    onDescriptionChanged = {},
                    onUrgencySelected = {},
                    onAccessWindowSelected = {},
                    onPhotoSelected = {},
                    onPhotoRemoved = {},
                    onPhotoSelectionFailed = {},
                    onNext = {},
                    onPrevious = {},
                    onSubmit = {},
                )
            }
        }

        composeRule.onNodeWithText("Step 3 of 3").assertIsDisplayed()
        composeRule.onNodeWithText("Review request").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Water dripping below sink").assertIsDisplayed()
        composeRule.onNodeWithTag("submit-request").performScrollTo().assertIsDisplayed()
    }
}
