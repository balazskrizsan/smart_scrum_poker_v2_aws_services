package com.kbalazsworks.aws_services.modules.ses.unit.domain.services

import com.kbalazsworks.aws_services.modules.ses.domain.services.SesOutboxStore
import com.kbalazsworks.aws_services.modules.ses.test_fake_builders.RawMailFakeBuilder
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class SesOutboxStore_StoreTest {
    @Test
    fun `Reading latest from empty store -- Should return null`() {
        // Arrange
        val testedStore = SesOutboxStore()

        // Act
        val actual = testedStore.latest()

        // Assert
        assertThat(actual).isNull()
    }

    @Test
    fun `Storing a mail -- Should return it as latest`() {
        // Arrange
        val testedStore = SesOutboxStore()
        val testedMail = RawMailFakeBuilder().build()

        // Act
        testedStore.store(testedMail)

        // Assert
        assertThat(testedStore.latest()).isEqualTo(testedMail)
    }

    @Test
    fun `Storing multiple mails -- Should return only the newest`() {
        // Arrange
        val testedStore = SesOutboxStore()
        val oldMail = RawMailFakeBuilder().subject("old subject").build()
        val newMail = RawMailFakeBuilder().subject("new subject").build()

        // Act
        testedStore.store(oldMail)
        testedStore.store(newMail)

        // Assert
        assertThat(testedStore.latest()).isEqualTo(newMail)
    }
}
