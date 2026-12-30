package de.kizzyjune.EventListeners;

import de.kizzyjune.Commands.AfkCommand;
import de.kizzyjune.EventListeners.Interfaces.MessageCreateEventListener;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.Util;
import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.entity.Member;
import discord4j.core.object.entity.User;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
public final class AfkListener implements MessageCreateEventListener {
    @Override
    public void execute(final MessageCreateEvent event) {
        if (event.getMessage().getAuthor().map(User::isBot).orElse(true)) return;

        final List<User> mentionedUsers = event.getMessage().getUserMentions();
        if (mentionedUsers.isEmpty()) return;

        final Optional<Snowflake> guildId = event.getGuildId();
        final Set<Snowflake> notifiedUsers = new HashSet<>();

        for (final User mentionedUser : mentionedUsers) {
            if (!notifiedUsers.add(mentionedUser.getId())) continue;

            final String mentionedId = mentionedUser.getId().asString();
            if (!AfkCommand.isUserAfk(mentionedId)) continue;

            final String reason = AfkCommand.getReason(mentionedId);
            final String fallbackName = mentionedUser.getGlobalName().orElse(mentionedUser.getUsername());

            if (guildId.isPresent()) {
                event.getClient().getMemberById(guildId.get(), mentionedUser.getId())
                        .map(Member::getDisplayName)
                        .onErrorResume(_ -> Mono.empty())
                        .defaultIfEmpty(fallbackName)
                        .subscribe(
                                displayName -> Util.sendMsgWithCreateEvent(displayName + " is AFK with reason:\n" + reason, event),
                                err -> ConsoleLogger.handleThrowable(err, false)
                        );
            } else {
                Util.sendMsgWithCreateEvent(fallbackName + " is AFK with reason:\n" + reason, event);
            }
        }
    }
}