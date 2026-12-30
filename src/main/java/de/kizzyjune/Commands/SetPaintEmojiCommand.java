package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.EventListeners.Helpers.EmojiParser;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Properties2;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import discord4j.core.object.emoji.Emoji;
import reactor.core.publisher.Mono;

import java.util.Optional;

public final class SetPaintEmojiCommand extends PropClass implements SlashCommand {
    public SetPaintEmojiCommand() {
        super("paintEmoji");
    }

    @Override
    public String getName() {
        return "setpaintreactionemoji";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final String input = event.getOption("emoji")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("");
        if (event.getUser().getId().asString().equals(Properties2.read("paintUserId"))) {
            final Optional<Emoji> parsed = EmojiParser.parseSingle(input);
            if (parsed.isEmpty()) {
                return event.reply("Invalid emoji. Use a standard emoji or a Discord custom emoji (<:name:id> or <a:name:id>)")
                        .withEphemeral(true);
            }
            final String formatted = parsed.get().asFormat();
            super.write(formatted);
            return event.reply("Success! Reaction emoji set to " + formatted).withEphemeral(true);
        }
        else {
            return event.reply(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }
    }
}