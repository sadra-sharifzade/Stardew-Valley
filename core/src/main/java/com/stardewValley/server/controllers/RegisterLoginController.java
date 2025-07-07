package com.stardewValley.server.controllers;

import com.esotericsoftware.kryonet.Connection;
import com.stardewValley.models.Result;
import com.stardewValley.models.User;
import com.stardewValley.models.commands.clientCommands.RegisterUser;
import com.stardewValley.models.commands.serverCommands.LoginStatus;
import com.stardewValley.server.MainServer;
import com.stardewValley.util.PasswordUtil;
import com.stardewValley.util.RandomGenerator;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RegisterLoginController {
    public static boolean checkUsernameUnique(String username) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return false;
        } catch (SQLException e) {
            return true;
        }
    }

    public static int registerUser(RegisterUser reg, Connection connection) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO users (username, passwordHash,passwordSalt,nickName,email,isMale,maxMoney,gamesPlayed," +
                    "gameIds,questionId,questionText,tokenCookie) VALUES (?, ?,?,?,?,?,0,0,\"\",?,?,\"\")");
            stmt.setString(1, reg.username);
            stmt.setString(2, reg.passwordHash);
            stmt.setString(3, reg.passwordSalt);
            stmt.setString(4, reg.nickname);
            stmt.setString(5, reg.email);
            stmt.setInt(6, reg.isMale ? 1 : 0);
            stmt.setInt(7, reg.securityQuestionIndex);
            stmt.setString(8, reg.securityQuestionAnswer);
            stmt.executeUpdate();
            MainServer.addUser(
                new User(reg.id, reg.username, reg.passwordHash, reg.passwordSalt, reg.nickname, reg.email, reg.isMale,
                         reg.securityQuestionIndex, reg.securityQuestionAnswer), connection.getID());
            return conn.prepareStatement("SELECT * FROM users WHERE username = " + reg.username).executeQuery().getInt(
                0);
        } catch (SQLException e) {
            return -1;
        }
    }

    public static LoginStatus login(String username, String password, Connection connection) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            String passwordHash = rs.getString("passwordHash");
            String passwordSalt = rs.getString("passwordSalt");
            if (PasswordUtil.hashPassword(password, passwordSalt).equals(passwordHash)) {
                RegisterUser reg = new RegisterUser(rs.getInt(1), rs.getString(2), rs.getString(4), rs.getString(3),
                                                    rs.getString(5),
                                                    rs.getString(6), rs.getBoolean(7), rs.getInt(8),
                                                    rs.getString(9));
                MainServer.addUser(
                    new User(reg.id, reg.username, reg.passwordHash, reg.passwordSalt, reg.nickname, reg.email,
                             reg.isMale, reg.securityQuestionIndex, reg.securityQuestionAnswer), connection.getID());
                return new LoginStatus(new Result(true, ""), generateToken(username, conn), reg);
            } else {
                return new LoginStatus(new Result(false, "Wrong password!"), "", null);
            }
        } catch (SQLException e) {

            e.printStackTrace();
            return new LoginStatus(new Result(false, "the username doesn't exist!"), "", null);
        }
    }

    private static String generateToken(String username, java.sql.Connection conn) {
        String token = RandomGenerator.generateRandomString(15, true);
        try {
            PreparedStatement stmt = conn.prepareStatement("UPDATE users SET tokenCookie = ? WHERE username = ?");
            stmt.setString(1, token);
            stmt.setString(2, username);
            stmt.executeUpdate();
        } catch (SQLException s) {
            s.printStackTrace();
        }
        return token;
    }

    public static boolean checkSecurityQuestion(String username, String answer) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            String answerToSec = rs.getString("questionText");
            return answerToSec.equals(answer);
        } catch (SQLException e) {
            return false;
        }
    }

    public static void changePassword(String username, String newPassword) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("UPDATE users SET password = ? WHERE username = ?");
            stmt.setString(1, newPassword);
            stmt.setString(2, username);
        } catch (SQLException e) {
        }
    }

    public static RegisterUser checkToken(String token, Connection connection) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE tokenCookie = ?");
            stmt.setString(1, token);
            ResultSet rs = stmt.executeQuery();
            RegisterUser reg =
                new RegisterUser(rs.getInt(1), rs.getString(2), rs.getString(4), rs.getString(3), rs.getString(5),
                                 rs.getString(6), rs.getBoolean(7), rs.getInt(8), rs.getString(9));
            MainServer.addUser(
                new User(reg.id, reg.username, reg.passwordHash, reg.passwordSalt, reg.nickname, reg.email, reg.isMale,
                         reg.securityQuestionIndex, reg.securityQuestionAnswer), connection.getID());
            return reg;
        } catch (SQLException e) {
            return null;
        }
    }
}
