package com.kb.chat.server

import com.kb.chat.proto.ChatServiceGrpc
import net.devh.boot.grpc.server.service.GrpcService

@GrpcService
class ChatGrpcService: ChatServiceGrpc.ChatServiceImplBase()