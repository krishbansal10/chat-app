package com.kb.chat.client

import com.kb.chat.proto.ChatMessage
import com.kb.chat.proto.ChatServiceGrpc
import io.grpc.ManagedChannelBuilder
import io.grpc.stub.StreamObserver
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger

object LoadTest {
    @JvmStatic
    fun main(args: Array<String>) {
        val senders = 20
        val perSender = 10
        val errors = AtomicInteger()

        val channel = ManagedChannelBuilder.forAddress("localhost", 9090).usePlaintext().build()
        val stub = ChatServiceGrpc.newStub(channel)

        fun receiver(name: String, log: MutableList<String>) = object : StreamObserver<ChatMessage> {
            override fun onNext(m: ChatMessage) { log.add("${m.sender}:${m.text}") }
            override fun onError(t: Throwable) { errors.incrementAndGet(); println("$name ERROR: ${t.message}") }
            override fun onCompleted() {}
        }

        val logA = Collections.synchronizedList(mutableListOf<String>())
        val logB = Collections.synchronizedList(mutableListOf<String>())
        stub.chat(receiver("RECEIVER A", logA))
        stub.chat(receiver("RECEIVER B", logB))
        Thread.sleep(500)

        val start = CountDownLatch(1)
        val threads = (1..senders).map { s ->
            Thread {
                val out = stub.chat(object : StreamObserver<ChatMessage> {
                    override fun onNext(m: ChatMessage) {}
                    override fun onError(t: Throwable) { errors.incrementAndGet(); println("SENDER $s ERROR: ${t.message}") }
                    override fun onCompleted() {}
                })
                start.await()
                repeat(perSender) { i ->
                    out.onNext(ChatMessage.newBuilder().setSender("u$s").setText("$i").build())
                }
            }.also { it.start() }
        }

        start.countDown()
        threads.forEach { it.join() }
        Thread.sleep(8000)

        println("---- RESULTS ----")
        println("Expected per receiver: ${senders * perSender}")
        println("Receiver A got: ${logA.size}")
        println("Receiver B got: ${logB.size}")
        println("Same order for A and B: ${logA.toList() == logB.toList()}")
        println("Stream errors: $errors")
        System.exit(0)
    }
}