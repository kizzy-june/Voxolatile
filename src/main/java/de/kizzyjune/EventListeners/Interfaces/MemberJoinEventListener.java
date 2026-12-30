package de.kizzyjune.EventListeners.Interfaces;

import discord4j.core.event.domain.guild.MemberJoinEvent;

public interface MemberJoinEventListener {
    void execute(final MemberJoinEvent event);
}
