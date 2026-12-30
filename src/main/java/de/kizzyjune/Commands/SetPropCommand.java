package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.CreateThrowableOverview;
import de.kizzyjune.System.DataProvider;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;

import reactor.core.publisher.Mono;

import static de.kizzyjune.System.DataProvider.SHARED_CONSTANTS.no;
public final class SetPropCommand extends PropClass implements SlashCommand {
    public SetPropCommand() {
        super("all");
    }

    @Override
    public String getName() {
        return "setprop";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (!DataProvider.isOnAllowList(event.getUser().getId().asString())) return event.reply(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED).withEphemeral(true);
        final String prop = event.getOption("prop")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse(no);
        final String data = event.getOption("data")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse(no);
        if (prop.equals(no) || data.equals(no)) return event.reply(CreateThrowableOverview.get(new IllegalArgumentException("Invalid args"))).withEphemeral(true);
        if (!super.isProp(prop)) return event.reply(CreateThrowableOverview.get(new IllegalArgumentException("Prop in arg doesn't exist")));
        super.writeFreely(prop,data);
        return event.reply("Success").withEphemeral(true);
    }
}