package com.kb.chat.server

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class DbSmokeTest(private val repo: MessageRepository) : CommandLineRunner {
    override fun run(vararg args: String) {
        repo.save(MessageEntity(sender = "test", text = "hello db", timestampMs = System.currentTimeMillis()))
        println("Messages in DB: ${repo.count()}")
    }
}