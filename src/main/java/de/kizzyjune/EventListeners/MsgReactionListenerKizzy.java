package de.kizzyjune.EventListeners;

import de.kizzyjune.EventListeners.Helpers.EmojiParser;
import de.kizzyjune.EventListeners.Interfaces.MessageCreateEventListener;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.Properties2;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.emoji.Emoji;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public final class MsgReactionListenerKizzy extends PropClass implements MessageCreateEventListener {
    public MsgReactionListenerKizzy() {
        super("msgReactsKizzy");
    }

    @Override
    public void execute(final MessageCreateEvent event) {
        try {
            if (event.getMember().isEmpty()) return;
            if (event.getMember().get().getId().asString().equals(Properties2.read("kizzyUserId")) && super.readBool()) {
                final List<Emoji> emojis = EmojiParser.parseAll(Properties2.read("kizzyEmojis"));
                Flux.fromIterable(emojis)
                        .concatMap(emoji -> event.getMessage().addReaction(emoji)
                                .onErrorResume(err -> {
                                    return Mono.empty();
                                }))
                        .subscribe();
            }
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, true);
        }
    }
}