package controllers;

import models.App;
import models.Result;
import models.User;
import models.enums.Menu;

import java.security.SecureRandom;
import java.util.Map;
import java.util.Scanner;

public class RegisterLoginMenuController {

    private static final String[] SECURITY_QUESTIONS = {
            "What was your first pet's name?",
            "What city were you born in?",
            "What is your mother's maiden name?",
            "What was the name of your first school?",
            "What was your childhood nickname?"
    };

    public static Result register(final String username, String password,
                                  final String confirmPassword, final String nickname,
                                  final String email, final String gender,
                                  Scanner scanner) {


        if (!username.matches("^[a-zA-Z0-9-]+$")) {
            return new Result(false, "Invalid username. Only letters, numbers and underscore are allowed.");
        }

        String finalUsername = username;
        if (isUsernameTaken(username)) {
            System.out.println("Username '" + username + "' already exists.");

            // Generate one random alternative
            String suggestedUsername = username + new SecureRandom().nextInt(1000);
            System.out.println("Suggested username: " + suggestedUsername);

            System.out.print("Would you like to use this suggested username? (yes/no): ");
            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.equals("yes") || choice.equals("y")) {
                finalUsername = suggestedUsername;
            } else {
                return new Result(false, "Registration cancelled. Please try again with a different username.");
            }
        }

        String finalPassword = password;
        if (password.equals("random")) {
            while (true) {
                String randomPass = generateRandomPassword();
                System.out.println("your password is : " + randomPass +
                                           " , do you take it? (a:another pass , b : yes , c: go to register menu)");
                String choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("a")) {continue;} else if (choice.equals("b")) {
                    finalPassword = randomPass;
                    break;
                } else {
                    return new Result(false, "back to signup");
                }
            }
        } else {

            if (finalPassword.length() < 8) {
                return new Result(false, "Password must be at least 8 characters long");
            }

            boolean hasUpper = false;
            boolean hasLower = false;
            boolean hasDigit = false;
            boolean hasSpecial = false;

            for (char c : finalPassword.toCharArray()) {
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

            if (!finalPassword.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")) {
                return new Result(false, "Password must contain at least one uppercase, one lowercase, " +
                        "one number, one special character, and be at least 8 characters long.");
            }


            if (!finalPassword.equals(confirmPassword)) {
                return new Result(false, "Password and confirmation do not match.");
            }
        }

        if (!email.matches(
                "^[a-zA-Z0-9][a-zA-Z0-9._-]*[a-zA-Z0-9]@[a-zA-Z0-9][a-zA-Z0-9.-]*[a-zA-Z0-9]\\.[a-zA-Z]{2,}$") ||
                email.contains("..")) {
            return new Result(false, "Invalid email format.");
        }


        if (!gender.matches("^[MFmf]$")) {
            return new Result(false, "Invalid gender. Please enter M, F.");
        }


        System.out.println("\nPlease select a security question:");
        for (int i = 0; i < SECURITY_QUESTIONS.length; i++) {
            System.out.println((i + 1) + ". " + SECURITY_QUESTIONS[i]);
        }

        int questionNum;
        while (true) {
            System.out.print("Enter question number (1-" + SECURITY_QUESTIONS.length + "): ");
            try {
                questionNum = Integer.parseInt(scanner.nextLine());
                if (questionNum >= 1 && questionNum <= SECURITY_QUESTIONS.length) {
                    break;
                }
                System.out.println("Invalid selection. Please try again.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }

        System.out.print("Enter your answer: ");
        String answer = scanner.nextLine();

        System.out.print("Confirm your answer: ");
        String answerConfirm = scanner.nextLine();

        if (!answer.equals(answerConfirm)) {
            return new Result(false, "Security question answers do not match.");
        }


        Map.Entry<Integer, String> securityQA = Map.entry(questionNum - 1, answer);

        // Create new user
        boolean isMale = gender.equalsIgnoreCase("M");

        User newUser = new User(finalUsername, finalPassword, nickname, email, isMale, securityQA);
        App.addUser(newUser);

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

        // Ensure at least one character from each category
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
        for (User user : App.getUsers()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public static Result login(String userName, String password, boolean stayLoggedIn) {
        User user = App.getUser(userName);

        if (user == null) {
            return new Result(false, "Username not found.");
        }

        if (!user.checkPassword(password)) {
            return new Result(false, "Incorrect password.");
        }

        App.setCurrentMenu(Menu.MAIN_MENU);
        App.setCurrentUser(user);

        if (stayLoggedIn) {
            //implement stay logged in
            //TODO
            user.setLoggedIn(true);
        }

        return new Result(true, "Login successful.");
    }

    public static Result forgetPassword(String username, Scanner scanner) {
        User user = App.getUser(username);

        if (user == null) {
            return new Result(false, "Username not found.");
        }

        System.out.println("Please answer your security question:");
        int number = user.getQuestions().getKey();
        String givenAnswer = user.getQuestions().getValue();
        System.out.println("Question: " + SECURITY_QUESTIONS[number]);
        String answer = scanner.nextLine();

        if (!givenAnswer.equals(answer)) {
            App.setCurrentMenu(Menu.REGISTER_LOGIN_MENU);
            return new Result(false, "Incorrect security answer.");
        }

        System.out.println("Security check passed. Please enter a new password:");
        String newPassword = scanner.nextLine();
        if (newPassword.equals("random")) {
            newPassword = RegisterLoginMenuController.generateRandomPassword();
        }
        user.setPassword(newPassword);

        return new Result(true, "Password successfully changed to : " + newPassword + ".");
    }
}