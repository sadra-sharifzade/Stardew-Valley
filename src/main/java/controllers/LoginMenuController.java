package controllers;

import models.App;
import models.Result;
import models.User;
import models.enums.Menu;

import java.util.Map;
import java.util.Scanner;

public class LoginMenuController {
    public static Result login(String userName, String password, String stayLoggedIn) {
        User user = App.getUser(userName);

        if (user == null) {
            return new Result(false, "Username not found.");
        }

        if (!user.getPassword().equals(password)) {
            return new Result(false, "Incorrect password.");
        }

        user.setLoggedIn(true);
        App.setCurrentMenu(Menu.MAIN_MENU);
        App.setCurrentUser(user);

        if ("true".equalsIgnoreCase(stayLoggedIn)) {
            //implement stay logged in
            //TODO
        }

        return new Result(true, "Login successful.");
    }

    public static Result forgetPassword(String username, Scanner scanner) {
        User user = App.getUser(username);

        if (user == null) {
            return new Result(false, "Username not found.");
        }

        System.out.println("Please answer your security questions:");

        for (Map.Entry<Integer, String> entry : user.getQuestions().entrySet()) {
            System.out.println("Question: " + entry.getValue());
            String answer = scanner.nextLine();

            if (!String.valueOf(entry.getKey()).equals(answer)) {
                App.setCurrentMenu(Menu.LOGIN_MENU);
                return new Result(false, "Incorrect security answer.");
            }
        }

        System.out.println("Security check passed. Please enter a new password:");
        String newPassword = scanner.nextLine();
        if (newPassword.equals("random")){
            newPassword = RegisterMenuController.generateRandomPassword();
        }
        user.setPassword(newPassword);

        return new Result(true, "Password successfully changed to : " + newPassword + ".");
    }

}
