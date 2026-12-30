package de.kizzyjune.Commands.Music;

import de.kizzyjune.Commands.Interfaces.SlashCommand;

import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;
import de.kizzyjune.System.MusicManager;

import java.util.Optional;

public final class PauseCommand implements SlashCommand {
    @Override
    public String getName() {
        return "pause";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final Optional<Snowflake> guildId = event.getInteraction().getGuildId();
        final long guildLongId = guildId.orElseThrow().asLong();
        final MusicManager.GuildMusicState musicState = MusicManager.getGuildMusicState(guildLongId);

        return Mono.justOrEmpty(event.getInteraction().getMember())
                .flatMap(member -> member.getVoiceState()
                        .flatMap(voiceState -> {
                            if (!voiceState.getChannelId()
                                    .map(channelId -> channelId.asLong() == musicState.getActiveChannelId())
                                    .orElse(false)) {
                                return event.reply("You must be in the same VC as the bot to use this command")
                                        .withEphemeral(true)
                                        .thenReturn(true);
                            }
                            musicState.getPlayer().setPaused(true);
                            return event.reply("Music paused").withEphemeral(false).thenReturn(true);
                        })
                        .defaultIfEmpty(false)
                        .flatMap(hasVoiceState -> hasVoiceState
                                ? Mono.empty()
                                : event.reply("You must be in a VC to use this command").withEphemeral(true)));
    }
}
