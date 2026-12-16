
package com.kb.chat.client

import com.kb.chat.proto.ChatMessage
import com.kb.chat.proto.ChatServiceGrpc
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import io.grpc.stub.StreamObserver
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

fun main() {
    fun createChannel(): ManagedChannel {
        return ManagedChannelBuilder
            .forAddress("localhost", 9090)
            .usePlaintext()
            .build()
    }

    val aliceChannel = createChannel()
    val bobChannel = createChannel()
    val charlieChannel = createChannel()

    val received = CountDownLatch(1)
    val receivedMessage = AtomicReference<ChatMessage?>()

    try {
        // Alice connects
        val aliceRequest = ChatServiceGrpc.newStub(aliceChannel)
            .chat(object : StreamObserver<ChatMessage> {
                override fun onNext(value: ChatMessage) {}
                override fun onError(t: Throwable) {
                    println("Alice disconnected: ${t.message}")
                }
                override fun onCompleted() {}
            })

        // Charlie connects and listens for messages
        ChatServiceGrpc.newStub(charlieChannel)
            .chat(object : StreamObserver<ChatMessage> {
                override fun onNext(value: ChatMessage) {
                    println("Charlie received: ${value.sender}: ${value.text}")

                    if (value.text == "Message after Alice disconnects") {
                        receivedMessage.set(value)
                        received.countDown()
                    }
                }

                override fun onError(t: Throwable) {
                    println("Charlie error: ${t.message}")
                }

                override fun onCompleted() {
                    println("Charlie's connection completed")
                }
            })

        // Bob connects
        val bobRequest = ChatServiceGrpc.newStub(bobChannel)
            .chat(object : StreamObserver<ChatMessage> {
                override fun onNext(value: ChatMessage) {
                    println("Bob received: ${value.sender}: ${value.text}")
                }

                override fun onError(t: Throwable) {
                    println("Bob error: ${t.message}")
                }

                override fun onCompleted() {}
            })

        // Give all three streams time to connect
        Thread.sleep(1000)

        println("\n--- Disconnecting Alice abruptly ---")

        // Abruptly terminate Alice's connection
        aliceChannel.shutdownNow()

        // Give the server time to detect the disconnection
        Thread.sleep(1000)

        println("\n--- Bob sends a message ---")

        bobRequest.onNext(
            ChatMessage.newBuilder()
                .setSender("Bob")
                .setText("Message after Alice disconnects")
                .build()
        )

        // Wait for Charlie to receive the message
        val success = received.await(5, TimeUnit.SECONDS)

        println("\n--- TEST RESULT ---")

        if (success) {
            println("PASS: Charlie received Bob's message.")
            println("Alice's disconnection did not interrupt other clients.")
        } else {
            println("FAIL: Charlie did not receive Bob's message.")
        }

        println("Received message: ${receivedMessage.get()}")

        bobRequest.onCompleted()

    } finally {
        aliceChannel.shutdownNow()
        bobChannel.shutdownNow()
        charlieChannel.shutdownNow()

        bobChannel.awaitTermination(2, TimeUnit.SECONDS)
        charlieChannel.awaitTermination(2, TimeUnit.SECONDS)
    }
}
