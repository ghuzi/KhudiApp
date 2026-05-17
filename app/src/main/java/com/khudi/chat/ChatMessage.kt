package com.khudi.chat

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Represents a single chat message.
 */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: User,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun formattedTime(): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

/**
 * Enum representing the two users of the app.
 */
enum class User(val displayName: String) {
    USER_A("User A"),
    USER_B("User B")
}
