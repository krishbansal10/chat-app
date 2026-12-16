package com.kb.chat.server

import com.kb.chat.proto.ChatMessage
import com.kb.chat.proto.ChatServiceGrpc
import com.kb.chat.proto.HistoryRequest
import com.kb.chat.proto.HistoryResponse
import io.grpc.stub.StreamObserver
import net.devh.boot.grpc.server.service.GrpcService

@GrpcService
class ChatGrpcService(private val engine: ChatEngine) : ChatServiceGrpc.ChatServiceImplBase() {

    override fun getHistory(request: HistoryRequest, responseObserver: StreamObserver<HistoryResponse>) {
        val messages = engine.history(request.limit)
        responseObserver.onNext(HistoryResponse.newBuilder().addAllMessages(messages).build())
        responseObserver.onCompleted()
    }

    override fun chat(responseObserver: StreamObserver<ChatMessage>): StreamObserver<ChatMessage> {
        val listener = object : ChatListener {
            override fun deliver(msg: ChatMessage) = responseObserver.onNext(msg)
        }
        engine.join(listener)

        return object : StreamObserver<ChatMessage> {
            override fun onNext(msg: ChatMessage) = engine.send(msg)

            override fun onError(t: Throwable) {
                engine.leave(listener)
            }

            override fun onCompleted() {
                engine.leave(listener)
                try {
                    synchronized(listener) { responseObserver.onCompleted() }
                } catch (e: Exception) {
                    println(e)
                }
            }
        }
    }
}