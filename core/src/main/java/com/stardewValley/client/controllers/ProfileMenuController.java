package com.stardewValley.client.controllers;

import com.stardewValley.client.GameClient;
import com.stardewValley.models.Result;
import com.stardewValley.models.User;
import com.stardewValley.util.PasswordUtil;

public class ProfileMenuController {

    public static Result changeUsername(String newUsername) {
        User user = GameClient.getCurrentUser();

        if (!newUsername.matches("^[a-zA-Z0-9_-]+$")) {
            return new Result(false, "Only letters, digits, underscore or dash allowed.");
        }

        if (newUsername.equals(user.getUsername())) {
            return new Result(true, "Username is unchanged.");
        }

        if (isUsernameTaken(newUsername)) {
            return new Result(false, "Username is already taken.");
        }

        user.setUsername(newUsername);
        return new Result(true, "Username changed.");
    }


    public static Result changeNickname(String newNickName) {
        User user = GameClient.getCurrentUser();

        if (newNickName.equals(user.getNickName())) {
            return new Result(true, "Nickname is unchanged.");
        }

        user.setNickName(newNickName);
        return new Result(true, "Nickname changed.");
    }

    public static Result changeEmail(String newEmail) {
        User user = GameClient.getCurrentUser();

        String emailPattern = "^[a-zA-Z0-9][a-zA-Z0-9._-]*[a-zA-Z0-9]@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if (!newEmail.matches(emailPattern) || newEmail.contains("..")) {
            return new Result(false, "Invalid email format.");
        }

        if (newEmail.equals(user.getEmail())) {
            return new Result(true, "Email is unchanged.");
        }

        user.setEmail(newEmail);
        return new Result(true, "Email changed.");
    }

    public static Result changePassword(String newPassword) {
        User user = GameClient.getCurrentUser();

        if (newPassword == null || newPassword.isEmpty()) {
            return new Result(true, "Password unchanged.");
        }

        if (newPassword.length() < 8) {
            return new Result(false, "Password must be at least 8 characters.");
        }

        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : newPassword.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
            if ("@#$%^&+=!".indexOf(c) >= 0) hasSpecial = true;
        }

        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            return new Result(false, "Password must include upper, lower, digit, special (@#$%^&+=!).");
        }

        user.setPassword(newPassword);
        return new Result(true, "Password changed.");
    }

    private static boolean isUsernameTaken(String username) {
        return !(boolean) GameClient.sendAndWaitForResponse("checkUsernameUnique",username,"isUsernameUnique").value;
    }
}
