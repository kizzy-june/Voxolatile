package de.kizzyjune.System;

import de.kizzyjune.Main;
import de.kizzyjune.Throwables.Errors.*;
import de.kizzyjune.Throwables.Exceptions.CommandExecutionException;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.entity.channel.GuildMessageChannel;
import discord4j.core.object.entity.channel.VoiceChannel;
import reactor.core.publisher.Mono;

import java.io.FileNotFoundException;
import java.io.IOError;
import java.io.IOException;

import java.lang.management.ManagementFactory;
import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.ReadOnlyFileSystemException;
import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

import java.util.stream.Stream;

@SuppressWarnings("DataFlowIssue")
public final class Util {

    private static boolean hasReadToken = false;
    private static boolean hasReadWebhookUrl = false;
    private static boolean hasReadGroqToken = false;
    private static boolean hasReadPublicWebhookUrl = false;

    public static String uptime() {
        final long millis = ManagementFactory.getRuntimeMXBean().getUptime();

        final boolean aprilFoolz = Main.currentDateTime(false).contains("April 1");

        Long nanos = null;

        if (aprilFoolz) nanos = TimeUnit.MILLISECONDS.toNanos(millis) % 1000000000;
        

        final long days = TimeUnit.MILLISECONDS.toDays(millis);
        final long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
        final long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        final long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;

        final String standard = String.format("%d days, %d hours, %d minutes, %d seconds", days, hours, minutes, seconds);
        final String aprilFoolzString = String.format("%d NANOs", nanos);
        return aprilFoolz ? aprilFoolzString : standard;
    }

    static String getThrowableMessage(final Throwable t) {
        if (t.getClass().equals(OutOfMemoryError.class)) {
            return "The bot ran out of memory";
        } else if (t.getClass().equals(IllegalStateException.class)) {
            return "A component of the bot was in an invalid state";
        } else if (t.getClass().equals(IllegalArgumentException.class)) {
            return "An invalid argument was supplied to a component of the bot";
        } else if (t.getClass().equals(IOException.class) || t.getClass().equals(IOError.class)) {
            return "Something went wrong in an IO component";
        } else if (t.getClass().equals(NullPointerException.class)) {
            return "Null was supplied to a component that is unable to process null";
        } else if (t.getClass().equals(FileNotFoundException.class)) {
            return "A requested file was not found";
        } else if (t.getClass().equals(AccessDeniedException.class)) {
            return "Access to the file system was denied";
        } else if (t.getClass().equals(ReadOnlyFileSystemException.class)) {
            return "The file system was read-only";
        } else if (t.getClass().equals(StackOverflowError.class)) {
            return "The thread call stack ran out of memory";
        } else if (t.getClass().equals(ClassNotFoundException.class) || t.getClass().equals(NoClassDefFoundError.class)) {
            return "A required class wasn't found";
        } else if (t.getClass().equals(ArrayIndexOutOfBoundsException.class)) {
            return "There was an attempt to access an array out of bounds";
        } else if (t.getClass().equals(IndexOutOfBoundsException.class)) {
            return "There was an attempt to access something out of bounds";
        } else if (t.getClass().equals(AssertionError.class)) {
            return "An assertion failed";
        } else if (t.getClass().equals(BufferOverflowException.class)) {
            return "A buffer overflow occurred";
        } else if (t.getClass().equals(BufferUnderflowException.class)) {
            return "A buffer underflow occurred";
        } else if (t.getClass().equals(ArithmeticException.class)) {
            return "Arithmetic error";
        } else if (t.getClass().equals(NumberFormatException.class)) {
            return "Tried to process an incorrectly formatted number";
        } else if (t.getClass().equals(SecurityError.class)) {
            return "A security error has occurred";
        } else if (t.getClass().equals(BotInitialisationError.class)) {
            return "The bot failed to initialise";
        } else if (t.getClass().equals(FartError.class)) {
            return "All the things went wrong";
        } else if (t.getClass().equals(CommandExecutionException.class)) {
            return "Something went wrong while executing a command";
        } else if (t.getClass().equals(UnsupportedOperationException.class)) {
            return "An unsupported operation was attempted";
        } else if (t.getClass().equals(NoSuchElementException.class)) {
            return "A requested element didn't exist";
        }
        else if (t.getClass().equals(ExceptionInInitializerError.class)) {
            return "A class initialiser failed";
        } else if (t.getClass().equals(WatchDogError.class)) {
            return ((WatchDogError) t).watchdogFailed ? "A WatchDog failed" : "A WatchDog raised an error";
        }
        else {
            return "No specific reason returned from Util.getThrowableMessage";
        }
    }

    static String getThrowableType(final Throwable t) {
        if (t instanceof Exception) {
            return "Exception";
        } else if (t instanceof Error) {
            return "Error";
        } else {
            return "Throwable";
        }
    }

    public static void sendMsgWithCreateEvent(final String msg, final MessageCreateEvent event) {
        event.getMessage().getChannel()
                .flatMap(channel -> channel.createMessage(msg))
                .subscribe(
                        null,
                        // To-do: Report errors like this using ErrorReporter
                        err -> ConsoleLogger.err("Failed to send message: " + err.getMessage())
                );
    }

    static void sendMessage(final Snowflake guildId, final Snowflake channelId, final String msg) {
        final GatewayDiscordClient gateway = Main.getGateway();
        gateway.getGuildById(guildId)
                .flatMap(guild -> guild.getChannelById(channelId))
                .switchIfEmpty(Mono.fromRunnable(() ->
                        ConsoleLogger.err("Channel " + channelId.asString() + " was not found in guild " + guildId.asString())))
                .flatMap(channel -> {
                    if (channel instanceof final GuildMessageChannel messageChannel) {
                        return messageChannel.createMessage(msg);
                    }
                    ConsoleLogger.err("Channel " + channelId.asString() + " in guild " + guildId.asString() + " is not a message channel");
                    return Mono.empty();
                })
                .subscribe(
                        null,
                        err -> ConsoleLogger.err("Failed to send message to channel " + channelId.asString() + " in guild " + guildId.asString() + ": " + err.getMessage())
                );
    }

    static void setVoiceChannelStatus(final Snowflake guildId, final Snowflake channelId, final String status) {
        final GatewayDiscordClient gateway = Main.getGateway();
        gateway.getGuildById(guildId)
                .flatMap(guild -> guild.getChannelById(channelId))
                .switchIfEmpty(Mono.fromRunnable(() ->
                        ConsoleLogger.err("Channel " + channelId.asString() + " was not found in guild " + guildId.asString())))
                .flatMap(channel -> {
                    if (channel instanceof final VoiceChannel voiceChannel) {
                        return voiceChannel.setStatus(status, null);
                    }
                    ConsoleLogger.err("Channel " + channelId.asString() + " in guild " + guildId.asString() + " is not a voice channel");
                    return Mono.empty();
                })
                .subscribe(
                        null,
                        err -> ConsoleLogger.err("Failed to set voice channel status for channel " + channelId.asString() + " in guild " + guildId.asString() + ": " + err.getMessage())
                );
    }

    public static String getUserDisplayName(final String userId) {
        final GatewayDiscordClient gateway = Main.getGateway();
        try {
            return gateway.getUserById(Snowflake.of(userId))
                    .map(user -> user.getGlobalName().orElse(user.getUsername()))
                    .timeout(Duration.ofSeconds(10))
                    .onErrorResume(err -> {
                        ConsoleLogger.err("Failed to get display name for user " + userId + ": " + err.getMessage());
                        // Will eventually make a new ErrorReporter for this which will report these kinds of errors
                        return Mono.empty();
                    })
                    .defaultIfEmpty(userId)
                    .toFuture()
                    .join();
        } catch (final Throwable t) {
            if (t instanceof Error) {
                ConsoleLogger.handleThrowable(t,true);
                return null;
            }
            else return "error";
        }
    }

    public static String javaVersion2DigitsOnly() {
        final String javaVerRaw = System.getProperty("java.version");
        final char[] verChars = javaVerRaw.toCharArray();
        final StringBuilder sb = new StringBuilder();
        for (byte b = 0; b < 2; b++) {
            sb.append(verChars[b]);
        }
        return sb.toString();
    }

    static String getToken() throws IOException {
        if (!hasReadToken) {
            hasReadToken = true;
            return readLine(".env", 0);
        } else {
            ConsoleLogger.handleThrowable(new SecurityError("Tried to read getToken() more than once"), true);
            return null;
        }
    }

    static String getGroqToken() throws IOException {
        if (!hasReadGroqToken) {
            hasReadGroqToken = true;
            return readLine(".env", 2);
        } else {
            ConsoleLogger.handleThrowable(new SecurityError("Tried to read getGroqToken() more than once"), true);
            return null;
        }
    }

    static String getPublicWebhookUrl() throws IOException {
        if (!hasReadPublicWebhookUrl) {
            hasReadPublicWebhookUrl = true;
            return readLine(".env", 3);
        } else {
            ConsoleLogger.handleThrowable(new SecurityError("Tried to read getPublicWebhookUrl() more than once"), true);
            return null;
        }
    }

    static String getWebhookUrl() throws IOException {
        if (!hasReadWebhookUrl) {
            hasReadWebhookUrl = true;
            return readLine(".env", 1);
        } else {
            ConsoleLogger.handleThrowable(new SecurityError("Tried to read webhook URL more than once"), true);
            return null;
        }
    }

    @SuppressWarnings("unused")
    public static void cleanFile(final Path file) {
        // No need for isDir since Apache Commons IO has cleanDirectory
        if (file == null) {
            ConsoleLogger.handleThrowable(new NullPointerException("cleanFile() was called with null path"), true);
            return;
        }
        if (!Files.exists(file)) {
            ConsoleLogger.handleThrowable(new FileNotFoundException("Called cleanFile() but the file passed to it doesn't exist"), true);
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, true);
        }
    }

    @SuppressWarnings("SameParameterValue")
    public static String readLine(final String filePath, final int lineNumber) throws IOException {
        try (final Stream<String> lines = Files.lines(Path.of(filePath))) {
            if (!filePath.equals(".env")) {
                return lines.skip(lineNumber).findFirst().orElse(null);
            } else {
                final String line = lines.skip(lineNumber).findFirst().orElse(null);
                final int equalIndex = line.indexOf('=') + 1;
                return line.substring(equalIndex);
            }
        }
    }
}