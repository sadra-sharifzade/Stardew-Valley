import controllers.ProfileMenuController;
import models.App;
import models.ObjectsRegistry;
import models.Result;
import models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ProfileMenuControllerTest {

    private User testUser;

    @BeforeEach
    public void setUp() {
        App.clearUsers();
        ObjectsRegistry.loadObjects();
        testUser = new User("testUser", "Password@123", "TestNick", "test@example.com", true, Map.entry(1, "dog"));
        App.addUser(testUser);
        App.setCurrentUser(testUser);
    }

    @Test
    public void testChangeUsernameSuccess() {
        Result result = ProfileMenuController.changeUsername("newUser");
        assertTrue(result.isSuccess());
        assertEquals("Username Changed Successfully.", result.getMessage());
        assertEquals("newUser", testUser.getUsername());
    }

    @Test
    public void testChangeUsernameInvalidFormat() {
        Result result = ProfileMenuController.changeUsername("invalid username!");
        assertFalse(result.isSuccess());
        assertEquals("Invalid username. Only letters, numbers and underscore are allowed.", result.getMessage());
    }

    @Test
    public void testChangeUsernameSameAsCurrent() {
        Result result = ProfileMenuController.changeUsername("testUser");
        assertFalse(result.isSuccess());
        assertEquals("username must be different.", result.getMessage());
    }

    @Test
    public void testChangeNicknameSuccess() {
        Result result = ProfileMenuController.changeNickname("NewNick");
        assertTrue(result.isSuccess());
        assertEquals("nickName Changed Successfully.", result.getMessage());
        assertEquals("NewNick", testUser.getNickName());
    }

    @Test
    public void testChangeNicknameSameAsCurrent() {
        Result result = ProfileMenuController.changeNickname("TestNick");
        assertFalse(result.isSuccess());
        assertEquals("nickname must be different.", result.getMessage());
    }

    @Test
    public void testChangeEmailSuccess() {
        Result result = ProfileMenuController.changeEmail("new@example.com");
        assertTrue(result.isSuccess());
        assertEquals("email Changed Successfully.", result.getMessage());
        assertEquals("new@example.com", testUser.getEmail());
    }

    @Test
    public void testChangeEmailInvalidFormat() {
        Result result = ProfileMenuController.changeEmail("invalid-email");
        assertFalse(result.isSuccess());
        assertEquals("Invalid email format.", result.getMessage());
    }

    @Test
    public void testChangePasswordSuccess() {
        Result result = ProfileMenuController.changePassword("NewPass@123", "Password@123");
        assertTrue(result.isSuccess());
        assertEquals("password Changed Successfully.", result.getMessage());
        assertTrue(testUser.checkPassword("NewPass@123"));
    }

    @Test
    public void testChangePasswordTooShort() {
        Result result = ProfileMenuController.changePassword("Short1!", "Password@123");
        assertFalse(result.isSuccess());
        assertEquals("Password must be at least 8 characters long", result.getMessage());
    }

    @Test
    public void testChangePasswordMissingUpperCase() {
        Result result = ProfileMenuController.changePassword("lowercase1@", "Password@123");
        assertFalse(result.isSuccess());
        assertEquals("Password must contain at least one uppercase letter", result.getMessage());
    }

    @Test
    public void testChangePasswordMissingLowerCase() {
        Result result = ProfileMenuController.changePassword("UPPERCASE1@", "Password@123");
        assertFalse(result.isSuccess());
        assertEquals("Password must contain at least one lowercase letter", result.getMessage());
    }

    @Test
    public void testChangePasswordMissingDigit() {
        Result result = ProfileMenuController.changePassword("NoDigits@", "Password@123");
        assertFalse(result.isSuccess());
        assertEquals("Password must contain at least one number", result.getMessage());
    }

    @Test
    public void testChangePasswordMissingSpecialChar() {
        Result result = ProfileMenuController.changePassword("NoSpecial123", "Password@123");
        assertFalse(result.isSuccess());
        assertEquals("Password must contain at least one special character (@#$%^&+=!)", result.getMessage());
    }

    @Test
    public void testChangePasswordInvalidRegex() {
        // Missing required pattern constraints
        Result result = ProfileMenuController.changePassword("abcd1234", "Password@123");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Password must contain"));
    }

    @Test
    public void testChangePasswordOldPasswordIncorrect() {
        Result result = ProfileMenuController.changePassword("NewPass@123", "WrongOldPass");
        assertFalse(result.isSuccess());
        assertEquals("password is incorrect.", result.getMessage());
    }

    @Test
    public void testChangePasswordSameAsOld() {
        Result result = ProfileMenuController.changePassword("Password@123", "Password@123");
        assertFalse(result.isSuccess());
        assertEquals("Password must be different.", result.getMessage());
    }

    @Test
    public void testShowUserInfo() {
        testUser.setMaxMoney(500);
        testUser.setGamesPlayed(10);

        Result result = ProfileMenuController.showUserInfo();

        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("Username: testUser"));
        assertTrue(result.getMessage().contains("Highest Money Earned: $500"));
        assertTrue(result.getMessage().contains("Games Played: 10"));
    }
}
