package com.kbalazsworks.aws_services.modules.ses.domain.services

import com.kbalazsworks.aws_services.modules.ses.domain.value_objects.RawMail
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicReference

/**
 * In-memory capture for outgoing SES mails. The bean ALWAYS exists — whether
 * mails are captured (instead of real SES delivery) is decided at RUNTIME by
 * `aws.ses.outbox.enabled` in SendService. A conditional bean would not work:
 * in GraalVM native images @ConditionalOnProperty is evaluated at BUILD time,
 * so the runtime env var could never enable the feature.
 *
 * Only the latest mail is kept (the endpoint serves nothing else), so memory
 * use stays constant regardless of how many mails are captured.
 */
@Component
class SesOutboxStore {
    private val latestMail = AtomicReference<RawMail?>()

    fun store(mail: RawMail) {
        latestMail.set(mail)
    }

    fun latest(): RawMail? = latestMail.get()
}
