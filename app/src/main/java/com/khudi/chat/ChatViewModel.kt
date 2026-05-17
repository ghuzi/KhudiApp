package com.khudi.chat

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    val currentUser = mutableStateOf(User.USER_A)
    val messages = mutableStateListOf<ChatMessage>()
    val inputText = mutableStateOf("")
    val isModelReady = mutableStateOf(false)

    private var eventDetector: EventDetector? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                eventDetector = EventDetector(application)
                isModelReady.value = true
                messages.add(
                    ChatMessage(
                        sender = User.USER_A,
                        text = "✅ AI Model Ready!"
                    )
                )
            } catch (e: Exception) {
                messages.add(
                    ChatMessage(
                        sender = User.USER_A,
                        text = "❌ Model Error: ${e.message}"
                    )
                )
            }
        }
    }

    fun sendMessage() {
        val text = inputText.value.trim()
        if (text.isNotEmpty()) {
            messages.add(ChatMessage(sender = currentUser.value, text = text))
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val result = eventDetector?.detect(text)
                    if (result?.isEvent == true) {
                        messages.add(
                            ChatMessage(
                                sender = User.USER_A,
                                text = "🔔 Event detected! (${(result.confidence * 100).toInt()}% sure)"
                            )
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            inputText.value = ""
        }
    }

    fun toggleUser() {
        currentUser.value =
            if (currentUser.value == User.USER_A) User.USER_B else User.USER_A
    }

    fun onInputChanged(newText: String) {
        inputText.value = newText
    }

    override fun onCleared() {
        super.onCleared()
        eventDetector?.close()
    }
}