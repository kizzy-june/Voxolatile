package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;


import java.util.UUID;

public final class MakeUuidCommand implements SlashCommand {
    @Override
    public String getName() {
        return "makeuuid";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        return event.reply(UUID.randomUUID().toString()).withEphemeral(true);
    }
}