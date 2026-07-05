package com.stardewValley.util;

public class RandomGenerator {
    public static String generateRandomString(int length,boolean alphaNumeric) {
        String all = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        if (!alphaNumeric) all += "@#$%^&+=!";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(all.charAt((int) (Math.random() * all.length())));
        }
        return sb.toString();
    }
}
