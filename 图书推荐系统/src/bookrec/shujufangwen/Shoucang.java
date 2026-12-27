package bookrec.shujufangwen;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import bookrec.db.DBUtil;
import bookrec.shitilei.Book;

public class Shoucang {

    public List<Book> findBooksByUser(int userId) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT b.bookId, b.bookName, b.author, b.bookType, b.introduction " +
                     "FROM dbo.Favorites f " +
                     "JOIN dbo.Book b ON f.bookId = b.bookId " +
                     "WHERE f.userId = ? ORDER BY f.createdAt DESC";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapBook(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void add(int userId, int bookId) {
        String sql = "INSERT INTO dbo.Favorites(userId, bookId, createdAt) " +
                     "VALUES(?, ?, GETDATE())";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void remove(int userId, int bookId) {
        String sql = "DELETE FROM dbo.Favorites WHERE userId = ? AND bookId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean exists(int userId, int bookId) {
        String sql = "SELECT COUNT(*) FROM dbo.Favorites WHERE userId = ? AND bookId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int countByUser(int userId) {
        String sql = "SELECT COUNT(*) FROM dbo.Favorites WHERE userId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Book mapBook(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId(rs.getInt("bookId"));
        b.setBookName(rs.getString("bookName"));
        b.setAuthor(rs.getString("author"));
        b.setBookType(rs.getString("bookType"));
        b.setIntroduction(rs.getString("introduction"));
        return b;
    }
}