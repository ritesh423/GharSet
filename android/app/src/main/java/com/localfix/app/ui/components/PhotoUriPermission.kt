package com.localfix.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns

private const val MAX_PHOTO_BYTES = 5 * 1024 * 1024

fun issuePhotoSelectionError(context: Context, uri: Uri): String? {
    val size = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                val sizeColumn = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeColumn >= 0 && cursor.moveToFirst() && !cursor.isNull(sizeColumn)) {
                    cursor.getLong(sizeColumn)
                } else {
                    null
                }
            }
    }.getOrNull()
    return if (size != null && size > MAX_PHOTO_BYTES) {
        "This photo is over 5 MB. Choose a smaller one."
    } else {
        null
    }
}

fun persistPhotoAccess(context: Context, uri: Uri): Boolean = runCatching {
    context.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
    )
}.isSuccess

fun releasePhotoAccess(context: Context, photoUri: String) {
    runCatching {
        context.contentResolver.releasePersistableUriPermission(
            Uri.parse(photoUri),
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
    }
}
