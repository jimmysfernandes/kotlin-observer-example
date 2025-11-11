package com.example.observer.ports

import com.example.observer.domain.Event

/**
 * Listener interface for events.
 * Implementations react when an event is published.
 */
fun interface EventListener<E : Event> {
    fun onEvent(event: E)
}
