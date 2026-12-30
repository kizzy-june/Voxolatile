package de.kizzyjune.EventListeners;

import de.kizzyjune.EventListeners.Helpers.EmojiParser;
import de.kizzyjune.EventListeners.Interfaces.MessageCreateEventListener;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.Properties2;
import discord4j.core.event.domain.message.MessageCreateEvent;

public final class MsgReactionListenerPaint extends PropClass implements MessageCreateEventListener {
    public MsgReactionListenerPaint() {
        super("msgReactsForPaint");
    }

    @Override
    public void execute(final MessageCreateEvent event) {
        try {
            if (event.getMember().isEmpty()) return;
            if (event.getMember().get().getId().asString().equals(Properties2.read("paintUserId")) && super.readBool()) {
                final String rawEmoji = Properties2.read("paintEmoji");
                EmojiParser.parseSingle(rawEmoji).ifPresentOrElse(
                        emoji -> event.getMessage().addReaction(emoji).subscribe(
                                null,
                                err -> ConsoleLogger.err("Failed to add reaction " + emoji.asFormat() + " for Paint: " + err.getMessage())
                        ),
                        () -> ConsoleLogger.err("Invalid emoji configured in paintEmoji: " + rawEmoji)
                );
            }
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, true);
        }
    }
}