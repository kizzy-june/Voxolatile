package de.kizzyjune.EventListeners.Helpers;

import discord4j.common.util.Snowflake;
import discord4j.core.object.emoji.Emoji;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class EmojiParser {
    private static final Pattern CUSTOM_EMOJI_PATTERN = Pattern.compile("^<(a?):([a-zA-Z0-9_]+):(\\d+)>$");
    private static final Pattern CUSTOM_EMOJI_INLINE = Pattern.compile("<a?:[a-zA-Z0-9_]+:\\d+>");
    private static final Pattern BARE_CUSTOM_EMOJI_PATTERN = Pattern.compile("^(?:(a):|:)?([a-zA-Z0-9_]+):(\\d{17,20})$");
    private static final Pattern SHORTCODE_PATTERN = Pattern.compile("^:[a-zA-Z0-9_]+:$");
    private static final Pattern WHITESPACE_OR_COMMA = Pattern.compile("[\\s,]+");

    private EmojiParser() {}

    public static Optional<Emoji> parseSingle(final String raw) {
        final String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }

        final Matcher customMatcher = CUSTOM_EMOJI_PATTERN.matcher(trimmed);
        if (customMatcher.matches()) {
            return buildCustomEmoji(customMatcher.group(3), customMatcher.group(2), !customMatcher.group(1).isEmpty());
        }

        final Matcher bareMatcher = BARE_CUSTOM_EMOJI_PATTERN.matcher(trimmed);
        if (bareMatcher.matches()) {
            return buildCustomEmoji(bareMatcher.group(3), bareMatcher.group(2), "a".equals(bareMatcher.group(1)));
        }

        if (trimmed.contains("<") || trimmed.contains(">")
                || WHITESPACE_OR_COMMA.matcher(trimmed).find()
                || SHORTCODE_PATTERN.matcher(trimmed).matches()) {
            return Optional.empty();
        }

        return Optional.of(Emoji.unicode(trimmed));
    }

    public static List<Emoji> parseAll(final String raw) {
        final List<Emoji> emojis = new ArrayList<>();
        for (final String token : tokenise(raw)) {
            parseSingle(token).ifPresent(emojis::add);
        }
        return emojis;
    }

    public static Optional<List<Emoji>> parseAllStrict(final String raw) {
        final List<String> tokens = tokenise(raw);
        if (tokens.isEmpty()) {
            return Optional.empty();
        }
        final List<Emoji> emojis = new ArrayList<>(tokens.size());
        for (final String token : tokens) {
            final Optional<Emoji> parsed = parseSingle(token);
            if (parsed.isEmpty()) {
                return Optional.empty();
            }
            emojis.add(parsed.get());
        }
        return Optional.of(emojis);
    }

    public static String formatAll(final List<Emoji> emojis) {
        return emojis.stream()
                .map(Emoji::asFormat)
                .collect(Collectors.joining(" "));
    }

    private static List<String> tokenise(final String raw) {
        final String separated = CUSTOM_EMOJI_INLINE.matcher(raw).replaceAll(" $0 ").trim();
        if (separated.isEmpty()) {
            return List.of();
        }
        final String[] parts = WHITESPACE_OR_COMMA.split(separated);
        final List<String> tokens = new ArrayList<>(parts.length);
        for (final String part : parts) {
            if (!part.isEmpty()) {
                tokens.add(part);
            }
        }
        return tokens;
    }

    private static Optional<Emoji> buildCustomEmoji(final String idStr, final String name, final boolean animated) {
        try {
            return Optional.of(Emoji.custom(Snowflake.of(idStr), name, animated));
        } catch (final NumberFormatException ignored) {
            return Optional.empty();
        }
    }
}
