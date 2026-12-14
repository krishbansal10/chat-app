package com.kb.chat.server

import com.kb.chat.proto.ChatMessage
import com.kb.chat.proto.ChatServiceGrpc
import com.kb.chat.proto.HistoryRequest
import com.kb.chat.proto.HistoryResponse
import io.grpc.stub.StreamObserver
import net.devh.boot.grpc.server.service.GrpcService
import org.springframework.data.domain.PageRequest
import java.util.concurrent.CopyOnWriteArraySet

@GrpcService
class ChatGrpcService(private val repo: MessageRepository) : ChatServiceGrpc.ChatServiceImplBase() {

    private val clients = CopyOnWriteArraySet<StreamObserver<ChatMessage>>()

    override fun getHistory(request: HistoryRequest, responseObserver: StreamObserver<HistoryResponse>) {
        val limit = if (request.limit in 1..100) request.limit else 50
        val rows = repo.findAllByOrderByTimestampMsDesc(PageRequest.of(0, limit)).reversed()

        val messages = rows.map {
            ChatMessage.newBuilder()
                .setSender(it.sender)
                .setText(it.text)
                .setTimestampMs(it.timestampMs)
                .build()
        }

        responseObserver.onNext(HistoryResponse.newBuilder().addAllMessages(messages).build())
        responseObserver.onCompleted()
    }

    override fun chat(responseObserver: StreamObserver<ChatMessage>): StreamObserver<ChatMessage> {
        clients.add(responseObserver)

        return object : StreamObserver<ChatMessage> {
            override fun onNext(msg: ChatMessage) {
                val stamped = msg.toBuilder()
                    .setTimestampMs(System.currentTimeMillis())
                    .build()

                repo.save(MessageEntity(sender = stamped.sender, text = stamped.text, timestampMs = stamped.timestampMs))

                clients.forEach { it.onNext(stamped) }
            }

            override fun onError(t: Throwable) {
                clients.remove(responseObserver)
            }

            override fun onCompleted() {
                clients.remove(responseObserver)
                responseObserver.onCompleted()
            }
        }
    }
}