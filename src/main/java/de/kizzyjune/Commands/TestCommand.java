package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

public final class TestCommand implements SlashCommand {
    @Override
    public String getName() {
        return "test";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        return event.reply("recieved").withEphemeral(false);
        // Misspelt on purpose.
    }
}