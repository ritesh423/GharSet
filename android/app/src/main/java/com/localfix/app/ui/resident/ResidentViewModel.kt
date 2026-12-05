package com.localfix.app.ui.resident

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.localfix.app.data.draft.RequestDraftRepository
import com.localfix.app.data.model.ResidentData
import com.localfix.app.data.model.RequestDeliveryState
import com.localfix.app.data.model.ResidentReviewDecision
import com.localfix.app.data.model.MaintenanceRequest
import com.localfix.app.data.model.NewMaintenanceRequest
import com.localfix.app.data.model.SavedRequestDraft
import com.localfix.app.data.model.AccessWindow
import com.localfix.app.data.model.ServiceCategory
import com.localfix.app.data.model.TicketStatus
import com.localfix.app.data.model.UrgencySuggestion
import com.localfix.app.data.resident.ResidentRepository
import com.localfix.app.data.resident.RequestSyncState
import com.localfix.app.data.resident.ResidentRequestEvent
import com.localfix.app.ui.home.MaintenanceRequestSummary
import com.localfix.app.ui.create.CreateRequestUiState
import com.localfix.app.ui.create.CreateRequestStep
import com.localfix.app.ui.create.RequestDraft
import com.localfix.app.ui.create.RequestDraftErrors
import com.localfix.app.ui.components.RequestLoadUiState
import com.localfix.app.ui.home.ResidentHomeUiState
import com.localfix.app.ui.home.ServiceCategoryType
import com.localfix.app.ui.home.ServiceCategory as ServiceCategoryItem
import com.localfix.app.ui.profile.ResidentProfileUiState
import com.localfix.app.ui.requestdetail.ResidentRequestDetailUiState
import com.localfix.app.ui.requestdetail.RequestDeliveryUiState
import com.localfix.app.ui.requestdetail.ReviewDeliveryUiState
import com.localfix.app.ui.requestdetail.ResidentReviewUiState
import com.localfix.app.ui.requestdetail.ResidentTimelineItem
import com.localfix.app.ui.requests.RequestFilter
import com.localfix.app.ui.requests.RequestStatusTone
import com.localfix.app.ui.requests.ResidentRequestItem
import com.localfix.app.ui.requests.ResidentRequestsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ResidentViewModel(
    private val repository: ResidentRepository,
    private val requestDraftRepository: RequestDraftRepository,
) : ViewModel() {
    private val selectedFilter = MutableStateFlow(RequestFilter.NEEDS_YOU)
    private val mutableCreateRequestState = MutableStateFlow(CreateRequestUiState())
    private val reviewState = MutableStateFlow(ResidentReviewState())
    private val deliveryActionState = MutableStateFlow(DeliveryActionState())
    private val mutableDiscardedRequestId = MutableStateFlow<String?>(null)
    private val requestTimelineState = MutableStateFlow(RequestTimelineState())
    private var hasEditedDraft = false

    val createRequestState = mutableCreateRequestState.asStateFlow()
    val discardedRequestId = mutableDiscardedRequestId.asStateFlow()

    init {
        viewModelScope.launch {
            val savedDraft = requestDraftRepository.observeDraft().first()
            if (!hasEditedDraft && savedDraft != null) {
                mutableCreateRequestState.update { state ->
                    state.copy(draft = savedDraft.toRequestDraft())
                }
            }
        }
        refreshRequests()
    }

    private val baseUiState = combine(
        repository.residentData,
        repository.requestSyncState,
        selectedFilter,
        reviewState,
        deliveryActionState,
        ::createResidentUiState,
    )

    val uiState = combine(baseUiState, requestTimelineState) { state, timelineState ->
        state.withTimeline(timelineState)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = createResidentUiState(
            repository.residentData.value,
            repository.requestSyncState.value,
            selectedFilter.value,
            reviewState.value,
            deliveryActionState.value,
        ),
    )

    fun selectRequestFilter(filter: RequestFilter) {
        selectedFilter.value = filter
    }

    fun refreshRequests() {
        viewModelScope.launch {
            repository.refreshRequests()
        }
    }

    fun openRequest(ticketId: String) {
        if (reviewState.value.ticketId != ticketId) {
            val request = repository.residentData.value.requests.find { it.id == ticketId }
            reviewState.value = ResidentReviewState(
                ticketId = ticketId,
                selectedDecision = request?.pendingReviewDecision,
                rating = request?.residentRating.takeIf {
                    request?.pendingReviewDecision == ResidentReviewDecision.CONFIRM
                },
                feedback = request?.residentFeedback.orEmpty(),
                submissionError = request?.reviewFailureMessage,
            )
        }
        if (deliveryActionState.value.ticketId != ticketId) {
            deliveryActionState.value = DeliveryActionState(ticketId = ticketId)
        }
        val request = repository.residentData.value.requests.find { it.id == ticketId }
        if (request?.deliveryState != RequestDeliveryState.SYNCED) {
            requestTimelineState.value = RequestTimelineState(ticketId = ticketId, hasLoaded = true)
            return
        }
        val currentTimeline = requestTimelineState.value
        if (currentTimeline.ticketId == ticketId &&
            (currentTimeline.isLoading || currentTimeline.hasLoaded)
        ) {
            return
        }
        requestTimelineState.value = RequestTimelineState(ticketId = ticketId, isLoading = true)
        viewModelScope.launch {
            runCatching { repository.listRequestEvents(ticketId) }
                .onSuccess { events ->
                    requestTimelineState.value = RequestTimelineState(
                        ticketId = ticketId,
                        events = events,
                        hasLoaded = true,
                    )
                }
                .onFailure {
                    requestTimelineState.value = RequestTimelineState(
                        ticketId = ticketId,
                        error = "Couldn't load this request's progress.",
                        hasLoaded = true,
                    )
                }
        }
    }

    fun retryFailedRequest(ticketId: String) {
        val ticket = repository.residentData.value.requests.find { it.id == ticketId } ?: return
        if (ticket.deliveryState != RequestDeliveryState.FAILED ||
            deliveryActionState.value.isWorking
        ) {
            return
        }
        deliveryActionState.value = DeliveryActionState(ticketId = ticketId, isWorking = true)
        viewModelScope.launch {
            runCatching { repository.retryFailedRequest(ticketId) }
                .onSuccess {
                    deliveryActionState.value = DeliveryActionState(ticketId = ticketId)
                }
                .onFailure {
                    deliveryActionState.value = DeliveryActionState(
                        ticketId = ticketId,
                        actionError = "Couldn't schedule the retry. Try again.",
                    )
                }
        }
    }

    fun discardFailedRequest(ticketId: String) {
        val ticket = repository.residentData.value.requests.find { it.id == ticketId } ?: return
        if (ticket.deliveryState != RequestDeliveryState.FAILED ||
            deliveryActionState.value.isWorking
        ) {
            return
        }
        deliveryActionState.value = DeliveryActionState(ticketId = ticketId, isWorking = true)
        viewModelScope.launch {
            runCatching { repository.discardFailedRequest(ticketId) }
                .onSuccess {
                    deliveryActionState.value = DeliveryActionState()
                    mutableDiscardedRequestId.value = ticketId
                }
                .onFailure {
                    deliveryActionState.value = DeliveryActionState(
                        ticketId = ticketId,
                        actionError = "Couldn't discard this request. Try again.",
                    )
                }
        }
    }

    fun consumeDiscardedRequest() {
        mutableDiscardedRequestId.value = null
    }

    fun selectReviewDecision(decision: ResidentReviewDecision) {
        reviewState.update { current ->
            current.copy(
                selectedDecision = decision,
                decisionError = null,
                ratingError = null,
                feedbackError = null,
                submissionError = null,
            )
        }
    }

    fun selectReviewRating(rating: Int) {
        reviewState.update { current ->
            current.copy(rating = rating, ratingError = null, submissionError = null)
        }
    }

    fun updateReviewFeedback(feedback: String) {
        reviewState.update { current ->
            current.copy(
                feedback = feedback.take(500),
                feedbackError = null,
                submissionError = null,
            )
        }
    }

    fun submitReview() {
        val current = reviewState.value
        val ticket = repository.residentData.value.requests.find {
            it.id == current.ticketId
        } ?: return
        if (ticket.status != TicketStatus.AWAITING_CONFIRMATION || current.isSubmitting) return

        val decisionError = if (current.selectedDecision == null) {
            "Choose whether the repair is complete"
        } else {
            null
        }
        val ratingError = if (
            current.selectedDecision == ResidentReviewDecision.CONFIRM && current.rating == null
        ) {
            "Choose a rating from 1 to 5"
        } else {
            null
        }
        val feedbackError = if (
            current.selectedDecision == ResidentReviewDecision.REQUEST_REWORK &&
            current.feedback.trim().length < 10
        ) {
            "Describe what still needs attention in at least 10 characters"
        } else {
            null
        }
        if (decisionError != null || ratingError != null || feedbackError != null) {
            reviewState.update {
                it.copy(
                    decisionError = decisionError,
                    ratingError = ratingError,
                    feedbackError = feedbackError,
                )
            }
            return
        }

        reviewState.update { it.copy(isSubmitting = true, submissionError = null) }
        viewModelScope.launch {
            runCatching {
                repository.reviewRequest(
                    ticketId = ticket.id,
                    expectedVersion = ticket.version,
                    decision = requireNotNull(current.selectedDecision),
                    rating = current.rating,
                    feedback = current.feedback.trim().ifBlank { null },
                )
            }.onSuccess {
                reviewState.update {
                    it.copy(isSubmitting = false, hasJustSubmitted = true)
                }
            }.onFailure {
                reviewState.update {
                    it.copy(
                        isSubmitting = false,
                        submissionError =
                            "Couldn't send your review. Refresh the request and try again.",
                    )
                }
            }
        }
    }

    fun startRequestDraft(category: ServiceCategory? = null) {
        if (category == null) return
        updateDraft { state ->
            state.copy(
                draft = state.draft.copy(category = category),
                errors = state.errors.copy(category = null),
            )
        }
    }

    fun updateDraftCategory(category: ServiceCategory) {
        updateDraft { state ->
            state.copy(
                draft = state.draft.copy(category = category),
                errors = state.errors.copy(category = null),
            )
        }
    }

    fun updateDraftTitle(title: String) {
        updateDraft { state ->
            state.copy(
                draft = state.draft.copy(title = title.take(80)),
                errors = state.errors.copy(title = null),
            )
        }
    }

    fun updateDraftDescription(description: String) {
        updateDraft { state ->
            state.copy(
                draft = state.draft.copy(description = description.take(500)),
                errors = state.errors.copy(description = null),
            )
        }
    }

    fun updateDraftUrgency(urgency: UrgencySuggestion) {
        updateDraft { state ->
            state.copy(draft = state.draft.copy(urgencySuggestion = urgency))
        }
    }

    fun updateDraftAccessWindow(accessWindow: AccessWindow) {
        updateDraft { state ->
            state.copy(draft = state.draft.copy(accessWindow = accessWindow))
        }
    }

    fun updateDraftPhoto(photoUri: String) {
        if (photoUri.isBlank()) {
            reportPhotoSelectionFailure()
            return
        }
        updateDraft { state ->
            state.copy(
                draft = state.draft.copy(photoUri = photoUri),
                photoError = null,
            )
        }
    }

    fun advanceRequestDraft() {
        when (mutableCreateRequestState.value.step) {
            CreateRequestStep.PROBLEM -> {
                val errors = mutableCreateRequestState.value.draft.validateProblem()
                if (errors.hasErrors) {
                    mutableCreateRequestState.update { it.copy(errors = errors) }
                } else {
                    mutableCreateRequestState.update {
                        it.copy(step = CreateRequestStep.EVIDENCE, errors = RequestDraftErrors())
                    }
                }
            }
            CreateRequestStep.EVIDENCE -> mutableCreateRequestState.update {
                it.copy(step = CreateRequestStep.VISIT)
            }
            CreateRequestStep.VISIT -> submitRequestDraft()
        }
    }

    fun retreatRequestDraft() {
        mutableCreateRequestState.update { state ->
            state.copy(
                step = when (state.step) {
                    CreateRequestStep.PROBLEM -> CreateRequestStep.PROBLEM
                    CreateRequestStep.EVIDENCE -> CreateRequestStep.PROBLEM
                    CreateRequestStep.VISIT -> CreateRequestStep.EVIDENCE
                },
            )
        }
    }

    fun removeDraftPhoto() {
        updateDraft { state ->
            state.copy(
                draft = state.draft.copy(photoUri = null),
                photoError = null,
            )
        }
    }

    fun reportPhotoSelectionFailure(
        message: String = "Couldn't keep access to that photo. Choose another one.",
    ) {
        mutableCreateRequestState.update { state ->
            state.copy(photoError = message)
        }
    }

    fun submitRequestDraft() {
        val draft = mutableCreateRequestState.value.draft
        val errors = draft.validate()
        if (errors.hasErrors) {
            mutableCreateRequestState.update { state -> state.copy(errors = errors) }
            return
        }

        mutableCreateRequestState.update { state ->
            state.copy(isSubmitting = true, submissionError = null)
        }
        viewModelScope.launch {
            runCatching {
                val requestId = repository.createRequest(draft.toNewRequest())
                requestDraftRepository.clearDraft()
                requestId
            }.onSuccess { requestId ->
                selectedFilter.value = RequestFilter.IN_PROGRESS
                mutableCreateRequestState.update { state ->
                    state.copy(
                        isSubmitting = false,
                        submittedRequestId = requestId,
                    )
                }
            }.onFailure {
                mutableCreateRequestState.update { state ->
                    state.copy(
                        isSubmitting = false,
                        submissionError = "Couldn't save the request. Try again.",
                    )
                }
            }
        }
    }

    fun consumeRequestSubmission() {
        mutableCreateRequestState.value = CreateRequestUiState()
    }

    fun discardRequestDraft() {
        mutableCreateRequestState.value = CreateRequestUiState()
        hasEditedDraft = true
        viewModelScope.launch {
            requestDraftRepository.clearDraft()
        }
    }

    private fun updateDraft(transform: (CreateRequestUiState) -> CreateRequestUiState) {
        mutableCreateRequestState.update(transform)
        hasEditedDraft = true
        val draft = mutableCreateRequestState.value.draft.toSavedDraft()
        viewModelScope.launch {
            requestDraftRepository.saveDraft(draft)
        }
    }

    companion object {
        fun factory(
            repository: ResidentRepository,
            requestDraftRepository: RequestDraftRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ResidentViewModel(repository, requestDraftRepository)
            }
        }
    }
}

private fun SavedRequestDraft.toRequestDraft(): RequestDraft = RequestDraft(
    clientRequestId = clientRequestId,
    category = category,
    title = title,
    description = description,
    urgencySuggestion = urgencySuggestion,
    accessWindow = accessWindow,
    photoUri = photoUri,
)

private fun RequestDraft.toSavedDraft(): SavedRequestDraft = SavedRequestDraft(
    clientRequestId = clientRequestId,
    category = category,
    title = title,
    description = description,
    urgencySuggestion = urgencySuggestion,
    accessWindow = accessWindow,
    photoUri = photoUri,
)

private fun RequestDraft.validate(): RequestDraftErrors = RequestDraftErrors(
    category = if (category == null) "Choose a service category" else null,
    title = if (title.trim().length < 5) "Enter at least 5 characters" else null,
    description = if (description.trim().length < 10) {
        "Describe the problem in at least 10 characters"
    } else {
        null
    },
)

private fun RequestDraft.validateProblem(): RequestDraftErrors = validate()

private fun RequestDraft.toNewRequest(): NewMaintenanceRequest = NewMaintenanceRequest(
    clientRequestId = clientRequestId,
    title = title.trim(),
    description = description.trim(),
    category = requireNotNull(category),
    urgencySuggestion = urgencySuggestion,
    accessWindow = accessWindow,
    photoUri = photoUri,
)

data class ResidentUiState(
    val home: ResidentHomeUiState,
    val requests: ResidentRequestsUiState,
    val profile: ResidentProfileUiState,
    val requestDetails: Map<String, ResidentRequestDetailUiState>,
)

private fun createResidentUiState(
    data: ResidentData,
    requestSyncState: RequestSyncState,
    selectedFilter: RequestFilter,
    reviewState: ResidentReviewState,
    deliveryActionState: DeliveryActionState,
): ResidentUiState {
    val visibleRequests = data.requests.filter { request ->
        when (selectedFilter) {
            RequestFilter.NEEDS_YOU -> request.needsResidentAction
            RequestFilter.IN_PROGRESS ->
                request.status !in terminalStatuses && !request.needsResidentAction
            RequestFilter.HISTORY -> request.status in terminalStatuses
        }
    }
    val activeRequest = data.requests.firstOrNull { request ->
        request.status !in terminalStatuses && request.status != TicketStatus.AWAITING_CONFIRMATION
    }
    val requestLoadState = requestSyncState.toLoadUiState(
        hasVisibleRequests = visibleRequests.isNotEmpty(),
    )

    return ResidentUiState(
        home = ResidentHomeUiState(
            residentName = data.account.name,
            propertyName = data.account.propertyName,
            unitLabel = data.account.unitLabel,
            activeRequestCount = data.requests.count { request ->
                request.status !in terminalStatuses &&
                    request.status != TicketStatus.AWAITING_CONFIRMATION
            },
            awaitingConfirmationCount = data.requests.count { request ->
                request.status == TicketStatus.AWAITING_CONFIRMATION &&
                    request.reviewDeliveryState != RequestDeliveryState.PENDING
            },
            activeRequest = activeRequest?.let { request ->
                MaintenanceRequestSummary(
                    id = request.id,
                    reference = request.reference,
                    title = request.title,
                    statusLabel = request.displayStatusLabel,
                    statusTone = request.displayStatusTone,
                    assignedWorker = request.assignedWorker,
                    nextActionTitle = request.nextActionTitle,
                    nextActionMessage = request.nextActionMessage,
                    updatedLabel = request.updatedLabel,
                )
            },
            categories = data.serviceCategories.map { category ->
                ServiceCategoryItem(
                    type = category.toUiType(),
                    label = category.label,
                )
            },
            requestLoadState = requestSyncState.toLoadUiState(
                hasVisibleRequests = data.requests.isNotEmpty(),
            ),
        ),
        requests = ResidentRequestsUiState(
            unitLabel = data.account.unitLabel,
            selectedFilter = selectedFilter,
            requests = visibleRequests.map { request ->
                ResidentRequestItem(
                    id = request.id,
                    reference = request.reference,
                    title = request.title,
                    category = request.category.label,
                    statusTone = request.displayStatusTone,
                    statusLabel = request.displayStatusLabel,
                    nextActionTitle = request.nextActionTitle,
                    nextActionMessage = request.nextActionMessage,
                    updatedLabel = request.updatedLabel,
                )
            },
            requestLoadState = requestLoadState,
        ),
        profile = ResidentProfileUiState(
            name = data.account.name,
            statusLabel = "Resident · Active",
            propertyName = data.account.propertyName,
            unitLabel = data.account.unitLabel,
            phone = data.account.phone,
            email = data.account.email,
        ),
        requestDetails = data.requests.associate { request ->
            request.id to request.toDetailUiState(
                reviewState.takeIf { it.ticketId == request.id },
                deliveryActionState.takeIf { it.ticketId == request.id },
            )
        },
    )
}

private val MaintenanceRequest.needsResidentAction: Boolean
    get() = deliveryState == RequestDeliveryState.FAILED ||
        (
            status == TicketStatus.AWAITING_CONFIRMATION &&
                reviewDeliveryState != RequestDeliveryState.PENDING
        )

private fun RequestSyncState.toLoadUiState(
    hasVisibleRequests: Boolean,
): RequestLoadUiState = when (this) {
    RequestSyncState.InitialLoading -> RequestLoadUiState.Loading
    RequestSyncState.Refreshing -> RequestLoadUiState.Refreshing
    RequestSyncState.Ready -> if (hasVisibleRequests) {
        RequestLoadUiState.Content
    } else {
        RequestLoadUiState.Empty
    }
    is RequestSyncState.Error -> if (hasPreviousResult || hasVisibleRequests) {
        RequestLoadUiState.Stale(message)
    } else {
        RequestLoadUiState.Failed(message)
    }
}

private fun MaintenanceRequest.toDetailUiState(
    reviewState: ResidentReviewState?,
    deliveryActionState: DeliveryActionState?,
): ResidentRequestDetailUiState =
    ResidentRequestDetailUiState(
        requestId = id,
        id = reference,
        title = title,
        description = description,
        categoryLabel = category.label,
        statusLabel = displayStatusLabel,
        statusTone = displayStatusTone,
        urgencyLabel = urgencySuggestion.label,
        accessWindowLabel = accessWindow.label,
        assignedWorker = assignedWorker,
        updatedLabel = updatedLabel,
        nextActionTitle = nextActionTitle,
        nextActionMessage = nextActionMessage,
        photoUri = photoUri,
        issuePhotoUrl = issuePhotoUrl,
        completionNote = completionNote,
        partsUsed = partsUsed,
        completionPhotoUrl = completionPhotoUrl,
        residentRating = residentRating,
        residentFeedback = residentFeedback,
        canReview = status == TicketStatus.AWAITING_CONFIRMATION &&
            reviewDeliveryState != RequestDeliveryState.PENDING,
        delivery = toDeliveryUiState(deliveryActionState),
        reviewDelivery = toReviewDeliveryUiState(),
        review = reviewState?.toUiState() ?: ResidentReviewUiState(
            selectedDecision = pendingReviewDecision,
            rating = residentRating.takeIf {
                pendingReviewDecision == ResidentReviewDecision.CONFIRM
            },
            feedback = residentFeedback.orEmpty(),
            submissionError = reviewFailureMessage,
        ),
    )

private fun MaintenanceRequest.toDeliveryUiState(
    actionState: DeliveryActionState?,
): RequestDeliveryUiState? = when (deliveryState) {
    RequestDeliveryState.SYNCED -> null
    RequestDeliveryState.PENDING -> RequestDeliveryUiState(
        title = "Waiting to send",
        message = "This request is saved on your device and will send automatically when connected.",
        canRetry = false,
        canDiscard = false,
    )
    RequestDeliveryState.FAILED -> RequestDeliveryUiState(
        title = "Request wasn't sent",
        message = assignedWorker,
        canRetry = true,
        canDiscard = true,
        isWorking = actionState?.isWorking == true,
        actionError = actionState?.actionError,
    )
}

private fun MaintenanceRequest.toReviewDeliveryUiState(): ReviewDeliveryUiState? =
    when (reviewDeliveryState) {
        RequestDeliveryState.SYNCED -> null
        RequestDeliveryState.PENDING -> ReviewDeliveryUiState(
            title = "Review waiting to send",
            message = "Your review is saved on this device and will send automatically when connected.",
            isFailure = false,
        )
        RequestDeliveryState.FAILED -> ReviewDeliveryUiState(
            title = "Review wasn't sent",
            message = reviewFailureMessage
                ?: "Check the latest request, update your review if needed, and submit it again.",
            isFailure = true,
        )
    }

private data class ResidentReviewState(
    val ticketId: String? = null,
    val selectedDecision: ResidentReviewDecision? = null,
    val rating: Int? = null,
    val feedback: String = "",
    val decisionError: String? = null,
    val ratingError: String? = null,
    val feedbackError: String? = null,
    val isSubmitting: Boolean = false,
    val submissionError: String? = null,
    val hasJustSubmitted: Boolean = false,
)

private data class DeliveryActionState(
    val ticketId: String? = null,
    val isWorking: Boolean = false,
    val actionError: String? = null,
)

private data class RequestTimelineState(
    val ticketId: String? = null,
    val events: List<ResidentRequestEvent> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasLoaded: Boolean = false,
)

private fun ResidentUiState.withTimeline(
    timelineState: RequestTimelineState,
): ResidentUiState {
    val ticketId = timelineState.ticketId ?: return this
    val detail = requestDetails[ticketId] ?: return this
    return copy(
        requestDetails = requestDetails + (
            ticketId to detail.copy(
                timeline = timelineState.events.map(ResidentRequestEvent::toTimelineItem),
                isTimelineLoading = timelineState.isLoading,
                timelineError = timelineState.error,
            )
        ),
    )
}

private fun ResidentRequestEvent.toTimelineItem() = ResidentTimelineItem(
    id = id,
    title = title,
    detail = detail,
    actorLabel = actorLabel,
    timeLabel = timeLabel,
)

private fun ResidentReviewState.toUiState() = ResidentReviewUiState(
    selectedDecision = selectedDecision,
    rating = rating,
    feedback = feedback,
    decisionError = decisionError,
    ratingError = ratingError,
    feedbackError = feedbackError,
    isSubmitting = isSubmitting,
    submissionError = submissionError,
    hasJustSubmitted = hasJustSubmitted,
)

private val MaintenanceRequest.reference: String
    get() = when {
        id.startsWith("LF-") -> id
        deliveryState != RequestDeliveryState.SYNCED -> "LOCAL-${id.take(8).uppercase()}"
        else -> "LF-${id.take(8).uppercase()}"
    }

private val MaintenanceRequest.displayStatusLabel: String
    get() = when (deliveryState) {
        RequestDeliveryState.PENDING -> "Waiting to send"
        RequestDeliveryState.FAILED -> "Send failed"
        RequestDeliveryState.SYNCED -> status.label
    }

private val MaintenanceRequest.displayStatusTone: RequestStatusTone
    get() = when (deliveryState) {
        RequestDeliveryState.PENDING -> RequestStatusTone.NEUTRAL
        RequestDeliveryState.FAILED -> RequestStatusTone.ATTENTION
        RequestDeliveryState.SYNCED -> status.tone
    }

private val MaintenanceRequest.nextActionTitle: String
    get() = when (deliveryState) {
        RequestDeliveryState.PENDING -> "Waiting to send"
        RequestDeliveryState.FAILED -> "Request wasn't sent"
        RequestDeliveryState.SYNCED -> when (status) {
            TicketStatus.OPEN -> "Awaiting assignment"
            TicketStatus.ASSIGNED -> "Worker assigned"
            TicketStatus.IN_PROGRESS -> "Repair in progress"
            TicketStatus.BLOCKED -> "The property team is helping"
            TicketStatus.AWAITING_CONFIRMATION -> "Ready for your review"
            TicketStatus.COMPLETED -> "Repair confirmed"
            TicketStatus.CANCELLED -> "Request cancelled"
        }
    }

private val MaintenanceRequest.nextActionMessage: String
    get() = when (deliveryState) {
        RequestDeliveryState.PENDING ->
            "Your request is saved on this device and will send automatically when connected."
        RequestDeliveryState.FAILED ->
            "Your details are still saved. Retry when the property team is reachable."
        RequestDeliveryState.SYNCED -> when (status) {
            TicketStatus.OPEN -> "The property manager has received your request."
            TicketStatus.ASSIGNED -> "$assignedWorker will handle your request."
            TicketStatus.IN_PROGRESS -> "$assignedWorker is working on your request."
            TicketStatus.BLOCKED ->
                "The repair cannot continue yet. The property manager owns the next step."
            TicketStatus.AWAITING_CONFIRMATION ->
                "The worker marked the repair complete. Check the result and respond."
            TicketStatus.COMPLETED -> "You accepted the finished repair."
            TicketStatus.CANCELLED -> "No further work is scheduled for this request."
        }
    }

private val terminalStatuses = setOf(
    TicketStatus.COMPLETED,
    TicketStatus.CANCELLED,
)

private val TicketStatus.label: String
    get() = when (this) {
        TicketStatus.OPEN -> "Open"
        TicketStatus.ASSIGNED -> "Assigned"
        TicketStatus.IN_PROGRESS -> "In progress"
        TicketStatus.BLOCKED -> "Blocked"
        TicketStatus.AWAITING_CONFIRMATION -> "Confirm repair"
        TicketStatus.COMPLETED -> "Completed"
        TicketStatus.CANCELLED -> "Cancelled"
    }

private val TicketStatus.tone: RequestStatusTone
    get() = when (this) {
        TicketStatus.OPEN,
        TicketStatus.ASSIGNED,
        TicketStatus.IN_PROGRESS,
        -> RequestStatusTone.ACTIVE
        TicketStatus.BLOCKED,
        TicketStatus.AWAITING_CONFIRMATION,
        -> RequestStatusTone.ATTENTION
        TicketStatus.COMPLETED -> RequestStatusTone.COMPLETED
        TicketStatus.CANCELLED -> RequestStatusTone.NEUTRAL
    }

private val UrgencySuggestion.label: String
    get() = when (this) {
        UrgencySuggestion.ROUTINE -> "Routine"
        UrgencySuggestion.SOON -> "Soon"
        UrgencySuggestion.URGENT -> "Urgent"
    }

private val AccessWindow.label: String
    get() = when (this) {
        AccessWindow.ANYTIME -> "Any time today"
        AccessWindow.MORNING -> "Morning · 8 AM–12 PM"
        AccessWindow.AFTERNOON -> "Afternoon · 12–4 PM"
        AccessWindow.EVENING -> "Evening · 4–8 PM"
    }

private fun ServiceCategory.toUiType(): ServiceCategoryType = when (this) {
    ServiceCategory.PLUMBING -> ServiceCategoryType.PLUMBING
    ServiceCategory.ELECTRICAL -> ServiceCategoryType.ELECTRICAL
    ServiceCategory.APPLIANCE -> ServiceCategoryType.APPLIANCE
    ServiceCategory.OTHER -> ServiceCategoryType.OTHER
}
