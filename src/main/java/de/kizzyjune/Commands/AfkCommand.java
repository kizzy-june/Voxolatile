package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.WatchDog;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AfkCommand implements SlashCommand {
    private static final Path AFK_USERS_FILE = Path.of("system/afkusers.txt");
    private static final Path AFK_REASONS_FILE = Path.of("system/afkreasons.txt");
    private static final Object FILE_LOCK = new Object();
    private static final String DEFAULT_REASON = "No reason provided";

    private static final Map<String, String> afkUsers = new ConcurrentHashMap<>();

    @Override
    public String getName() {
        return "afk";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final String uId = event.getUser().getId().asString();
        if (afkUsers.containsKey(uId)) {
            afkUsers.remove(uId);
            saveToDisk();
            return event.reply("You're no longer AFK").withEphemeral(false);
        } else {
            String reason = event.getOption("reason")
                    .flatMap(ApplicationCommandInteractionOption::getValue)
                    .map(ApplicationCommandInteractionOptionValue::asString)
                    .orElse(DEFAULT_REASON);
            if (reason.isBlank()) reason = DEFAULT_REASON;
            afkUsers.put(uId, reason);
            saveToDisk();
            return event.reply("You're now AFK with reason:\n" + reason).withEphemeral(false);
        }
    }

    public static String getReason(final String uId) {
        return afkUsers.getOrDefault(uId, "null");
    }

    public static boolean isUserAfk(final String uID) {
        return afkUsers.containsKey(uID);
    }

    public static void loadFromDisk() throws IOException {
        synchronized (FILE_LOCK) {
            if (!DataProvider.SHARED_VARIABLES.READ_ONLY_FS) {
                final Path parent = AFK_USERS_FILE.getParent();
                if ((parent != null && !Files.exists(parent))
                        || !Files.exists(AFK_USERS_FILE)
                        || !Files.exists(AFK_REASONS_FILE)) {
                    WatchDog.runIgnored(() -> {
                        if (parent != null && !Files.exists(parent)) {
                            Files.createDirectories(parent);
                        }
                        if (!Files.exists(AFK_USERS_FILE)) {
                            Files.createFile(AFK_USERS_FILE);
                        }
                        if (!Files.exists(AFK_REASONS_FILE)) {
                            Files.createFile(AFK_REASONS_FILE);
                        }
                    }, AFK_USERS_FILE, AFK_REASONS_FILE);
                }
            }

            final Map<String, String> loadedReasons = new HashMap<>();
            if (Files.exists(AFK_REASONS_FILE)) {
                for (final String line : Files.readAllLines(AFK_REASONS_FILE, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) continue;
                    final int sep = line.indexOf('=');
                    if (sep <= 0) continue;
                    final String uId = line.substring(0, sep).trim();
                    if (uId.isEmpty()) continue;
                    String reason = unescapeReason(line.substring(sep + 1));
                    if (reason.isBlank()) reason = DEFAULT_REASON;
                    loadedReasons.put(uId, reason);
                }
            }

            final Map<String, String> loadedAfkUsers = new HashMap<>();
            if (Files.exists(AFK_USERS_FILE)) {
                for (final String line : Files.readAllLines(AFK_USERS_FILE, StandardCharsets.UTF_8)) {
                    final String uId = line.trim();
                    if (uId.isEmpty()) continue;
                    loadedAfkUsers.put(uId, loadedReasons.getOrDefault(uId, DEFAULT_REASON));
                }
            }

            afkUsers.keySet().retainAll(loadedAfkUsers.keySet());
            afkUsers.putAll(loadedAfkUsers);
        }
    }

    public static void saveToDisk() {
        if (DataProvider.SHARED_VARIABLES.READ_ONLY_FS) {
            ConsoleLogger.warn("Skipping AFK list save due to read-only filesystem");
            return;
        }
        synchronized (FILE_LOCK) {
            try {
                final List<String> userLines = new ArrayList<>(afkUsers.size());
                final List<String> reasonLines = new ArrayList<>(afkUsers.size());
                for (final Map.Entry<String, String> entry : afkUsers.entrySet()) {
                    userLines.add(entry.getKey());
                    reasonLines.add(entry.getKey() + "=" + escapeReason(entry.getValue()));
                }

                WatchDog.runIgnored(() -> {
                    final Path parent = AFK_USERS_FILE.getParent();
                    if (parent != null && !Files.exists(parent)) {
                        Files.createDirectories(parent);
                    }
                    Files.write(AFK_USERS_FILE, userLines, StandardCharsets.UTF_8);
                    Files.write(AFK_REASONS_FILE, reasonLines, StandardCharsets.UTF_8);
                }, AFK_USERS_FILE, AFK_REASONS_FILE);
            } catch (final Throwable t) {
                ConsoleLogger.handleThrowable(t, false);
            }
        }
    }

    private static String escapeReason(final String reason) {
        return reason
                .replace("\\", "\\\\")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private static String unescapeReason(final String raw) {
        final StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            final char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                final char next = raw.charAt(++i);
                switch (next) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case '\\' -> sb.append('\\');
                    default -> sb.append('\\').append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}