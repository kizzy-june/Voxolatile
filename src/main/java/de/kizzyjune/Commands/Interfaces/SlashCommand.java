package de.kizzyjune.Commands.Interfaces;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

public interface SlashCommand {
    String getName();
    Mono<Void> handle(final ChatInputInteractionEvent event);
}