package com.example.observer.ports

/**
 * Abstraction for an external system that sends emails.
 * In real life this could be an HTTP client or SMTP client.
 */
interface ExternalEmailServiceClient {
    fun sendEmail(to: String, subject: String, content: String)
}
