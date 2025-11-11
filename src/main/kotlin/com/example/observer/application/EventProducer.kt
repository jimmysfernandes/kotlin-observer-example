package com.example.observer.application

import com.example.observer.domain.EmailEvent

/**
 * Example producer that creates an [EmailEvent] and publishes it
 * through the [EventManager].
 */
class EventProducer(
    private val eventManager: EventManager
) {

    fun produceWelcomeEmail(userEmail: String) {
        val event = EmailEvent(
            userEmail = userEmail,
            subject = "Welcome to the Observer pattern demo",
            body = "Hello! This email was triggered by an event in our simple Kotlin Observer example."
        )
        eventManager.publish(event)
    }
}
