package com.kb.chat.server

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface MessageRepository : JpaRepository<MessageEntity, Long> {
    fun findAllByOrderByTimestampMsDesc(pageable: Pageable): List<MessageEntity>
}
