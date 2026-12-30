package de.kizzyjune;

import de.kizzyjune.System.ConsoleLogger;
import de.kizzyjune.System.Properties2;

import discord4j.common.util.Snowflake;

import java.util.ArrayList;
import java.util.List;

public abstract class PropClass {
    private static final List<String> propList = new ArrayList<>();
    // Why the actual fuck did I make this static?
    // To-do for next update: propList per instance
    private final String key;
    protected PropClass(final String key) {
        this.key = key;
    }

    protected final String read() {
      return Properties2.read(this.key);
    }

    protected final boolean isProp(final String prop) {
        return Properties2.isProp(prop);
    }

    protected final Snowflake readSnowflakeLong() {
        return Snowflake.of(Long.parseLong(Properties2.read(this.key)));
    }

    protected final boolean readBool() {
        return Boolean.parseBoolean(Properties2.read(key));
    }


    @SuppressWarnings("UnnecessaryCallToStringValueOf")
    protected final void incrementLong() {
        write(String.valueOf(readLong() + 1));
    }

    @SuppressWarnings("UnnecessaryCallToStringValueOf")
    protected final void incrementShort() {
        write(String.valueOf(readShort() + 1));
    }

    protected final void writeFreely(final String prop, final String data) {
        if (!key.equals("all")) ConsoleLogger.handleThrowable(new IllegalArgumentException("Can only write props freely if key is 'all'"),false);
        Properties2.write(prop,data);
    }

    protected final long readLong() {
        return Long.parseLong(this.read());
    }

    protected final short readShort() {
        return Short.parseShort(this.read());
    }

    protected final void write(final String data) {
        Properties2.write(key,data);
    }
    protected final void addPropToPropList(final String prop) {
       propList.add(Properties2.read(prop));
    }
    protected final String[] getQueuedProps() {
        if (!key.equals("multiple")) ConsoleLogger.handleThrowable(new IllegalArgumentException("In case class wants to read multiple props, key has to be 'multiple'"),true);
        if (propList.isEmpty()) ConsoleLogger.handleThrowable(new IllegalStateException("No props in prop list"),true);
        final String[] propArray = new String[propList.toArray().length];
        for (byte b = 0; b < propArray.length; b++) {
            propArray[b] = propList.get(b);
        }
        return propArray;
    }
    protected final void flushQueuedProps() {
        if (propList.isEmpty()) ConsoleLogger.warn("Flushed propList when it was empty");
        propList.clear();
    }
}