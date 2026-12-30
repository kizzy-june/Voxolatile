package de.kizzyjune.System;

public final class StringUtils {

    private StringUtils() {}

    public static String reverse(final String in) {
        if (in.isEmpty()) return "";
        return new StringBuilder(in).reverse().toString();
    }

    public static String randomise(final String in) {
        if (in.isEmpty()) return "";
        final char[] chars = in.toCharArray();
        final StringBuilder sb = new StringBuilder();
        for (short s = 0; s < chars.length; s++) {
            sb.append(chars[Random.intWithRange(0,chars.length,false)]);
        }
        return sb.toString();
    }

    @SuppressWarnings("SimplifiableConditionalExpression")
    public static String uppercaseLowercase(final String in, final boolean lowercaseUppercase) {
        if (in.isEmpty()) return "";
        final char[] chars = in.toCharArray();
        final char[] newChars = new char[chars.length];
        for (short s = 0; s < chars.length; s++) {
            if (!lowercaseUppercase ? s % 2 == 0 : s % 2 != 0) {
               String lowercase = String.valueOf(chars[s]);
               lowercase = lowercase.toLowerCase();
               newChars[s] = lowercase.charAt(0);
            }
            else {
                String uppercase = String.valueOf(chars[s]);
                uppercase = uppercase.toUpperCase();
                newChars[s] = uppercase.charAt(0);
            }
        }
        final StringBuilder sb = new StringBuilder();
        for (final char newChar : newChars) {
            sb.append(newChar);
        }
        return sb.toString();
    }

    static String masterHackerText(String in) {
        if (in.isEmpty()) return "";
        in = uppercaseLowercase(in,true);
        final char[] inputChars = in.toCharArray();
        final char[] newChars = new char[inputChars.length];
        for (short s = 0; s < inputChars.length; s++) {
            if (inputChars[s] == 'e' || inputChars[s] == 'E') newChars[s] = '3';
            else if (inputChars[s] == 'o' || inputChars[s] == 'O') newChars[s] = '0';
            else if (inputChars[s] == 'i' || inputChars[s] == 'I') newChars[s] = '1';
            else newChars[s] = inputChars[s];
        }
        final StringBuilder sb = new StringBuilder();
        for (final char newChar : newChars) {
            sb.append(newChar);
        }
        return sb.toString();
    }
}