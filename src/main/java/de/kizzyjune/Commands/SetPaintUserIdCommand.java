package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Properties2;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import reactor.core.publisher.Mono;

public final class SetPaintUserIdCommand extends PropClass implements SlashCommand {
    public SetPaintUserIdCommand() {
      super("paintUserId");
    }

    @Override
    public String getName() {
        return "setpaintuserid";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (event.getUser().getId().asString().equals(Properties2.read("paintUserId")) || event.getUser().getId().asString().equals(Properties2.read("kizzyUserId"))) {
           final String in = event.getOption("uID")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(ApplicationCommandInteractionOptionValue::asString)
                    .orElse("0");
           super.write(in);
           return event.reply("Success").withEphemeral(false);
        } else {
            return event.reply(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }
    }
}