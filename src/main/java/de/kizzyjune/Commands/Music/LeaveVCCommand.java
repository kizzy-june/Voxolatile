package de.kizzyjune.Commands.Music;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.MusicManager;
import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.voice.VoiceConnection;
import reactor.core.publisher.Mono;

import java.util.Optional;

public final class LeaveVCCommand implements SlashCommand {
    @Override
    public String getName() {
        return "leave-vc";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        return Mono.defer(() -> {
            final Optional<Snowflake> guildId = event.getInteraction().getGuildId();
            final Snowflake guild = guildId.orElseThrow();
            DataProvider.SHARED_VARIABLES.QUEUE_1 = true;
            final MusicManager.GuildMusicState musicState =
                    MusicManager.getGuildMusicState(guild.asLong());
            musicState.stopAndClear();
            musicState.setActiveChannelId(null);

            final Mono<VoiceConnection> voiceConnectionMono =
                    event.getClient().getVoiceConnectionRegistry().getVoiceConnection(guild);

            return voiceConnectionMono.hasElement()
                    .flatMap(inVoiceChannel -> {
                        if (!inVoiceChannel) {
                            return event.reply()
                                    .withContent("The bot is not in a VC so it can't leave")
                                    .withEphemeral(true)
                                    .then();
                        }

                        return voiceConnectionMono
                                .flatMap(vc -> vc.disconnect()
                                        .then(event.reply()
                                                .withContent("Left VC")
                                                .withEphemeral(false)
                                                .then()));
                    });
        });
    }
}
