package com.example.observer

import com.example.observer.application.EmailNotificationListener
import com.example.observer.application.EventManager
import com.example.observer.application.EventProducer
import com.example.observer.domain.EmailEvent
import com.example.observer.ports.ExternalEmailServiceClient

/**
 * Simple entry point to demonstrate the Observer pattern wiring:
 *
 * - Create an [EventManager]
 * - Register an [EmailNotificationListener]
 * - Use an [EventProducer] to publish an [EmailEvent]
 *
 * In this main example the external email service is just a fake
 * implementation that logs to the console.
 */
fun main() {
    val eventManager = EventManager()

    val fakeEmailClient = object : ExternalEmailServiceClient {
        override fun sendEmail(to: String, subject: String, content: String) {
            println("Pretending to send email to: $to")
            println("Subject: $subject")
            println("Content: $content")
        }
    }

    val listener = EmailNotificationListener(fakeEmailClient)
    eventManager.registerListener(EmailEvent::class.java, listener)

    val producer = EventProducer(eventManager)
    producer.produceWelcomeEmail("user@example.com")
}
