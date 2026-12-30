package de.kizzyjune.Commands.Music;

import de.kizzyjune.Commands.Interfaces.SlashCommand;

import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import reactor.core.publisher.Mono;
import de.kizzyjune.Main;
import de.kizzyjune.System.MusicManager;

import java.util.Optional;

public final class VolumeCommand implements SlashCommand {
    @Override
    public String getName() {
        return "volume";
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
                                return event.reply("You must be in the same VC as the bot to use this command")
                                        .withEphemeral(true)
                                        .thenReturn(true);
                            }
                            
                            final double volOpt = event.getOption("level")
                                    .flatMap(ApplicationCommandInteractionOption::getValue)
                                    .map(ApplicationCommandInteractionOptionValue::asDouble)
                                    .orElse(-1.0);
                                    
                            if (volOpt == -1.0) {
                                return event.reply("Current volume is " + musicState.getVolume() + "%").thenReturn(true);
                            }
                            
                            final int volume = (int) Math.clamp(volOpt,0,Main.maxVol);
                            
                            musicState.setVolume(volume);
                            return event.reply("Volume set to " + volume + "%").withEphemeral(false).thenReturn(true);
                        })
                        .defaultIfEmpty(false)
                        .flatMap(hasVoiceState -> hasVoiceState
                                ? Mono.empty()
                                : event.reply("You must be in a VC to use this command").withEphemeral(true)));
    }
}
