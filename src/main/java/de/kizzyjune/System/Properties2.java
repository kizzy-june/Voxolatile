package de.kizzyjune.System;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOError;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@SuppressWarnings({"Convert2Diamond"})
public final class Properties2 {

    private Properties2() {}

    private static final Properties propz = new Properties();
    private static final Path file = Path.of("system/conf.properties");
    public static final String[] properties = {"msgReactsForPaint","paintEmoji","msgReactsKizzy","kizzyEmojis","startupCounter","welcomeChannel","byeChannel","kizzyServerId","aiChannelId","kizzyUserId","paintUserId"};
    private static final List<String> propList = new ArrayList<>();
    public static final String[] defaultValues = {"false","🔏","false","😳 ☕ <:emogres:1532800065469550872>","0","0","0","0","0","0","0"};
    // Want some emoji IDs? Well here ya go

    static {
        propList.addAll(Arrays.asList(properties));
        try {
            if (!Files.exists(file)) {
                Files.createFile(file);
                ConsoleLogger.warn("Props file was missing and has been created");
            }
            propz.load(new FileReader(file.toFile()));
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, true);
            System.exit(1);
        }
        boolean hasMadeCorrections = false;
        for (byte b = 0; b < properties.length; b++) {
            if (propz.getProperty(properties[b]) == null) {
                if (!hasMadeCorrections) hasMadeCorrections = true;
                propz.setProperty(properties[b], defaultValues[b]);
                ConsoleLogger.warn("Adding missing property " + properties[b] + "...");
            }
        }
        ConsoleLogger.log("\uD83D\uDC4D"); // TO ANYONE: DO NOT REMOVE, IT WILL KILL US ALL!!!!!
        if (hasMadeCorrections) {
            save(false, false);
            ConsoleLogger.warn("Has made correction to the props file\nShutting down in case something needs to be set in it");
            System.exit(0);
        }
    }
    
    public static void loadClass() {
        ConsoleLogger.log("JVM now has to load class " + Properties2.class.getName());
    }

    public static boolean isProp(final String prop) {
        return propList.contains(prop);
    }

    public static String read(final String property) {
        return propz.getProperty(property);
    }

    public static void write(final String property, final String content) {
        propz.setProperty(property,content);
    }

    public static void save(final boolean isShuttingDown, final boolean isCrashing) {
        try {
            if (!Files.exists(file.getParent())) {
                Files.createDirectories(file.getParent());
            }
            propz.store(new FileWriter(file.toFile()),"Props file for Voxolatile");
        } catch (final Throwable t) {
            if (isShuttingDown) ConsoleLogger.err("Failed to save props file, ignoring because JVM is shutting down");
            else if (isCrashing) ConsoleLogger.crash(t.getClass().equals(IOException.class) || t.getClass().equals(IOError.class) ? "Failed to save props file, ignoring because crash had already occurred AND an IO problem has occurred" : "Failed to save config file, ignoring because crash had already occurred");
            else ConsoleLogger.handleThrowable(t, true);
        }
    }
}