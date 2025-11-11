package com.example.observer.domain

/**
 * Base type for all domain events.
 */
sealed class Event

/**
 * Simple email event that will be published by the producer.
 */
data class EmailEvent(
    val userEmail: String,
    val subject: String,
    val body: String
) : Event()
