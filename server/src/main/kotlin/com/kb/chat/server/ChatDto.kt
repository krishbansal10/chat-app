package com.kb.chat.server

import com.kb.chat.proto.ChatMessage

data class MessageDto(val sender: String, val text: String, val timestampMs: Long)

fun ChatMessage.toDto() = MessageDto(sender, text, timestampMs)