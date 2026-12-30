package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Properties2;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

public final class TogglePaintMsgReactionsCommand extends PropClass implements SlashCommand {
    public TogglePaintMsgReactionsCommand() {
      super("msgReactsForPaint");
    }

    @Override
    public String getName() {
        return "togglepaintreactions";
    }


    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (event.getUser().getId().asString().equals(Properties2.read("paintUserId"))) {
            if (super.readBool()) {
                super.write("false");
                return event.reply("Disabled reactions").withEphemeral(true);
            } else {
                super.write("true");
                return event.reply("Enabled reactions").withEphemeral(true);
            }
        } else {
            return event.reply(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }
    }
}