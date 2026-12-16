package com.kb.chat.server

import com.kb.chat.proto.ChatMessage
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import java.util.concurrent.CopyOnWriteArraySet

interface ChatListener {
    fun deliver(msg: ChatMessage)
}

@Component
class ChatEngine(private val repo: MessageRepository) {
    private val listeners = CopyOnWriteArraySet<ChatListener>()
    private val lock = Any()

    fun join(listener: ChatListener) {
        listeners.add(listener)
    }

    fun leave(listener: ChatListener) {
        listeners.remove(listener)
    }

    fun history(limit: Int): List<ChatMessage> {
        val safeLimit = if (limit in 1..100) limit else 50
        return repo.findAllByOrderByTimestampMsDesc(PageRequest.of(0, safeLimit))
            .reversed()
            .map {
                ChatMessage.newBuilder()
                    .setSender(it.sender)
                    .setText(it.text)
                    .setTimestampMs(it.timestampMs)
                    .build()
            }
    }

    fun send(msg: ChatMessage) {
        if (msg.sender.isBlank() || msg.text.isBlank()) return

        synchronized(lock) {
            val stamped = msg.toBuilder()
                .setTimestampMs(System.currentTimeMillis())
                .build()

            repo.save(MessageEntity(sender = stamped.sender, text = stamped.text, timestampMs = stamped.timestampMs))
            broadcast(stamped)
        }
    }

    private fun broadcast(msg: ChatMessage) {
        listeners.forEach { listener ->
            try {
                synchronized(listener) { listener.deliver(msg) }
            } catch (e: Exception) {
                listeners.remove(listener)
            }
        }
    }
}