package bookrec.shujufangwen;

import bookrec.db.DBUtil;
import bookrec.shitilei.User;

import java.sql.*;

public class UserDao {

    public User login(String username, String password) {
        String sql = "SELECT userId, username, nickname, " +
                     "CONVERT(varchar(19), createdAt, 120) AS createdAt " +
                     "FROM dbo.Users WHERE username = ? AND password = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean exists(String username) {
        String sql = "SELECT COUNT(*) FROM dbo.Users WHERE username = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public User register(String username, String password, String nickname) {
        String sql = "INSERT INTO dbo.Users(username, password, nickname, createdAt) " +
                     "VALUES(?, ?, ?, GETDATE())";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, nickname);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        return login(username, password);
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("userId"));
        u.setUsername(rs.getString("username"));
        u.setNickname(rs.getString("nickname"));
        u.setCreatedAt(rs.getString("createdAt"));
        return u;
    }
}