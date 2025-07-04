package com.stardewValley.server;

import com.stardewValley.models.User;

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
                                tokenCookie TEXT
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
            return new User(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getBoolean(7),
                            Map.entry(rs.getInt(8), rs.getString(9)));
        } catch (SQLException e) {
            return null;
        }
    }

    public static User getUserById(int id) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:game.db")) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE id = ?");
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            return new User(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getBoolean(7),
                            Map.entry(rs.getInt(8), rs.getString(9)));
        } catch (SQLException e) {
            return null;
        }
    }
}
