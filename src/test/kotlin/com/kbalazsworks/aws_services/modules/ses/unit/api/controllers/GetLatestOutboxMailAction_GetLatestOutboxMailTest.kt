package com.kbalazsworks.aws_services.modules.ses.unit.api.controllers

import com.kbalazsworks.aws_services.modules.ses.api.controllers.GetLatestOutboxMailAction
import com.kbalazsworks.aws_services.modules.ses.domain.services.SesOutboxStore
import com.kbalazsworks.aws_services.modules.ses.test_fake_builders.RawMailFakeBuilder
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

class GetLatestOutboxMailAction_GetLatestOutboxMailTest {
    @Test
    fun `Getting latest outbox mail with captured mail -- Should return 200 with the mail`() {
        // Arrange
        val testedMail = RawMailFakeBuilder().build()
        val storeMock = mockk<SesOutboxStore>()
        every { storeMock.latest() } returns testedMail

        // Act
        val actual = GetLatestOutboxMailAction(storeMock).getLatestOutboxMail()

        // Assert
        assertThat(actual.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(actual.body?.success).isTrue()
        assertThat(actual.body?.errorCode).isEqualTo(0)
        assertThat(actual.body?.data).isEqualTo(
            GetLatestOutboxMailAction.OutboxMailResponse(
                to = testedMail.to,
                subject = testedMail.subject,
                html = testedMail.html,
                text = testedMail.text
            )
        )
    }

    @Test
    fun `Getting latest outbox mail with empty store -- Should return 404`() {
        // Arrange
        val storeMock = mockk<SesOutboxStore>()
        every { storeMock.latest() } returns null

        // Act
        val actual = GetLatestOutboxMailAction(storeMock).getLatestOutboxMail()

        // Assert
        assertThat(actual.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        assertThat(actual.body?.success).isFalse()
        assertThat(actual.body?.errorCode).isEqualTo(1)
        assertThat(actual.body?.data).isNull()
    }
}
