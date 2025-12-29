package ru.yandex.praktikumchatapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.retryWhen

class ChatRepository(
    private val api: ChatApi = ChatApi()
) {

    fun getReplyMessage(): Flow<String> {
        return api.getReply()
            .retryWhen { cause, attempt ->
                if (cause is Exception && attempt < 3){
                    println("Exception caught, attempt: $attempt")
                    val delay = 1000L * (1 shl attempt.toInt())
                    delay(delay)
                    true
                } else {
                    false
                }
            }
            .catch { e ->
                if (e is Exception) {
                    emit("Не удалось получить ответ после нескольких попыток")
                    emitAll(getReplyMessage())
                } else {
                    throw e
                }
            }
    }
}