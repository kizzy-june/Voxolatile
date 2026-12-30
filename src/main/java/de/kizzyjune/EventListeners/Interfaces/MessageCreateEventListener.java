package de.kizzyjune.EventListeners.Interfaces;

import discord4j.core.event.domain.message.MessageCreateEvent;

public interface MessageCreateEventListener {
    void execute(final MessageCreateEvent event);
}