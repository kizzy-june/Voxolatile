package de.kizzyjune.EventListeners.Interfaces;

import discord4j.core.event.domain.guild.MemberLeaveEvent;

public interface MemberLeaveEventListener {
    void execute(final MemberLeaveEvent event);
}
