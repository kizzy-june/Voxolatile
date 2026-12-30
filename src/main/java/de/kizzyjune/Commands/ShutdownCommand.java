package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.Main;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;
import de.kizzyjune.System.DataProvider;

public final class ShutdownCommand implements SlashCommand {

    @Override
    public String getName() {
        return "shutdown";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (!DataProvider.isOnAllowList(event.getUser().getId().asString())) {
            return event.reply()
                    .withEphemeral(true)
                    .withContent(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }

        return event.reply()
                .withContent("Shut down bot!")
                .withEphemeral(false)
                .then(Mono.defer(() -> shutdown(event)));
    }

    private Mono<Void> shutdown(final ChatInputInteractionEvent event) {
        Main.shutdownFromCmd = true;
        return event.getClient().logout()
                .doFinally(_ -> {
                    final Thread exitThread = new Thread(() -> System.exit(0), "Shutdown exit thread");
                    exitThread.setDaemon(true);
                    exitThread.start();
                });
    }
}