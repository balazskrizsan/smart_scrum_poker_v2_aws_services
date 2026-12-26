package com.kbalazsworks.aws_services.modules.ses.api.controllers

import com.kbalazsworks.aws_services.modules.ses.api.builders.ResponseEntityBuilder
import com.kbalazsworks.aws_services.modules.ses.api.value_objects.ResponseData
import com.kbalazsworks.aws_services.modules.ses.domain.services.SesOutboxStore
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Exposes the latest captured outgoing mail for e2e tests. The endpoint always
 * exists — a conditional bean could never be enabled at runtime in the GraalVM
 * native image (conditions freeze at build time). When the outbox is disabled
 * nothing is ever captured, so the endpoint always answers 404 errorCode 1:
 * observably the same as an absent endpoint.
 */
@RestController
@RequestMapping("/api/v1/outbox/latest")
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
