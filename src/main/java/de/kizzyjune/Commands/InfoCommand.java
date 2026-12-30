package de.kizzyjune.Commands;

import de.kizzyjune.Commands.Interfaces.SlashCommand;
import de.kizzyjune.Main;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.DataProvider;
import de.kizzyjune.System.Util;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import reactor.core.publisher.Mono;

public final class InfoCommand extends PropClass implements SlashCommand {

    public InfoCommand() {
        super("multiple");
    }

    @Override
    public String getName() {
        return "info";
    }

    @Override
    public Mono<Void> handle(final ChatInputInteractionEvent event) {
        final StringBuilder sb = new StringBuilder();
        sb.append("### Bot information:\n");
        sb.append("Version: ");
        sb.append(DataProvider.SHARED_CONSTANTS.BOT_INFO[0]);
        sb.append("\n");
        sb.append("Bot uptime: ");
        sb.append(Util.uptime());
        sb.append("\n");
        sb.append("Bot started on ");
        sb.append(Main.startUpTimeDate);
        sb.append("\n");
        sb.append("Host OS time: ");
        sb.append(Main.currentDateTime(true));
        sb.append("\n");
        sb.append("Java version: ");
        sb.append(Util.javaVersion2DigitsOnly());
        sb.append("\n");
        super.addPropToPropList("kizzyUserId");
        super.addPropToPropList("paintUserId");
        final String[] ids = super.getQueuedProps();
        super.flushQueuedProps();
        final String[] displaynames = new String[2];
        displaynames[0] = Util.getUserDisplayName(ids[0]);
        displaynames[1] = Util.getUserDisplayName(ids[1]);
        sb.append(String.format("Made by [%s](<https://discord.com/users/%s>), hosted by [%s](<https://discord.com/users/%s>)", displaynames[0], ids[0], displaynames[1], ids[1]));
        sb.append("\n");
        sb.append("-# Written in Java");
        return event.reply(sb.toString()).withEphemeral(false);
    }
}