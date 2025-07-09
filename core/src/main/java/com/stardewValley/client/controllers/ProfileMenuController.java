package com.stardewValley.client.controllers;

import com.stardewValley.models.Result;

public class ProfileMenuController {
    public static Result changeUsername(String newUsername) {
        /*Player player = App.getCurrentUser();
        if (!newUsername.matches("^[a-zA-Z0-9-]+$")) {
            return new Result(false, "Invalid username. Only letters, numbers and underscore are allowed.");
        }

        if (newUsername.equals(player.getUsername())) {
            return new Result(false, "username must be different.");
        }
        if (App.getUser(newUsername) != null) return new Result(false, "username exist.");
        player.setUsername(newUsername);*/

        return new Result(true, "Username Changed Successfully.");
    }

    public static Result changeNickname(String newNickName) {
        /*Player player = App.getCurrentUser();

        if (newNickName.equals(player.getNickName())) {
            return new Result(false, "nickname must be different.");
        }

        player.setNickName(newNickName);*/
        return new Result(true, "nickName Changed Successfully.");
    }

    public static Result changeEmail(String newEmail) {
        /*Player player = App.getCurrentUser();

        if (!newEmail.matches(
                "^[a-zA-Z0-9][a-zA-Z0-9._-]*[a-zA-Z0-9]@[a-zA-Z0-9][a-zA-Z0-9.-]*[a-zA-Z0-9]\\.[a-zA-Z]{2,}$") ||
                newEmail.contains("..")) {
            return new Result(false, "Invalid email format.");
        }
        if (newEmail.equals(player.getEmail())) {
            return new Result(false, "email must be different.");
        }

        player.setEmail(newEmail);*/
        return new Result(true, "email Changed Successfully.");
    }

    public static Result changePassword(String newPassword, String oldPassword) {
        /*Player player = App.getCurrentUser();

        if (newPassword.length() < 8) {
            return new Result(false, "Password must be at least 8 characters long");
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : newPassword.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
            if ("@#$%^&+=!".indexOf(c) >= 0) hasSpecial = true;
        }

        if (!hasUpper) {
            return new Result(false, "Password must contain at least one uppercase letter");
        }
        if (!hasLower) {
            return new Result(false, "Password must contain at least one lowercase letter");
        }
        if (!hasDigit) {
            return new Result(false, "Password must contain at least one number");
        }
        if (!hasSpecial) {
            return new Result(false, "Password must contain at least one special character (@#$%^&+=!)");
        }

        if (!newPassword.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")) {
            return new Result(false, "Password must contain at least one uppercase, one lowercase, " +
                    "one number, one special character, and be at least 8 characters long.");
        }

        if (!player.checkPassword(oldPassword)) {
            return new Result(false, "password is incorrect.");
        }


        if (newPassword.equals(oldPassword)) {
            return new Result(false, "Password must be different.");
        }

        player.setPassword(newPassword);*/

        return new Result(true, "password Changed Successfully.");
    }

    public static Result showUserInfo() {
        /*Player player = App.getCurrentUser();

        if (player == null) {
            return new Result(false, "User not found.");
        }
        //TODO
        String message = "=== User Profile ===\n"
                + "Username: " + player.getUsername() + "\n"
                + "Nickname: " + player.getNickName() + "\n"
                + "Highest Money Earned: $" + player.getMaxMoney() + "\n"
                + "Number of Games Played: " + player.getGamesPlayed();*/

        return new Result(true, "message");
    }
}
