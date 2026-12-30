package de.kizzyjune.Commands.Music;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.MusicManager;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.VoiceState;
import discord4j.core.object.entity.channel.VoiceChannel;
import reactor.core.publisher.Mono;

import java.time.Duration;

public final class JoinVCCommand implements SlashCommand {
    @Override
    public String getName() {
        return "join-vc";
    }

    @SuppressWarnings({"CallToPrintStackTrace", "unused"})
    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        return Mono.justOrEmpty(event.getInteraction().getMember())
                .flatMap(member -> member.getVoiceState())
                .flatMap(VoiceState::getChannel)
                .ofType(VoiceChannel.class)
                .flatMap(voiceChannel -> {
                    final long guildId = voiceChannel.getGuildId().asLong();
                    final MusicManager.GuildMusicState musicState = MusicManager.getGuildMusicState(guildId);
                    return voiceChannel.join()
                            .withProvider(musicState.getProvider())
                            .withTimeout(Duration.ofSeconds(30))
                            .flatMap(success -> {
                                musicState.setActiveChannelId(voiceChannel.getId().asLong());
                                musicState.setActiveTextChannelId(event.getInteraction().getChannelId().asLong());
                                return event.reply().withContent("Joined your VC").withEphemeral(false);
                            })
                            .onErrorResume(err -> {
                                ConsoleLogger.err("Error connecting to VC: " + err.getMessage());
                                err.printStackTrace();
                                return event.reply().withContent("Failed to join VC: " + err.getMessage()).withEphemeral(true);
                            });
                })
                .onErrorResume(error -> event.reply()
                        .withContent("You must be in a VC to use this command")
                        .withEphemeral(true))
                .then();
    }
}