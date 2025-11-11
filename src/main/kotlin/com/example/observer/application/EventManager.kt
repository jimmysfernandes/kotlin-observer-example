package com.example.observer.application

import com.example.observer.domain.Event
import com.example.observer.ports.EventListener

/**
 * Simple event manager that wires producers and consumers (listeners).
 *
 * Producers call [publish] with a concrete [Event] and the manager will
 * notify all listeners registered for that event type.
 */
class EventManager {

    private val listeners: MutableMap<Class<out Event>, MutableList<EventListener<out Event>>> =
        mutableMapOf()

    /**
     * Register a listener for a specific event type.
     */
    fun <E : Event> registerListener(
        eventType: Class<E>,
        listener: EventListener<E>
    ) {
        val registeredListeners = listeners.getOrPut(eventType) { mutableListOf() }
        @Suppress("UNCHECKED_CAST")
        registeredListeners.add(listener as EventListener<out Event>)
    }

    /**
     * Publish an event and notify all listeners registered for its type.
     */
    fun <E> publish(event: E) where E : Event {
        val registeredListeners = listeners[event::class.java] ?: return
        for (listener in registeredListeners) {
            @Suppress("UNCHECKED_CAST")
            (listener as EventListener<E>).onEvent(event)
        }
    }
}
