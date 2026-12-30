package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Groq;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import reactor.core.publisher.Mono;

public final class AiCommand implements SlashCommand {
    @Override
    public String getName() {
        return "ai";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final String prompt = event.getOption("prompt")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse(DataProvider.SHARED_CONSTANTS.no);
        return event.deferReply()
                .withEphemeral(false)
                .then(Mono.fromCallable(() -> Groq.groqWrapper(prompt)))
                .flatMap(event::editReply)
                .then();
    }
}