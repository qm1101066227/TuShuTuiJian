package bookrec.shujufangwen;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import bookrec.db.DBUtil;
import bookrec.shitilei.Book;
import bookrec.shitilei.Jieyue;

public class Jieyuejilu {

    public List<Book> findBooksByUser(int userId) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT DISTINCT b.bookId, b.bookName, b.author, b.bookType, b.introduction " +
                     "FROM dbo.BorrowRecords r " +
                     "JOIN dbo.Book b ON r.bookId = b.bookId " +
                     "WHERE r.userId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapBook(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Jieyue> findRecordsByUser(int userId) {
        List<Jieyue> list = new ArrayList<>();
        String sql = "SELECT r.recordId, b.bookId, b.bookName, b.author, b.bookType, " +
                     "CONVERT(varchar(19), r.borrowDate, 120) AS borrowDate, " +
                     "CONVERT(varchar(19), r.returnDate, 120) AS returnDate " +
                     "FROM dbo.BorrowRecords r " +
                     "JOIN dbo.Book b ON r.bookId = b.bookId " +
                     "WHERE r.userId = ? ORDER BY r.borrowDate DESC";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Jieyue r = new Jieyue();
                    r.setRecordId(rs.getInt("recordId"));
                    r.setBookId(rs.getInt("bookId"));
                    r.setBookName(rs.getString("bookName"));
                    r.setAuthor(rs.getString("author"));
                    r.setBookType(rs.getString("bookType"));
                    r.setBorrowDate(rs.getString("borrowDate"));
                    r.setReturnDate(rs.getString("returnDate"));
                    list.add(r);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void add(int userId, int bookId) {
        String sql = "INSERT INTO dbo.BorrowRecords(userId, bookId, borrowDate) " +
                     "VALUES(?, ?, GETDATE())";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countByUser(int userId) {
        String sql = "SELECT COUNT(*) FROM dbo.BorrowRecords WHERE userId = ?";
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