package de.kizzyjune.System;

import de.kizzyjune.Throwables.Errors.WatchDogError;

import java.nio.file.Paths;

public final class MakeWatchDogs {
    private static final String[] dogs = {"dyanmicDog","sysdog"};
    public static void init() throws Throwable {
        final WatchDog dynamicDog = new WatchDog();
        dynamicDog.start(Paths.get("dynamic"), ((kind, _) -> {
            if (kind.name().equals("ENTRY_CREATE")) {
                final DataProvider dprov = new DataProvider();
                if (!dprov.loadLists()) {
                    ConsoleLogger.handleThrowable(DataProvider.cachedThrowable,true);
                }
                ConsoleLogger.log(("WatchDog " + dogs[0] + " raised " + kind + " on dynamic, reloading lists!"));
            } else {
                ConsoleLogger.handleThrowable(new WatchDogError("WatchDog " + dogs[0] + " returned with " + kind,false),true);
            }
        }));
        ConsoleLogger.log("Made " + dogs[0]);
        final WatchDog sysdog = new WatchDog();
        sysdog.start(Paths.get("system"), ((kind, _) -> {
            if (kind.name().equals("ENTRY_DELETE")) {
                ConsoleLogger.handleThrowable(new WatchDogError("(Raised from WatchDog " + dogs[1] + "), ENTRY_DELETE on system directory",false), true);
            } else {
                ConsoleLogger.log("WatchDog " + dogs[1] + " raised " + kind + " on system");
            }
        }));
        ConsoleLogger.log("Made " + dogs[1]);
    }
}