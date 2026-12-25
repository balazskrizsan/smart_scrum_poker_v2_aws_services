package com.kbalazsworks.aws_services.modules.ses.domain.services

import com.kbalazsworks.aws_services.modules.ses.domain.value_objects.RawMail
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicReference

/**
 * In-memory capture for outgoing SES mails. Only exists when
 * `aws.ses.outbox.enabled=true` (never enabled in prod), so in prod the bean
 * is absent and `SendService` falls back to real SES delivery.
 *
 * Only the latest mail is kept (the endpoint serves nothing else), so memory
 * use stays constant regardless of how many mails are captured.
 */
@Component
@ConditionalOnProperty(name = ["aws.ses.outbox.enabled"], havingValue = "true", matchIfMissing = false)
class SesOutboxStore {
    private val latestMail = AtomicReference<RawMail?>()

    fun store(mail: RawMail) {
        latestMail.set(mail)
    }

    fun latest(): RawMail? = latestMail.get()
}
