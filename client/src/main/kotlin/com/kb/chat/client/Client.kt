package com.kb.chat.client

import com.kb.chat.proto.ChatMessage
import com.kb.chat.proto.ChatServiceGrpc
import com.kb.chat.proto.HistoryRequest
import io.grpc.ManagedChannelBuilder
import io.grpc.stub.StreamObserver
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val username = args.firstOrNull()?.trim()
    if (username.isNullOrBlank()) {
        println("Usage: client <username>")
        return
    }

    val channel = ManagedChannelBuilder.forAddress("localhost", 9090)
        .usePlaintext()
        .build()

    // 1. Show recent history
    val history = ChatServiceGrpc.newBlockingStub(channel)
        .getHistory(HistoryRequest.newBuilder().setLimit(20).build())
    history.messagesList.forEach { printMessage(it) }

    // 2. What to do when the server sends something
    val incoming = object : StreamObserver<ChatMessage> {
        override fun onNext(msg: ChatMessage) = printMessage(msg)

        override fun onError(t: Throwable) {
            println("Disconnected: ${t.message}")
            exitProcess(1)
        }

        override fun onCompleted() {
            println("Chat closed.")
        }
    }

    // 3. Open the two-way stream
    val outgoing = ChatServiceGrpc.newStub(channel).chat(incoming)
    println("Joined as $username. Type a message, or /quit to leave.")

    // 4. Send whatever is typed
    while (true) {
        val line = readlnOrNull() ?: break
        if (line == "/quit") break
        if (line.isBlank()) continue

        outgoing.onNext(
            ChatMessage.newBuilder()
                .setSender(username)
                .setText(line)
                .build()
        )
    }

    // 5. Leave cleanly
    outgoing.onCompleted()
    channel.shutdown().awaitTermination(3, TimeUnit.SECONDS)
}

fun printMessage(msg: ChatMessage) {
    println("[${msg.sender}] ${msg.text}")
}