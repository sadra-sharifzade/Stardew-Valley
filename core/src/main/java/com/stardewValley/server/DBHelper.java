package com.stardewValley.server;

import com.stardewValley.models.User;
import com.stardewValley.models.commands.clientCommands.RegisterUser;

import java.sql.*;
import java.util.Map;

public class DBHelper {
    private static final String DB_URL = "jdbc:sqlite:game.db";

    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                String sql = """
                        CREATE TABLE IF NOT EXISTS users (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            username TEXT UNIQUE NOT NULL,
                            passwordHash TEXT NOT NULL,
                            passwordSalt TEXT NOT NULL,
                            nickname TEXT NOT NULL,
                            email TEXT NOT NULL,
                            isMale INTEGER,
                            maxMoney INTEGER,
                            gamesPlayed INTEGER,
                            gameIds TEXT,
                            questionId INTEGER,
                            questionText TEXT NOT NULL,
                            tokenCookie TEXT,
                            avatar TEXT
                        );
                    """;
                Statement stmt = conn.createStatement();
                stmt.execute(sql);
                System.out.println("✅ Database initialized.");
            }
        } catch (SQLException e) {
            System.err.println("❌ DB Init Error: " + e.getMessage());
        }
    }

    public static User getUserByUsername(String username) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            RegisterUser reg = new RegisterUser(rs.getInt("id"), rs.getString("username"), rs.getString("passwordSalt"),
                                                rs.getString("passwordHash"),
                                                rs.getString("nickname"),
                                                rs.getString("email"), rs.getBoolean("isMale"),
                                                rs.getInt("questionId"),
                                                rs.getString("questionText"), rs.getString("avatar"),
                                                rs.getString("gameIds"), rs.getInt("maxMoney"),
                                                rs.getInt("gamesPlayed"));
            return new User(reg.id, reg.username, reg.passwordHash, reg.passwordSalt, reg.nickname, reg.email,
                            reg.isMale, reg.securityQuestionIndex, reg.securityQuestionAnswer, reg.avatarPath,
                            reg.gameIds, reg.maxMoney, reg.gamesPlayed);
        } catch (SQLException e) {
            return null;
        }
    }

    public static void updateUser(User user) {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("UPDATE users SET maxMoney=?,gamesPlayed=?,gameIds=? WHERE id = ?");
            stmt.setInt(1, user.getMaxMoney());
            stmt.setInt(2, user.getGamesPlayed());
            StringBuilder sb= new StringBuilder();
            for (int i : user.getGameIds()) {
                sb.append(i);
                sb.append(",");
            }
            sb.deleteCharAt(sb.length()-1);
            stmt.setString(3, sb.toString());
            stmt.setInt(4, user.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
        }
    }
}
