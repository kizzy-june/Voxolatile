package de.kizzyjune.EventListeners;

import de.kizzyjune.EventListeners.Helpers.KizzyServerIdProvider;
import de.kizzyjune.EventListeners.Interfaces.MessageCreateEventListener;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.Groq;

import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.entity.User;

import java.util.Optional;

public final class AiChannelListener extends PropClass implements MessageCreateEventListener {
    public AiChannelListener() {
        super("aiChannelId");
    }

    @Override
    public void execute(final MessageCreateEvent event) {
        if (event.getMessage().getAuthor().map(User::isBot).orElse(true)) return;
        final Optional<Snowflake> guildId = event.getGuildId();
        if (guildId.isEmpty()) return;
        final KizzyServerIdProvider prov = new KizzyServerIdProvider();
        if (guildId.get().equals(prov.readId())) {
            if (event.getMessage().getChannelId().equals(super.readSnowflakeLong())) {
                event.getMessage().getChannel()
                        .flatMap(channel -> channel.createMessage(Groq.groqWrapper(event.getMessage().getContent())))
                        .subscribe(
                                null,
                                err -> ConsoleLogger.err("Failed to send AI channel response: " + err.getMessage())
                        );
            }
        }
    }
}