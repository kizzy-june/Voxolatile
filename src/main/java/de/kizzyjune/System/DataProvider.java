package de.kizzyjune.System;

import de.kizzyjune.Commands.AfkCommand;
import de.kizzyjune.PropClass;

import java.nio.file.Files;
import java.util.List;

import static de.kizzyjune.System.EarlyRun.files;

public final class DataProvider extends PropClass {

    public DataProvider() {
        super("kizzyServerId");
    }
    private static List<String> fuckingCoolPeople = null;
    private static List<String> usrBlacklist = null;
    private static List<String> svrBlacklist = null;
    static List<String> statuses = null;

    {
        try {
            fuckingCoolPeople = Files.readAllLines(files[0]);
            usrBlacklist = Files.readAllLines(files[1]);
            svrBlacklist = Files.readAllLines(files[2]);
            statuses = Files.readAllLines(files[3]);
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t,false);
        }
    }
    public static volatile Throwable cachedThrowable = null;
    public static final class SHARED_CONSTANTS {
        private SHARED_CONSTANTS() {}

        public static final String ACCESS_DENIED = "Access denied";
        public static String TOKEN;
        public static boolean isDbg;

        static {
            try {
                isDbg = Boolean.parseBoolean(Util.readLine(".env", 4));
            } catch (final Throwable t) {
                isDbg = false;
                ConsoleLogger.handleThrowable(t,false);
            }
            try {
                TOKEN = Util.getToken();
            } catch (final Throwable t) {
                ConsoleLogger.handleThrowable(t, false);
            }
        }

        public static final String[] BOT_INFO = {"13.0", "Voxolatile", "kizzy-june"};
        // Doing the Microsoft move, let's skip a version
        public static final String no = "no";
        public static final String ERR_RO_FS = "Running on read-only FS, this action is not possible.";
        // ReFS?
        // Nah, RoFS!
        static final String ERROR = "Something went wrong.";

    }

    static volatile boolean autoStatus = true;

    public static boolean isBlacklisted(final String userId, final String serverId) {
        if (usrBlacklist.isEmpty() || svrBlacklist.isEmpty()) return false;
        for (final String id : usrBlacklist) {
            if (id.equals(userId)) return true;
        }
        for (final String id : svrBlacklist) {
            if (id.equals(serverId)) return true;
        }
        return false;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isOnAllowList(final String userId) {
        if (fuckingCoolPeople.isEmpty()) return false;
        for (final String uid : fuckingCoolPeople) {
            if (uid.equals(userId)) return true;
        }
        return false;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean loadLists() {
        try {
            fuckingCoolPeople = Files.readAllLines(files[0]);
            usrBlacklist = Files.readAllLines(files[1]);
            svrBlacklist = Files.readAllLines(files[2]);
            statuses = Files.readAllLines(files[3]);
            AfkCommand.loadFromDisk();
            return true;
        } catch (final Throwable t) {
            cachedThrowable = t;
            return false;
        }
    }
    public static final class SHARED_VARIABLES {
        private SHARED_VARIABLES() {}

        public static volatile boolean QUEUE_1 = false;
        public static volatile boolean READ_ONLY_FS = false;
    }
}