package com.example.observer.application

import com.example.observer.ports.EventListener
import com.example.observer.domain.EmailEvent
import com.example.observer.ports.ExternalEmailServiceClient

/**
 * Concrete listener that reacts to [EmailEvent] events and delegates
 * to an [ExternalEmailServiceClient] to "send" the email.
 */
class EmailNotificationListener(
    private val emailServiceClient: ExternalEmailServiceClient
) : EventListener<EmailEvent> {

    override fun onEvent(event: EmailEvent) {
        emailServiceClient.sendEmail(
            to = event.userEmail,
            subject = event.subject,
            content = event.body
        )
    }
}
