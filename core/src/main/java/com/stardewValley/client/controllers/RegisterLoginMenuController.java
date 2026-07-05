package com.stardewValley.client.controllers;

import com.stardewValley.client.GameClient;
import com.stardewValley.models.User;
import com.stardewValley.util.PasswordUtil;
import com.stardewValley.models.Result;
import com.stardewValley.models.commands.clientCommands.RegisterUser;
import com.stardewValley.models.commands.serverCommands.LoginStatus;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

public class RegisterLoginMenuController {

    private static final String[] SECURITY_QUESTIONS = {
            "What was your first pet's name?",
            "What city were you born in?",
            "What is your mother's maiden name?",
            "What was the name of your first school?",
            "What was your childhood nickname?"
    };

    public static Result checkRegister(final String username, String password,
                                       final String confirmPassword,
                                       final String email) {


        if (!username.matches("^[a-zA-Z0-9-]+$")) {
            return new Result(false, "Invalid username. Only letters, numbers and underscore are allowed.");
        }

        if (isUsernameTaken(username)) {
            return new Result(false, "Username is already taken.");
        }

        if (password.length() < 8) {
            return new Result(false, "Password must be at least 8 characters long");
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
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

        if (!password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")) {
            return new Result(false, "Password must contain at least one uppercase, one lowercase, " +
                    "one number, one special character, and be at least 8 characters long.");
        }


        if (!password.equals(confirmPassword)) {
            return new Result(false, "Password and confirmation do not match.");
        }


        if (!email.matches(
                "^[a-zA-Z0-9][a-zA-Z0-9._-]*[a-zA-Z0-9]@[a-zA-Z0-9][a-zA-Z0-9.-]*[a-zA-Z0-9]\\.[a-zA-Z]{2,}$") ||
                email.contains("..")) {
            return new Result(false, "Invalid email format.");
        }



        return new Result(true, "Registration successful!");
    }

    public static String generateRandomPassword() {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "@#$%^&+=!";
        String all = upper + lower + digits + special;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(special.charAt(random.nextInt(special.length())));


        for (int i = 4; i < 8; i++) {
            password.append(all.charAt(random.nextInt(all.length())));
        }


        char[] passwordArray = password.toString().toCharArray();
        for (int i = 0; i < passwordArray.length; i++) {
            int randomIndex = random.nextInt(passwordArray.length);
            char temp = passwordArray[i];
            passwordArray[i] = passwordArray[randomIndex];
            passwordArray[randomIndex] = temp;
        }

        return new String(passwordArray);
    }


    private static boolean isUsernameTaken(String username) {
        return !(boolean) GameClient.sendAndWaitForResponse("checkUsernameUnique",username,"isUsernameUnique").value;
    }

    public static Result login(String userName, String password, boolean stayLoggedIn) {
        if ((boolean) GameClient.sendAndWaitForResponse("checkUsernameUnique",userName,"isUsernameUnique").value) {
            return new Result(false, "that username does not exist.");
        }
        LoginStatus x = (LoginStatus) GameClient.sendAndWaitForResponse("login", List.of(userName, password), "loginStatus").value;
        if (!x.result.isSuccess()) return x.result;
        RegisterUser reg = x.registerUser;
        GameClient.setCurrentUser(new User(reg.id,reg.username,reg.passwordHash,reg.passwordSalt,reg.nickname,reg.email,reg.isMale,reg.securityQuestionIndex,reg.securityQuestionAnswer,reg.avatarPath,
                                           reg.gameIds,reg.maxMoney,reg.gamesPlayed));
        if (stayLoggedIn) {
            try {
                Files.createDirectories(Paths.get("userdata"));
                var t = new FileWriter("userdata/start.txt");
                t.write(x.tokenCookie);
                t.flush();
                t.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return new Result(true, "Login successful!");
    }

    public static boolean forgetPassword(String username, String answer) {
        return (boolean)GameClient.sendAndWaitForResponse("forgetPassword",List.of(username,answer),"securityQuestionCheck").value;
    }

    public static void register(final String username, String password,
                                final String confirmPassword, final String nickname,
                                final String email, final String gender,Map.Entry<Integer,String> security) {
        String passwordSalt = PasswordUtil.generateSalt();
        String passwordHash = PasswordUtil.hashPassword(password, passwordSalt);
        int id = (int)GameClient.sendAndWaitForResponse(new RegisterUser(-1, username, passwordSalt, passwordHash, nickname, email,
                                         gender.equalsIgnoreCase("Male"), security.getKey(), security.getValue()),"userIdAfterRegister").value;
        GameClient.setCurrentUser(new User(id,username, passwordSalt, passwordHash, nickname, email,
                                           gender.equalsIgnoreCase("Male"), security.getKey(), security.getValue()));
    }

    public static Result changePassword(String username, String newPassword) {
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

        GameClient.send("changePassword",List.of(username,newPassword));

        return new Result(true, "password Changed Successfully.");
    }
}
