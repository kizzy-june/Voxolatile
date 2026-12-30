package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.CreateThrowableOverview;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.ErrorReporter;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;

import reactor.core.publisher.Mono;

import static de.kizzyjune.System.DataProvider.cachedThrowable;

public final class ReloadListsCommand implements SlashCommand {
    @Override
    public String getName() {
        return "reloadlists";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (!DataProvider.isOnAllowList(event.getUser().getId().asString())) {
            return event.reply()
                    .withEphemeral(true)
                    .withContent(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }
        else {
            final DataProvider dprov = new DataProvider();
            if (!dprov.loadLists()) {
                final Throwable ct = cachedThrowable;
                cachedThrowable = null;
                ErrorReporter.reportError(ct, 2,null);
                return event.reply(CreateThrowableOverview.get(ct)).withEphemeral(true);
            } else {
                return event.reply("Success").withEphemeral(true);
            }
        }
    }
}