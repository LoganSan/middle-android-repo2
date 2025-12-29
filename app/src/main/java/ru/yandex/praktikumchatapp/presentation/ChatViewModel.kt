package ru.yandex.praktikumchatapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import ru.yandex.praktikumchatapp.data.ChatRepository

class ChatViewModel(
    val isWithReplies: Boolean = true
) : ViewModel() {

    private val repository = ChatRepository()

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state

    // TODO Задание 4: замените messages и shouldShowKeyboard на state

    init {
        viewModelScope.launch {
            while (isWithReplies) {
                repository.getReplyMessage().collect { response ->

                    val currentMessages = _state.value.messages
                    val newMessages =
                        currentMessages + Message.OtherMessage(response)

                    _state.updateAndGet {
                        it.copy(
                            messages = newMessages,
                            shouldShowKeyboard = _state.value.shouldShowKeyboard || currentMessages.isEmpty()
                        )
                    }
                }
            }
        }
    }

    fun sendMyMessage(messageText: String) {
        val currentMessages = _state.value.messages
        val newMessages = currentMessages + Message.MyMessage(messageText)
        _state.updateAndGet {
            it.copy(
                messages = newMessages
            )
        }
    }

    data class ChatState(
        val messages: List<Message> = emptyList(),
        val shouldShowKeyboard: Boolean = false
    )
}