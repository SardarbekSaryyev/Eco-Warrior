package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AchievementModel {
    private final Database db;

    public AchievementModel(Database db) {
        this.db = db;
    }

    public List<Achievement> getAll() throws SQLException {
        List<Achievement> list = new ArrayList<>();
        String sql = "SELECT username, achievement, destroyer, fire FROM tachievement ORDER BY achievement DESC";
        try (Connection c = db.connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Achievement(rs.getString(1), rs.getInt(2), rs.getInt(3), rs.getInt(4)));
            }
        }
        return list;
    }

    public boolean userExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tachievement WHERE username = ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Tabel tidak memakai primary key, jadi username dicek dulu sebelum di-insert.
    public void ensureUser(String username) throws SQLException {
        if (userExists(username)) {
            return;
        }
        String sql = "INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES (?, 0, 0, 0)";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    public int getAchievement(String username) throws SQLException {
        String sql = "SELECT achievement FROM tachievement WHERE username = ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void addResult(String username, int destroyer, int fire, int achievement) throws SQLException {
        String sql = "UPDATE tachievement SET destroyer = destroyer + ?, fire = fire + ?, "
                + "achievement = achievement + ? WHERE username = ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, destroyer);
            ps.setInt(2, fire);
            ps.setInt(3, achievement);
            ps.setString(4, username);
            ps.executeUpdate();
        }
    }
}
