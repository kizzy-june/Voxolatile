package de.kizzyjune.Throwables.Errors;

public final class WatchDogError extends BotError {
    public final boolean watchdogFailed;
    public WatchDogError(final String in, final boolean watchdogFailed) {
        this.watchdogFailed = watchdogFailed;
        super(in);
    }
}