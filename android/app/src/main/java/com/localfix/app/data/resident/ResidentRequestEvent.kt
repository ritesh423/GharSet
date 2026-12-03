package com.localfix.app.data.resident

data class ResidentRequestEvent(
    val id: String,
    val title: String,
    val detail: String?,
    val actorLabel: String,
    val timeLabel: String,
    val ticketVersion: Int,
)
