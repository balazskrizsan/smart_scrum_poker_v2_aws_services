package com.kbalazsworks.aws_services

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ImportRuntimeHints

@SpringBootApplication
@ImportRuntimeHints(AppRuntimeHintsRegistrar::class)
class AwsServicesApplication

fun main(args: Array<String>) {
    runApplication<AwsServicesApplication>(*args)
}
