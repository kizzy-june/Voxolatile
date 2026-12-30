package de.kizzyjune.EventListeners;

import de.kizzyjune.EventListeners.Helpers.KizzyServerIdProvider;
import de.kizzyjune.EventListeners.Interfaces.MemberLeaveEventListener;
import de.kizzyjune.PropClass;
import de.kizzyjune.System.ConsoleLogger;
import discord4j.core.event.domain.guild.MemberLeaveEvent;
import discord4j.core.object.entity.Member;

public final class MemberLeaveListener extends PropClass implements MemberLeaveEventListener {
    public MemberLeaveListener() {
        super("byeChannel");
    }
    @Override
    public void execute(final MemberLeaveEvent event) {
        final KizzyServerIdProvider idprov = new KizzyServerIdProvider();
        if (event.getGuildId().asString().equals(idprov.readId().asString())) {
            final String displayName = event.getMember()
                    .map(Member::getDisplayName)
                    .orElseGet(() -> event.getUser().getGlobalName().orElse(event.getUser().getUsername()));
            event.getClient().getChannelById(super.readSnowflakeLong())
                    .flatMap(chnl -> chnl.getRestChannel().createMessage(displayName + ", left, hope they have a good day"))
                    .subscribe(null, err -> ConsoleLogger.handleThrowable(err, true));
        }
    }
}