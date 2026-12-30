package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.StringUtils;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import reactor.core.publisher.Mono;

public final class ChangeTextCaseCommand implements SlashCommand {
    @Override
    public String getName() {
        return "changetextcase";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {

        final boolean reverse = event.getOption("reverse")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asBoolean)
                .orElse(false);

        final String text = event.getOption("text")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse(DataProvider.SHARED_CONSTANTS.no);

        return event.reply(StringUtils.uppercaseLowercase(text,reverse));
    }
}