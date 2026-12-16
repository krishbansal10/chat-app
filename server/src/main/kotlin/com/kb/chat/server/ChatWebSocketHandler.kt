package com.kb.chat.server

import com.fasterxml.jackson.databind.ObjectMapper
import com.kb.chat.proto.ChatMessage
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler

@Component
class ChatWebSocketHandler(
    private val engine: ChatEngine,
    private val mapper: ObjectMapper
) : TextWebSocketHandler() {

    override fun afterConnectionEstablished(session: WebSocketSession) {
        val listener = object : ChatListener {
            override fun deliver(msg: ChatMessage) {
                session.sendMessage(TextMessage(mapper.writeValueAsString(msg.toDto())))
            }
        }
        session.attributes["listener"] = listener
        engine.join(listener)
    }

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        val node = try {
            mapper.readTree(message.payload)
        } catch (e: Exception) {
            println(e)
            return
        }
        val msg = ChatMessage.newBuilder()
            .setSender(node.path("sender").asText(""))
            .setText(node.path("text").asText(""))
            .build()
        engine.send(msg)
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        (session.attributes["listener"] as? ChatListener)?.let { engine.leave(it) }
    }
}