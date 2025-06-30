import controllers.RegisterLoginMenuController;
import models.App;
import models.ObjectsRegistry;
import models.Result;
import models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class RegisterLoginMenuControllerTest {

    @BeforeEach
    public void setUp() {
        App.clearUsers();// You must implement this in App
        ObjectsRegistry.loadObjects();
        App.setCurrentUser(null);  // Reset global state if applicable
    }

    @Test
    public void testRegisterSuccessful() {
        Scanner scanner = new Scanner("1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "johnDoe", "Password@123", "Password@123",
                "John", "john@example.com", "M", scanner
        );

        assertTrue(result.isSuccess());
        assertEquals("Registration successful!", result.getMessage());
        assertNotNull(App.getUser("johnDoe"));
    }

    @Test
    public void testRegisterDuplicateUsernameWithAcceptance() {
        App.addUser(new User("johnDoe", "Password@123", "nickname", "john@example.com", true, Map.entry(1, "dog")));
        Scanner scanner = new Scanner("yes\n1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "johnDoe", "Password@123", "Password@123",
                "John", "john2@example.com", "M", scanner
        );

        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("Registration successful"));
        assertEquals(2, App.getUsers().size());
    }

    @Test
    public void testRegisterDuplicateUsernameWithRejection() {
        App.addUser(new User("johnDoe", "Password@123", "nickname", "john@example.com", true, Map.entry(1, "dog")));
        Scanner scanner = new Scanner("no\n");

        Result result = RegisterLoginMenuController.register(
                "johnDoe", "Password@123", "Password@123",
                "John", "john2@example.com", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Registration cancelled. Please try again with a different username.", result.getMessage());
    }

    @Test
    public void testRegisterRandomPasswordAccepted() {
        Scanner scanner = new Scanner("b\n1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "randomPassUser", "random", "random",
                "Random", "random@example.com", "M", scanner
        );

        assertTrue(result.isSuccess());
        assertEquals("Registration successful!", result.getMessage());
    }

    @Test
    public void testRegisterRandomPasswordRejected() {
        Scanner scanner = new Scanner("c\n");

        Result result = RegisterLoginMenuController.register(
                "randomReject", "random", "random",
                "Random", "random@example.com", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("back to signup", result.getMessage());
    }

    @Test
    public void testInvalidUsername() {
        Scanner scanner = new Scanner("");

        Result result = RegisterLoginMenuController.register(
                "invalid username!", "Password@123", "Password@123",
                "nickname", "user@example.com", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Invalid username. Only letters, numbers and underscore are allowed.", result.getMessage());
    }

    @Test
    public void testInvalidPasswordRequirements() {
        Scanner scanner = new Scanner("1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "validUser", "weak", "weak",
                "nickname", "user@example.com", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Password must be at least 8 characters long", result.getMessage());
    }

    @Test
    public void testPasswordMismatch() {
        Scanner scanner = new Scanner("1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "validUser", "Password@123", "Different@123",
                "nickname", "user@example.com", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Password and confirmation do not match.", result.getMessage());
    }

    @Test
    public void testInvalidEmailFormat() {
        Scanner scanner = new Scanner("1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "validUser", "Password@123", "Password@123",
                "nickname", "bad-email@", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Invalid email format.", result.getMessage());
    }

    @Test
    public void testInvalidGender() {
        Scanner scanner = new Scanner("1\nanswer\nanswer\n");

        Result result = RegisterLoginMenuController.register(
                "validUser", "Password@123", "Password@123",
                "nickname", "user@example.com", "X", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Invalid gender. Please enter M, F.", result.getMessage());
    }

    @Test
    public void testSecurityAnswerMismatch() {
        Scanner scanner = new Scanner("1\nanswer\nwrong\n");

        Result result = RegisterLoginMenuController.register(
                "secureUser", "Password@123", "Password@123",
                "nickname", "user@example.com", "M", scanner
        );

        assertFalse(result.isSuccess());
        assertEquals("Security question answers do not match.", result.getMessage());
    }

    @Test
    public void testLoginSuccess() {
        App.addUser(new User("loginUser", "Secret@123", "nick", "mail@test.com", true, Map.entry(1, "dog")));

        Result result = RegisterLoginMenuController.login("loginUser", "Secret@123", true);

        assertTrue(result.isSuccess());
        assertEquals("Login successful.", result.getMessage());
        assertTrue(App.getCurrentUser().isLoggedIn());
    }

    @Test
    public void testLoginWrongPassword() {
        App.addUser(new User("loginUser", "Secret@123", "nick", "mail@test.com", true, Map.entry(1, "dog")));

        Result result = RegisterLoginMenuController.login("loginUser", "WrongPass", false);

        assertFalse(result.isSuccess());
        assertEquals("Incorrect password.", result.getMessage());
    }

    @Test
    public void testLoginUserNotFound() {
        Result result = RegisterLoginMenuController.login("ghostUser", "anyPass", false);

        assertFalse(result.isSuccess());
        assertEquals("Username not found.", result.getMessage());
    }

    @Test
    public void testForgetPasswordCorrect() {
        Map.Entry<Integer, String> qa = Map.entry(1, "dog");

        App.addUser(new User("forgotUser", "Old@123", "nick", "email@test.com", true, qa));

        Scanner scanner = new Scanner("dog\nnewPassword@123\n");

        Result result = RegisterLoginMenuController.forgetPassword("forgotUser", scanner);

        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("Password successfully changed"));
    }

    @Test
    public void testForgetPasswordWrongAnswer() {
        Map.Entry<Integer, String> qa = Map.entry(1, "dog");


        App.addUser(new User("forgotUser", "Old@123", "nick", "email@test.com", true, qa));

        Scanner scanner = new Scanner("wrongAnswer\n");

        Result result = RegisterLoginMenuController.forgetPassword("forgotUser", scanner);

        assertFalse(result.isSuccess());
        assertEquals("Incorrect security answer.", result.getMessage());
    }

    @Test
    public void testForgetPasswordUserNotFound() {
        Scanner scanner = new Scanner("");

        Result result = RegisterLoginMenuController.forgetPassword("noSuchUser", scanner);

        assertFalse(result.isSuccess());
        assertEquals("Username not found.", result.getMessage());
    }
}
