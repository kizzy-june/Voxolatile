package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.PropClass;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

public final class PaintCommand extends PropClass implements SlashCommand {

    public PaintCommand() {
        super("paintUserId");
    }

    @Override
    public String getName() {
        return "paint";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        return event.reply(String.format("@%s\n Something something JVM", super.read())).withEphemeral(false);
    }
}