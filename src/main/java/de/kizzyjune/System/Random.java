package de.kizzyjune.System;

import gb.paintdev.MakeTrulseKt;

import java.util.concurrent.ThreadLocalRandom;

public final class Random {

    private Random() {}

    static int intWithRange(final int min, final int max, final boolean add1ToMax) {
        final ThreadLocalRandom rand = ThreadLocalRandom.current();
        if (add1ToMax) {
            int gen = rand.nextInt(min, max + (max != Integer.MAX_VALUE ? 1 : 0));
            if (gen == Integer.MAX_VALUE - 1 && max == Integer.MAX_VALUE) gen++;
            return gen;
        }
        else return rand.nextInt(min, max);
    }

    public static byte randByte() {
        return (byte) ThreadLocalRandom.current().nextInt(Byte.MIN_VALUE, Byte.MAX_VALUE + 1);
    }

    public static short randShort() {
        return (short) ThreadLocalRandom.current().nextInt(Short.MIN_VALUE, Short.MAX_VALUE + 1);
    }

    public static int randInt() {
        return ThreadLocalRandom.current().nextInt();
    }

    public static long randLong() {
        return ThreadLocalRandom.current().nextLong();
    }

    public static float randFloat() {
        return ThreadLocalRandom.current().nextFloat();
    }

    public static double randDouble() {
        return ThreadLocalRandom.current().nextDouble();
    }

    public static boolean randBool() {
        return MakeTrulseKt.getTrulse().invoke();
    }
}