package de.kizzyjune.System;

import com.sedmelluq.discord.lavaplayer.format.StandardAudioDataFormats;
import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;
import com.sedmelluq.discord.lavaplayer.track.playback.MutableAudioFrame;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.voice.AudioProvider;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class MusicManager {

    private MusicManager() {}

    private static final class Constants {
        private static final String ERR_DELETE_TEMP_FILE = "Failed to delete temp file";
        private static final String MSG_NOW_PLAYING = "Now playing: `";
        private static final String MSG_ADDED_TO_QUEUE = "Added to queue: `";
        private static final String MSG_FILE_UNPLAYABLE = "File could not be played. Deleting file...";
        private static final String ERR_DELETE_UNPLAYABLE_FILE = "Failed to delete unplayable file";
        private static final String MSG_FILE_CORRUPTED = "File is unsupported or corrupted: ";
        private static final String MSG_FILE_CORRUPTED_DEL = ". Deleting file...";
        private static final String ERR_DELETE_CORRUPT_FILE = "Failed to delete corrupt file";
        private static final String MSG_MISSING_FILE = "Could not find file: `";
        private static final String MSG_MISSING_FILE_SKIP = "`. Attempting to delete and skip...";
        private static final String ERR_DELETE_MISSING_FILE = "Failed to delete missing file";
        private static final String MSG_UNSUPPORTED_FILE = "File `";
        private static final String MSG_UNSUPPORTED_FILE_SKIP = "` is unsupported or corrupted (";
        private static final String MSG_UNSUPPORTED_FILE_END = "). Skipping...";
        private static final String ERR_DELETE_TEMP_FILES = "Failed to delete temporary files";
        private static final String MSG_INTERNAL_ERROR = "Internal error!";
        private static final String ERR_INTERNAL_QUEUE_1 = "Internal error in MusicManager, QUEUE_1 was true while the queue was not empty!";
        private static final String MSG_QUEUE_FINISHED = "Queue finished!";
        private static final String ERR_DELETE_PLAYED_FILE = "Failed to delete played track file";
    }

    private static final AudioPlayerManager playerManager;
    public static boolean isPlaying = false;

    static {
        playerManager = new DefaultAudioPlayerManager();
        AudioSourceManagers.registerLocalSource(playerManager);
    }

    private static final ConcurrentHashMap<Long, GuildMusicState> musicStates = new ConcurrentHashMap<>();

    public static synchronized GuildMusicState getGuildMusicState(final long guildId) {
        return musicStates.computeIfAbsent(guildId, GuildMusicState::new);
    }

    private static final class LavaPlayerAudioProvider extends AudioProvider {
        private final AudioPlayer player;
        private final MutableAudioFrame frame = new MutableAudioFrame();

        private LavaPlayerAudioProvider(final AudioPlayer player) {
            super(ByteBuffer.allocate(StandardAudioDataFormats.DISCORD_OPUS.maximumChunkSize()));
            this.player = player;
            this.frame.setBuffer(getBuffer());
        }

        @Override
        public boolean provide() {
            getBuffer().clear();
            final boolean didProvide = player.provide(frame);
            if (didProvide) {
                getBuffer().flip();
            }
            return didProvide;
        }
    }

    public static final class GuildMusicState extends AudioEventAdapter {
        private final Snowflake guildId;
        private final AudioPlayer player;
        private final LavaPlayerAudioProvider provider;
        private final Queue<String> trackQueue = new ConcurrentLinkedQueue<>();
        private volatile Long activeChannelId = null;
        private volatile Long activeTextChannelId = null;

        private GuildMusicState(final long guildId) {
            this.guildId = Snowflake.of(guildId);
            this.player = playerManager.createPlayer();
            this.provider = new LavaPlayerAudioProvider(player);
            this.player.addListener(this);
        }

        public AudioPlayer getPlayer() {
            return player;
        }

        public AudioProvider getProvider() {
            return provider;
        }

        public Long getActiveChannelId() {
            return activeChannelId;
        }

        public void setActiveChannelId(final Long channelId) {
            this.activeChannelId = channelId;
        }

        public void setActiveTextChannelId(final Long channelId) {
            this.activeTextChannelId = channelId;
        }

        public int getVolume() {
            return player.getVolume();
        }

        public void setVolume(final int volume) {
            player.setVolume(volume);
        }

        private void sendNowPlayingMessage(final String songName) {
            final Long textChannelId = activeTextChannelId;
            if (textChannelId == null || songName == null || songName.isEmpty()) return;
            Util.sendMessage(guildId, Snowflake.of(textChannelId), Constants.MSG_NOW_PLAYING + songName + "`");
        }

        private void sendMessage(final String message) {
            final Long textChannelId = activeTextChannelId;
            if (textChannelId == null) return;
            Util.sendMessage(guildId, Snowflake.of(textChannelId), message);
        }

        private void updateVoiceStatus(final String songName) {
            final Long channelId = activeChannelId;
            if (channelId == null) return;
            final String statusToSet = (songName == null || songName.isEmpty()) ? "" : "Playing: " + songName;
            Util.setVoiceChannelStatus(guildId, Snowflake.of(channelId), statusToSet);
        }

        private void clearVoiceStatus() {
            updateVoiceStatus("");
        }


        private String getCleanTrackName(final String filePath) {
            final String originalName = Paths.get(filePath).getFileName().toString();
            final int underscoreIndex = originalName.indexOf('_');
            if (underscoreIndex != -1) {
                return originalName.substring(underscoreIndex + 1).replace("_", " ");
            }
            return originalName.replace("_", " ");
        }

        @SuppressWarnings("SameParameterValue")
        private void deleteFileSafe(final String filePath, final String errorPrefixMessage, final String consoleErrorConstant) {
            try {
                if (!DataProvider.SHARED_VARIABLES.READ_ONLY_FS) Files.deleteIfExists(Paths.get(filePath));
            } catch (final Exception e) {
                ConsoleLogger.handleThrowable(e, true);
                if (errorPrefixMessage != null) {
                    sendMessage(errorPrefixMessage);
                }
                ConsoleLogger.err(consoleErrorConstant);
            }
        }


        public void queueFile(final String filePath, final ChatInputInteractionEvent event) {
            playerManager.loadItem(filePath, new AudioLoadResultHandler() {
                @Override
                public void trackLoaded(final AudioTrack track) {
                    playOrQueueTrack(track, filePath, event);
                }

                @Override
                public void playlistLoaded(final AudioPlaylist playlist) {
                    if (!playlist.getTracks().isEmpty()) {
                        playOrQueueTrack(playlist.getTracks().getFirst(), filePath, event);
                    }
                }

                private void playOrQueueTrack(final AudioTrack track, final String path, final ChatInputInteractionEvent event) {
                    track.setUserData(path);
                    final String cleanName = getCleanTrackName(path);
                    if (player.startTrack(track, true)) {
                        updateVoiceStatus(cleanName);
                        event.editReply(Constants.MSG_NOW_PLAYING + cleanName + "`").subscribe();
                    } else {
                        trackQueue.offer(path);
                        event.editReply(Constants.MSG_ADDED_TO_QUEUE + cleanName + "`").subscribe();
                    }
                }

                @Override
                public void noMatches() {
                    event.editReply(Constants.MSG_FILE_UNPLAYABLE).subscribe();
                    deleteFileSafe(filePath, Constants.ERR_DELETE_UNPLAYABLE_FILE, Constants.ERR_DELETE_TEMP_FILE);
                }

                @Override
                public void loadFailed(final FriendlyException exception) {
                    ConsoleLogger.crash = false;
                    ConsoleLogger.handleThrowable(exception, true);
                    event.editReply(Constants.MSG_FILE_CORRUPTED + exception.getMessage() + Constants.MSG_FILE_CORRUPTED_DEL).subscribe();
                    deleteFileSafe(filePath, Constants.ERR_DELETE_CORRUPT_FILE, Constants.ERR_DELETE_TEMP_FILE);
                }
            });
        }

        public void playNextQueuedTrack() {
            final String nextFilePath = trackQueue.poll();
            if (nextFilePath == null) return;

            playerManager.loadItem(nextFilePath, new AudioLoadResultHandler() {
                @Override
                public void trackLoaded(final AudioTrack track) {
                    playTrack(track, nextFilePath);
                }

                @Override
                public void playlistLoaded(final AudioPlaylist playlist) {
                    if (!playlist.getTracks().isEmpty()) {
                        playTrack(playlist.getTracks().getFirst(), nextFilePath);
                    }
                }

                private void playTrack(final AudioTrack track, final String path) {
                    track.setUserData(path);
                    final String cleanName = getCleanTrackName(path);
                    updateVoiceStatus(cleanName);
                    sendNowPlayingMessage(cleanName);
                    player.playTrack(track);
                }

                @Override
                public void noMatches() {
                    sendMessage(Constants.MSG_MISSING_FILE + getCleanTrackName(nextFilePath) + Constants.MSG_MISSING_FILE_SKIP);
                    deleteFileSafe(nextFilePath, Constants.ERR_DELETE_MISSING_FILE, Constants.ERR_DELETE_TEMP_FILE);
                    playNextQueuedTrack();
                }

                @Override
                public void loadFailed(final FriendlyException exception) {
                    ConsoleLogger.crash = false;
                    ConsoleLogger.handleThrowable(exception, true);
                    sendMessage(Constants.MSG_UNSUPPORTED_FILE + getCleanTrackName(nextFilePath) + Constants.MSG_UNSUPPORTED_FILE_SKIP + exception.getMessage() + Constants.MSG_UNSUPPORTED_FILE_END);
                    deleteFileSafe(nextFilePath, Constants.ERR_DELETE_CORRUPT_FILE, Constants.ERR_DELETE_TEMP_FILE);
                    playNextQueuedTrack();
                }
            });
        }

        public void stopAndClear() {
            player.stopTrack();
            clearVoiceStatus();
            MusicManager.isPlaying = false;
            String path;
            while ((path = trackQueue.poll()) != null) {
                deleteFileSafe(path, Constants.ERR_DELETE_TEMP_FILES, Constants.ERR_DELETE_TEMP_FILE);
            }
        }

        @Override
        public void onTrackStart(final AudioPlayer player, final AudioTrack track) {
            MusicManager.isPlaying = true;
        }

        @Override
        public void onTrackException(final AudioPlayer player, final AudioTrack track, final FriendlyException exception) {
            ConsoleLogger.crash = false;
            ConsoleLogger.handleThrowable(exception, true);
            sendMessage("An error occurred while playing the track: " + exception.getMessage());
            final Object existingUserData = track.getUserData();
            if (existingUserData instanceof String) {
                deleteFileSafe((String) existingUserData, Constants.ERR_DELETE_CORRUPT_FILE, Constants.ERR_DELETE_TEMP_FILE);
            }
            player.stopTrack();
        }

        @Override
        public void onTrackEnd(final AudioPlayer player, final AudioTrack track, final AudioTrackEndReason endReason) {
            if (DataProvider.SHARED_VARIABLES.QUEUE_1 && !trackQueue.isEmpty()) {
                sendMessage(Constants.MSG_INTERNAL_ERROR);
                LoggingWebhook.logSync(Constants.ERR_INTERNAL_QUEUE_1);
                ConsoleLogger.crash(Constants.ERR_INTERNAL_QUEUE_1);
            }
            if (trackQueue.isEmpty() && !DataProvider.SHARED_VARIABLES.QUEUE_1) {
                sendMessage(Constants.MSG_QUEUE_FINISHED);
            }
            if (DataProvider.SHARED_VARIABLES.QUEUE_1) {
                DataProvider.SHARED_VARIABLES.QUEUE_1 = false;
            }

            final Object existingUserData = track.getUserData();

            if (existingUserData instanceof String) {
                deleteFileSafe((String) existingUserData, Constants.ERR_DELETE_PLAYED_FILE, Constants.ERR_DELETE_TEMP_FILE);
            }

            if (endReason.mayStartNext) {
                if (trackQueue.isEmpty()) {
                    clearVoiceStatus();
                    MusicManager.isPlaying = false;
                }
                playNextQueuedTrack();
            } else {
                if (trackQueue.isEmpty()) {
                    clearVoiceStatus();
                    MusicManager.isPlaying = false;
                }
            }
        }
    }
}
