package de.kizzyjune.System;

import java.io.IOException;
import java.nio.file.*;

public final class EarlyRun {

    private EarlyRun() {}

    // Code inside run executes before the actual bot code, so Discord-related things are uninitialised, proceed with caution.
    final static Path logsFolder = Paths.get("logs");
    private static final Path queuedMusicFolder = Path.of("queued_music");
    static final Path sysLogFolder = Path.of("logs/system");
    private static final Path dynamicFolder = Path.of("dynamic");
    static final Path[] files = {Path.of("dynamic/fuckingcoolpeople.txt"),Path.of("dynamic/userblacklist.txt"),Path.of("dynamic/serverblacklist.txt"),Path.of("dynamic/statuses.txt")};

    public static void run() throws Throwable {
        checkForReadOnlyFs();

        ioChecks();

        final DataProvider dprov = new DataProvider();

        if (!dprov.loadLists()) {
            ConsoleLogger.handleThrowable(DataProvider.cachedThrowable,false);
        }
    }

    @SuppressWarnings({"UnnecessaryReturnStatement"})
    private static void checkForReadOnlyFs() {
        if (sysLogFolder.getFileSystem().isReadOnly()) {
            markAsReadOnly(null);
            return;
        }
        try {
            final Path testFile = Path.of("test.chr");
            Files.createFile(testFile);
            Files.writeString(testFile,"MeOw");
            Files.deleteIfExists(testFile);
        } catch (final Throwable t) {
            if (t.getClass().equals(AccessDeniedException.class)) {
                markAsReadOnly("Access was denied");
                return;
            }
            else {
                ConsoleLogger.handleThrowable(t,false);
            }
        }
    }

    private static void markAsReadOnly(final String reason) {
        if (DataProvider.SHARED_VARIABLES.READ_ONLY_FS) ConsoleLogger.handleThrowable(new IllegalStateException("Already set to read-only!"),true);
        DataProvider.SHARED_VARIABLES.READ_ONLY_FS = true;
        ConsoleLogger.warn("File system is read-only/Write failure, disabling features that require writing to the FS");
        if (reason != null) ConsoleLogger.warn(reason);
    }

    private static void ioChecks() throws IOException {
        boolean hasMadeCorrections = false;

        if (!Files.exists(dynamicFolder)) {
            Files.createDirectories(dynamicFolder);
            ConsoleLogger.warn("Dynamic folder doesn't exist, creating it...");
        }

        for (final Path file : files) {
            if (!Files.exists(file)) {
                Files.createFile(file);
                ConsoleLogger.warn("Missing file " + file + " has been created");
                if (!hasMadeCorrections) hasMadeCorrections = true;
            }
        }

        if (DataProvider.SHARED_VARIABLES.READ_ONLY_FS) {
            ConsoleLogger.log("Skipping IO checks due to read-only filesystem.");
            return;
        }

        final Path systemFolder = Paths.get("system");

        if (!Files.exists(systemFolder)) {
            Files.createDirectories(systemFolder);
            ConsoleLogger.warn("System folder doesn't exist, creating it...");
        }

        if (!Files.exists(queuedMusicFolder)) {
            Files.createDirectories(queuedMusicFolder);
            ConsoleLogger.warn("Queued Music folder doesn't exist, creating it...");
        }

        if (hasMadeCorrections) {
            ConsoleLogger.warn("Missing files have been created, pls review before running bot again");
            System.exit(0);
        }
    }
}