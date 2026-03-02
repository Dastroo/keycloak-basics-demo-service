package com.reply.fincon.keycloak_basics_demo_service.core.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.filter.CommonsRequestLoggingFilter

@Configuration
class RequestLoggingConfig {
    @Bean
    fun loggingFilter(): CommonsRequestLoggingFilter {
        val filter = CommonsRequestLoggingFilter()
        filter.setIncludeClientInfo(true) // Include client IP, session ID
        filter.setIncludeQueryString(true) // Include query params
        filter.setIncludePayload(true) // Include request body (POST/PUT)
        filter.setIncludeHeaders(true) // Include headers
        filter.setMaxPayloadLength(1024) // Limit payload size (1KB)
        return filter
    }
}