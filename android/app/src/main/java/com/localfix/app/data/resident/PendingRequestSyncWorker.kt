package com.localfix.app.data.resident

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import android.util.Log
import com.localfix.app.LocalFixApplication

class PendingRequestSyncWorker(
    appContext: Context,
    workerParameters: WorkerParameters,
) : CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        val clientRequestId = inputData.getString(
            WorkManagerPendingRequestSyncScheduler.CLIENT_REQUEST_ID_KEY,
        ) ?: return Result.failure()
        val application = applicationContext as LocalFixApplication
        val ownerUid = inputData.getString(WorkManagerPendingRequestSyncScheduler.OWNER_UID_KEY)
        val currentUid = application.appContainer.authRepository?.currentUser?.firebaseUid
        if (ownerUid != null && currentUid != ownerUid) {
            Log.i("LocalFixSync", "Request paused: signed-in account differs from creator")
            return Result.retry()
        }
        Log.i("LocalFixSync", "Request send starting; attempt=$runAttemptCount; signedIn=${currentUid != null}")
        return when (application.appContainer.pendingRequestSyncer.sync(clientRequestId, runAttemptCount)) {
            PendingRequestSyncResult.SUCCESS -> Result.success()
            PendingRequestSyncResult.RETRY -> Result.retry()
            PendingRequestSyncResult.FAILURE -> Result.failure()
        }
    }
}
