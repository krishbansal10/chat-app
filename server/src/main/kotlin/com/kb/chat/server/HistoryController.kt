package com.kb.chat.server

import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@CrossOrigin(originPatterns = ["http://localhost:*"])
class HistoryController(private val engine: ChatEngine) {

    @GetMapping("/history")
    fun history(@RequestParam(defaultValue = "20") limit: Int): List<MessageDto> =
        engine.history(limit).map { it.toDto() }
}