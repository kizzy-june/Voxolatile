package de.kizzyjune.Commands.Music;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.MusicManager;
import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

import java.util.Optional;

public final class SkipCommand implements SlashCommand {
    @Override
    public String getName() {
        return "skip";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final Optional<Snowflake> guildId = event.getInteraction().getGuildId();
        final MusicManager.GuildMusicState musicState =
                MusicManager.getGuildMusicState(guildId.orElseThrow().asLong());

        return Mono.justOrEmpty(event.getInteraction().getMember())
                .flatMap(member -> member.getVoiceState()
                        .flatMap(voiceState -> {
                            if (!voiceState.getChannelId()
                                    .map(channelId -> channelId.asLong() == musicState.getActiveChannelId())
                                    .orElse(false)) {
                                return event.reply("You must be in the same VC as the bot to use this command!")
                                        .withEphemeral(true)
                                        .thenReturn(true);
                            }
                            musicState.getPlayer().stopTrack();
                            musicState.playNextQueuedTrack();
                            return event.reply("Track skipped.").withEphemeral(false).thenReturn(true);
                        })
                        .defaultIfEmpty(false)
                        .flatMap(hasVoiceState -> hasVoiceState
                                ? Mono.empty()
                                : event.reply("You must be in a VC to use this command!").withEphemeral(true)));
    }
}
