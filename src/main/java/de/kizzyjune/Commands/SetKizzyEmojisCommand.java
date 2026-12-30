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

import java.util.List;
import java.util.Optional;

public final class SetKizzyEmojisCommand extends PropClass implements SlashCommand {
    public SetKizzyEmojisCommand() {
        super("kizzyEmojis");
    }

    @Override
    public String getName() {
        return "setkizzyreactionemojis";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final String input = event.getOption("emojis")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("");
        if (event.getUser().getId().asString().equals(Properties2.read("kizzyUserId"))) {
            final Optional<List<Emoji>> parsed = EmojiParser.parseAllStrict(input);
            if (parsed.isEmpty()) {
                return event.reply("Invalid emoji list. Use standard emojis and/or Discord custom emojis (<:name:id> or <a:name:id>), separated by spaces or commas")
                        .withEphemeral(true);
            }
            final String formatted = EmojiParser.formatAll(parsed.get());
            super.write(formatted);
            return event.reply("Success! Reaction emojis set to " + formatted).withEphemeral(true);
        } else {
            return event.reply(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }
    }
}
