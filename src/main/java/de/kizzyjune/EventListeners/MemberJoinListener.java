package de.kizzyjune.EventListeners;

import de.kizzyjune.EventListeners.Helpers.KizzyServerIdProvider;
import de.kizzyjune.EventListeners.Interfaces.MemberJoinEventListener;
import de.kizzyjune.PropClass;

import discord4j.core.event.domain.guild.MemberJoinEvent;

public final class MemberJoinListener extends PropClass implements MemberJoinEventListener {
    public MemberJoinListener() {
        super("welcomeChannel");
    }
    @Override
    public void execute(final MemberJoinEvent event) {
        final KizzyServerIdProvider idprov = new KizzyServerIdProvider();
        if (event.getGuildId().asString().equals(idprov.readId().asString())) {
            event.getClient().getChannelById(super.readSnowflakeLong())
                    .flatMap(chnl -> chnl.getRestChannel().createMessage(event.getMember().getMention() + ", welcome to the server!")).subscribe();
        }
    }
}