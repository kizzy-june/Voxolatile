package de.kizzyjune.EventListeners.Helpers;

import de.kizzyjune.PropClass;
import discord4j.common.util.Snowflake;

public final class KizzyServerIdProvider extends PropClass {
    public KizzyServerIdProvider() {
        super("kizzyServerId");
    }
    public Snowflake readId() {
        return super.readSnowflakeLong();
    }
}