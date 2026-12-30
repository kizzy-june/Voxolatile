package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Random;
import de.kizzyjune.System.StatusThingy;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import discord4j.core.object.presence.ClientActivity;
import discord4j.core.object.presence.Status;
import reactor.core.publisher.Mono;

import java.util.Optional;

public final class StatusCommand implements SlashCommand {
    @Override
    public String getName() {
        return "status";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        if (!DataProvider.isOnAllowList(event.getUser().getId().asString())) {
            return event.reply()
                    .withEphemeral(true)
                    .withContent(DataProvider.SHARED_CONSTANTS.ACCESS_DENIED);
        }

        final Optional<ApplicationCommandInteractionOption> setOption = event.getOption("set");
        if (setOption.isPresent()) {
            return handleSet(event, setOption.get());
        }

        if (event.getOption("reset").isPresent()) {
            return handleReset(event);
        }

        return event.reply("Unknown subcommand").withEphemeral(true);
    }

    private Mono<Void> handleSet(final ChatInputInteractionEvent event, final ApplicationCommandInteractionOption subcommand) {
        final String text = subcommand.getOption("text")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("")
                .trim();

        final String type = subcommand.getOption("type")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("custom");

        final String presenceChoice = subcommand.getOption("presence")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("online");

        final Status presenceStatus = switch (presenceChoice) {
            case "idle" -> Status.IDLE;
            case "dnd" -> Status.DO_NOT_DISTURB;
            case "invisible" -> Status.INVISIBLE;
            default -> Status.ONLINE;
        };

        final ClientActivity activity = switch (type) {
            case "playing" -> ClientActivity.playing(text);
            case "listening" -> ClientActivity.listening(text);
            case "watching" -> ClientActivity.watching(text);
            case "streaming" -> ClientActivity.streaming(text, Random.randBool() ? "https://www.youtube.com" : "https://twitch.tv");
            case "competing" -> ClientActivity.competing(text);
            default -> ClientActivity.custom(text);
        };

        final String formattedActivity = switch (type) {
            case "playing" -> "Playing " + text;
            case "listening" -> "Listening to " + text;
            case "watching" -> "Watching " + text;
            case "streaming" -> "Streaming " + text;
            case "competing" -> "Competing in " + text;
            default -> text;
        };

        final String formattedPresence = switch (presenceChoice) {
            case "idle" -> "Idle";
            case "dnd" -> "Do Not Disturb";
            case "invisible" -> "Invisible";
            default -> "Online";
        };

        return StatusThingy.setCustomStatus(presenceStatus, activity, text)
                .then(event.reply("Status set to **" + formattedActivity + "** (" + formattedPresence + ")\nAuto status paused until custom status has been cleared")
                        .withEphemeral(true));
    }

    private Mono<Void> handleReset(final ChatInputInteractionEvent event) {
        if (!StatusThingy.resumeAutoStatus()) {
            return event.reply("Auto status is already active").withEphemeral(true);
        }
        return event.reply("Custom status cleared & auto status resumed").withEphemeral(true);
    }
}
