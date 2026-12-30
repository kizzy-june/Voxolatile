package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.System.Random;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public final class RandomCommand implements SlashCommand {
    @Override
    public String getName() {
        return "random";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final StringBuilder sb = new StringBuilder();
        final String[] text = {"Random signed byte: ", "Random signed short: ", "Random signed int: ",
        "Random signed long: ", "Random signed float: ", "Random signed double: ", "Random bool: "};
        final Object[] randoms = {Random.randByte(), Random.randShort(), Random.randInt(), Random.randLong(),
                BigDecimal.valueOf(Random.randFloat()), BigDecimal.valueOf(Random.randDouble()), Random.randBool()};
        for (byte b = 0; b < randoms.length; b++) {
            sb.append(text[b]);
            sb.append(randoms[b]);
            sb.append("\n");
        }
        return event.reply(sb.toString()).withEphemeral(false);
    }
}