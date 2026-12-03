package com.localfix.app.ui.create

import com.localfix.app.data.model.AccessWindow
import com.localfix.app.data.model.ServiceCategory
import com.localfix.app.data.model.UrgencySuggestion
import java.util.UUID

data class CreateRequestUiState(
    val draft: RequestDraft = RequestDraft(),
    val errors: RequestDraftErrors = RequestDraftErrors(),
    val step: CreateRequestStep = CreateRequestStep.PROBLEM,
    val isSubmitting: Boolean = false,
    val submissionError: String? = null,
    val submittedRequestId: String? = null,
    val photoError: String? = null,
)

enum class CreateRequestStep(
    val number: Int,
    val title: String,
    val supportingText: String,
) {
    PROBLEM(
        number = 1,
        title = "Describe the problem",
        supportingText = "Tell the maintenance team what needs attention.",
    ),
    EVIDENCE(
        number = 2,
        title = "Add evidence",
        supportingText = "A photo and urgency help the team prepare.",
    ),
    VISIT(
        number = 3,
        title = "Plan the visit",
        supportingText = "Choose an access time and review your request.",
    ),
}

data class RequestDraft(
    val clientRequestId: String = UUID.randomUUID().toString(),
    val category: ServiceCategory? = null,
    val title: String = "",
    val description: String = "",
    val urgencySuggestion: UrgencySuggestion = UrgencySuggestion.ROUTINE,
    val accessWindow: AccessWindow = AccessWindow.ANYTIME,
    val photoUri: String? = null,
)

data class RequestDraftErrors(
    val category: String? = null,
    val title: String? = null,
    val description: String? = null,
) {
    val hasErrors: Boolean
        get() = category != null || title != null || description != null
}
