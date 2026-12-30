package de.kizzyjune.Commands.Music;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.MusicManager;
import de.kizzyjune.Throwables.Exceptions.MusicException;
import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.VoiceState;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import discord4j.core.object.entity.channel.VoiceChannel;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public final class PlayFileCommand implements SlashCommand {
    @Override
    public String getName() {
        return "play-file";
    }
    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (DataProvider.SHARED_VARIABLES.READ_ONLY_FS) {
            return event.reply().withContent(DataProvider.SHARED_CONSTANTS.ERR_RO_FS).withEphemeral(true);
        }
        final Optional<Snowflake> guildId = event.getInteraction().getGuildId();
        final MusicManager.GuildMusicState musicState =
                MusicManager.getGuildMusicState(guildId.orElseThrow().asLong());

        return event.deferReply().then(
                        Mono.justOrEmpty(event.getInteraction().getMember())
                                .switchIfEmpty(Mono.error(new MusicException("NO_GUILD")))
                                .flatMap(member -> member.getVoiceState()
                                        .flatMap(VoiceState::getChannel)
                                        .ofType(VoiceChannel.class)
                                        .switchIfEmpty(Mono.error(new MusicException("NO_VC")))
                                        .flatMap(voiceChannel -> Mono.justOrEmpty(event.getOption("file")
                                                        .flatMap(ApplicationCommandInteractionOption::getValue)
                                                        .map(ApplicationCommandInteractionOptionValue::asAttachment))
                                                .switchIfEmpty(Mono.error(new MusicException("NO_FILE")))
                                                .flatMap(attachment -> {
                                                    final String rawFilename = attachment.getFilename();
                                                    final String filename = Paths.get(rawFilename).getFileName().toString();

                                                    String ext = "";
                                                    final int dotIndex = filename.lastIndexOf('.');
                                                    if (dotIndex > 0) {
                                                        ext = filename.substring(dotIndex).toLowerCase();
                                                    }

                                                    if (!ext.equals(".mp3") && !ext.equals(".wav") && !ext.equals(".ogg") && !ext.equals(".flac") && !ext.equals(".aac") && !ext.equals(".m4a") && !ext.equals(".mp4") && !ext.equals(".mkv") && !ext.equals(".webm") && !ext.equals(".m3u") && !ext.equals(".pls") && !ext.equals(".opus") && !ext.equals(".oga")) {
                                                        return event.editReply("Only audio/video files (.mp3, .wav, .ogg, .flac, .aac, .m4a, .mp4, .mkv, .webm, .m3u, .pls, .opus, .oga) are allowed!").then(Mono.empty());
                                                    }

                                                    return Mono.fromCallable(() -> {
                                                                final Path queueDir = Paths.get("queued_music");
                                                                if (!Files.exists(queueDir)) {
                                                                    Files.createDirectories(queueDir);
                                                                }
                                                                final String uniqueFilename = UUID.randomUUID() + "_" + filename;
                                                                final Path destFile = queueDir.resolve(uniqueFilename);
                                                                final URL url = URI.create(attachment.getUrl()).toURL();
                                                                try (final InputStream in = url.openStream()) {
                                                                    Files.copy(in, destFile, StandardCopyOption.REPLACE_EXISTING);
                                                                }

                                                                return destFile.toAbsolutePath().toString();
                                                            })
                                                            .subscribeOn(Schedulers.boundedElastic())
                                                            .flatMap(filePath ->
                                                                    voiceChannel.join()
                                                                            .withProvider(musicState.getProvider())
                                                                            .withTimeout(Duration.ofSeconds(30))
                                                                            .doOnSuccess(ignored -> {
                                                                                musicState.setActiveChannelId(voiceChannel.getId().asLong());
                                                                                musicState.setActiveTextChannelId(event.getInteraction().getChannelId().asLong());
                                                                                musicState.queueFile(filePath, event);
                                                                            })
                                                                            .then()
                                                            );
                                                }))))
                .onErrorResume(error -> {
                        switch (error.getMessage()) {
                            case "NO_GUILD" -> {
                                return event.editReply("You must be in a server to use this command").then();
                            }
                            case "NO_VC" -> {
                                return event.editReply("You must be in a VC to use this command").then();
                            }
                            case "NO_FILE" -> {
                                return event.editReply("No file was attached").then();
                            }
                            default -> {
                                ConsoleLogger.err("Failed to play file: " + error.getMessage());
                                return event.editReply("Failed to play the file: " + error.getMessage()).then();
                            }
                    }
                })
                .then();
    }
}