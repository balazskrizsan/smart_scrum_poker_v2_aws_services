package com.kbalazsworks.aws_services.modules.ses.unit.domain.services

import com.kbalazsworks.AbstractTest
import com.kbalazsworks.aws_services.common.services.ApplicationPropertiesService
import com.kbalazsworks.aws_services.modules.ses.domain.services.SendService
import com.kbalazsworks.aws_services.modules.ses.domain.services.SesOutboxStore
import com.kbalazsworks.aws_services.modules.ses.test_fake_builders.RawMailFakeBuilder
import com.kbalazsworks.aws_services.modules.ses.test_mock_builders.AmazonSESFactoryMockBuilder
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import software.amazon.awssdk.services.ses.SesClient
import software.amazon.awssdk.services.ses.model.SendEmailRequest

class SendService_SendOutboxTest : AbstractTest() {
    @Test
    fun `Sending email with outbox enabled -- Should capture mail in outbox instead of SES delivery`() {
        // Arrange
        val testedMail = RawMailFakeBuilder().build()

        val sesOutboxStoreMock = mockk<SesOutboxStore>(relaxed = true)
        val applicationPropertiesServiceMock = mockk<ApplicationPropertiesService>()
        every { applicationPropertiesServiceMock.awsSesOutboxEnabled } returns true

        val sesClientMock = mockk<SesClient>(relaxed = true)

        // Act
        val mocks = listOf(sesClientMock, sesOutboxStoreMock, applicationPropertiesServiceMock)
        createInstance(SendService::class.java, mocks).send(testedMail)

        // Assert
        verify(exactly = 1) { sesOutboxStoreMock.store(testedMail) }
        verify(exactly = 0) { sesClientMock.sendEmail(any<SendEmailRequest>()) }
    }

    @Test
    fun `Sending email with outbox disabled -- Should fall back to AWS SES delivery`() {
        // Arrange
        val testedMail = RawMailFakeBuilder().build()
        val expectedMail = RawMailFakeBuilder().build()

        val amazonSESFactoryMockBuilder = AmazonSESFactoryMockBuilder()
            .create()
            .verifySendEmail(expectedMail)
        val sesClientMock = amazonSESFactoryMockBuilder.buildSesClient()

        val applicationPropertiesServiceMock = mockk<ApplicationPropertiesService>()
        every { applicationPropertiesServiceMock.awsSesOutboxEnabled } returns false

        // Act
        val mocks = listOf(sesClientMock, applicationPropertiesServiceMock)
        createInstance(SendService::class.java, mocks).send(testedMail)

        // Assert
        amazonSESFactoryMockBuilder.verify()
    }
}
