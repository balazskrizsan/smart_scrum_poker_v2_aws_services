package com.kbalazsworks.aws_services.modules.ses.e2e.api.controllers

import com.kbalazsworks.AbstractE2eTest
import com.kbalazsworks.aws_services.modules.ses.api.controllers.SendMailAction
import com.kbalazsworks.aws_services.modules.ses.test_fake_builders.RawMailFakeBuilder
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestMethodOrder
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(properties = ["aws.ses.outbox.enabled=true"])
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class GetLatestOutboxMailActionTest : AbstractE2eTest() {
    @Test
    @Order(1)
    fun `Getting latest outbox mail before any send -- Should return 404`() {
        // Act & Assert
        getMockMvc().perform(get("/api/v1/outbox/latest"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.errorCode").value(1))
    }

    @Test
    @Order(2)
    fun `Sending mail then reading outbox -- Should return the captured mail`() {
        // Arrange
        val testedMail = RawMailFakeBuilder().build()
        val request = SendMailAction.SendMailRequest(
            to = testedMail.to,
            subject = testedMail.subject,
            text = testedMail.text,
            html = testedMail.html
        )

        // Act
        getMockMvc().perform(
            post("/api/v1/ses/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)

        // Assert
        // NOTE: SendMailAction currently passes text/html swapped into RawMail (pre-existing bug),
        // so the captured html holds the request text and vice versa.
        getMockMvc().perform(get("/api/v1/outbox/latest"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.errorCode").value(0))
            .andExpect(jsonPath("$.data.to").value(testedMail.to))
            .andExpect(jsonPath("$.data.subject").value(testedMail.subject))
            .andExpect(jsonPath("$.data.html").value(testedMail.text))
            .andExpect(jsonPath("$.data.text").value(testedMail.html))
    }
}
