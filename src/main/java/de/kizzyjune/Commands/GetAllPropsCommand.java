package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Properties2;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;

import reactor.core.publisher.Mono;

public final class GetAllPropsCommand implements SlashCommand {
    @Override
    public String getName() {
        return "getallprops";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (!DataProvider.isOnAllowList(event.getUser().getId().asString())) {
            return event.reply()
                    .withEphemeral(true)
                    .withContent(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }
        else {
            final StringBuilder sb = new StringBuilder();
            for (byte b = 0; b < Properties2.properties.length; b++) {
                sb.append(Properties2.properties[b]);
                sb.append(": ");
                sb.append(Properties2.read(Properties2.properties[b]));
                sb.append(", default: ");
                sb.append(Properties2.defaultValues[b]);
                sb.append("\n");
            }
            return event.reply(sb.toString()).withEphemeral(true);
        }
    }
}