package com.localfix.app.data.resident

import com.localfix.app.data.local.ResidentRequestStore
import com.localfix.app.data.remote.TicketApi
import com.localfix.app.data.remote.TicketApiException
import com.localfix.app.data.remote.SelectedPhotoUnavailableException
import kotlinx.coroutines.CancellationException
import java.io.IOException

class PendingRequestSyncer(
    private val ticketApi: TicketApi,
    private val residentRequestStore: ResidentRequestStore,
    private val onPhotoReleased: (String) -> Unit = {},
    private val onDiagnostic: (String) -> Unit = {},
) {
    suspend fun sync(
        clientRequestId: String,
        attemptCount: Int = 0,
    ): PendingRequestSyncResult {
        val pendingRequest = residentRequestStore.getPendingRequest(clientRequestId)
            ?: return PendingRequestSyncResult.SUCCESS
        return try {
            val createdTicket = ticketApi.createTicket(pendingRequest.toPayload())
            val syncedTicket = pendingRequest.photoUri?.let { photoUri ->
                try {
                    ticketApi.uploadIssuePhoto(createdTicket.id, photoUri)
                } catch (error: IOException) {
                    if (attemptCount < MAX_AUTOMATIC_ATTEMPTS) throw error
                    createdTicket
                } catch (error: TicketApiException) {
                    if (
                        attemptCount < MAX_AUTOMATIC_ATTEMPTS &&
                        (error.statusCode == 408 || error.statusCode == 429 || error.statusCode >= 500)
                    ) {
                        throw error
                    }
                    createdTicket
                } catch (_: SelectedPhotoUnavailableException) {
                    createdTicket
                }
            } ?: createdTicket
            residentRequestStore.completePendingRequest(
                clientRequestId = clientRequestId,
                ticket = syncedTicket.toResidentTicketEntity(),
            )
            pendingRequest.photoUri?.let { runCatching { onPhotoReleased(it) } }
            onDiagnostic("Request sent successfully")
            PendingRequestSyncResult.SUCCESS
        } catch (_: IOException) {
            onDiagnostic("Request send failed: connection error")
            retryOrFail(
                clientRequestId,
                attemptCount,
                "We couldn't reach the server. Check your connection, then retry this request.",
            )
        } catch (error: TicketApiException) {
            onDiagnostic("Request send failed: HTTP ${error.statusCode}")
            if (error.statusCode == 408 || error.statusCode == 429 || error.statusCode >= 500) {
                retryOrFail(
                    clientRequestId,
                    attemptCount,
                    "The server wasn't ready. Retry this request in a moment.",
                )
            } else {
                residentRequestStore.markRequestFailed(
                    clientRequestId,
                    when (error.statusCode) {
                        401 -> "Your sign-in expired. Sign in to your resident account and retry."
                        403 -> "This account can't send requests for this apartment. Sign in as its resident, then retry."
                        400, 413, 415 -> "The server rejected the request or photo. Check the photo and try again."
                        422 -> "Some request details were rejected. Please check them before retrying."
                        else -> "The request wasn't accepted. Your details are saved; please retry."
                    },
                )
                PendingRequestSyncResult.FAILURE
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            onDiagnostic("Request send failed: unexpected local error")
            residentRequestStore.markRequestFailed(
                clientRequestId,
                "This request wasn't sent. Its details are still saved on this device.",
            )
            PendingRequestSyncResult.FAILURE
        }
    }

    private suspend fun retryOrFail(
        clientRequestId: String,
        attemptCount: Int,
        message: String,
    ): PendingRequestSyncResult {
        if (attemptCount < MAX_AUTOMATIC_ATTEMPTS) return PendingRequestSyncResult.RETRY
        residentRequestStore.markRequestFailed(clientRequestId, message)
        return PendingRequestSyncResult.FAILURE
    }

    private companion object {
        const val MAX_AUTOMATIC_ATTEMPTS = 6
    }
}

enum class PendingRequestSyncResult {
    SUCCESS,
    RETRY,
    FAILURE,
}
