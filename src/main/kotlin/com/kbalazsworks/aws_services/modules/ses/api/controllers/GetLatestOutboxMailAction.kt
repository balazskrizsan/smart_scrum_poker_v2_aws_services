package com.kbalazsworks.aws_services.modules.ses.api.controllers

import com.kbalazsworks.aws_services.modules.ses.api.builders.ResponseEntityBuilder
import com.kbalazsworks.aws_services.modules.ses.api.value_objects.ResponseData
import com.kbalazsworks.aws_services.modules.ses.domain.services.SesOutboxStore
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Exposes the latest captured outgoing mail for e2e tests. Only exists when
 * `aws.ses.outbox.enabled=true` — never enabled in prod, so the endpoint is
 * absent (404) there.
 */
@RestController
@RequestMapping("/api/v1/outbox/latest")
@ConditionalOnProperty(name = ["aws.ses.outbox.enabled"], havingValue = "true", matchIfMissing = false)
class GetLatestOutboxMailAction(
    private val sesOutboxStore: SesOutboxStore
) {
    @GetMapping
    fun getLatestOutboxMail(): ResponseEntity<ResponseData<OutboxMailResponse>> {
        val mail = sesOutboxStore.latest()
            ?: return ResponseEntityBuilder<OutboxMailResponse>(
                errorCode = 1,
                statusCode = HttpStatus.NOT_FOUND
            ).build()

        return ResponseEntityBuilder<OutboxMailResponse>(
            data = OutboxMailResponse(
                to = mail.to,
                subject = mail.subject,
                html = mail.html,
                text = mail.text
            )
        ).build()
    }

    data class OutboxMailResponse(
        val to: String,
        val subject: String,
        val html: String,
        val text: String
    )
}
