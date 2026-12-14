package com.kb.chat.client

import com.kb.chat.proto.ChatServiceGrpc
import com.kb.chat.proto.HistoryRequest
import io.grpc.ManagedChannelBuilder

fun main() {
    val channel = ManagedChannelBuilder.forAddress("localhost", 9090)
        .usePlaintext()
        .build()

    val stub = ChatServiceGrpc.newBlockingStub(channel)
    val response = stub.getHistory(HistoryRequest.newBuilder().setLimit(20).build())

    response.messagesList.forEach { println("[${it.sender}] ${it.text}") }

    channel.shutdown()
}