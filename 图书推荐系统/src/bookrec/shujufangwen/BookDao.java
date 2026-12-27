package bookrec.shujufangwen;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import bookrec.db.DBUtil;
import bookrec.shitilei.Book;

public class BookDao {

    public List<Book> findAll() {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT bookId, bookName, author, bookType, introduction " +
                     "FROM dbo.Book ORDER BY bookId";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Book> findByBookTypes(Collection<String> bookTypes) {
        List<Book> list = new ArrayList<>();
        if (bookTypes == null || bookTypes.isEmpty()) return list;

        StringBuilder sb = new StringBuilder(
                "SELECT bookId, bookName, author, bookType, introduction " +
                "FROM dbo.Book WHERE bookType IN (");
        for (int i = 0; i < bookTypes.size(); i++) sb.append(i == 0 ? "?" : ",?");
        sb.append(")");

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sb.toString())) {
            int i = 1;
            for (String type : bookTypes) ps.setString(i++, type);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Book findById(int bookId) {
        String sql = "SELECT bookId, bookName, author, bookType, introduction " +
                     "FROM dbo.Book WHERE bookId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /**
     * 图书搜索（书号ISBN / 书名 / 作者，精确或模糊）
     */
    public List<Book> search(String searchType, String keyword, boolean exactMatch) {
        List<Book> list = new ArrayList<>();
        if (keyword == null) keyword = "";
        keyword = keyword.trim();

        StringBuilder sql = new StringBuilder(
                "SELECT bookId, bookName, author, bookType, introduction " +
                "FROM dbo.Book WHERE ");
        String operator = exactMatch ? " = ? " : " LIKE ? ";
        String param = exactMatch ? keyword : "%" + keyword + "%";

        if ("ISBN".equalsIgnoreCase(searchType)) {
            sql.append("CAST(bookId AS NVARCHAR(50))").append(operator);
        } else if ("bookName".equalsIgnoreCase(searchType) || "TITLE".equalsIgnoreCase(searchType)) {
            sql.append("bookName").append(operator);
        } else if ("AUTHOR".equalsIgnoreCase(searchType)) {
            sql.append("author").append(operator);
        } else {
            return list;
        }

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 新增图书（指定书号 bookId；兼容 bookId 为自增列的情况）
     */
    public boolean add(Book b) {
        try (Connection c = DBUtil.getConnection()) {
            boolean identity = isIdentityColumn(c);

            if (identity) {
                try (Statement st = c.createStatement()) {
                    st.execute("SET IDENTITY_INSERT dbo.Book ON");
                }
            }

            boolean ok;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO dbo.Book(bookId, bookName, author, bookType, introduction) " +
                    "VALUES(?, ?, ?, ?, ?)")) {
                ps.setInt(1, b.getBookId());
                ps.setString(2, b.getBookName());
                ps.setString(3, b.getAuthor());
                ps.setString(4, b.getBookType());
                ps.setString(5, b.getIntroduction());
                ok = ps.executeUpdate() > 0;
            } finally {
                if (identity) {
                    try (Statement st = c.createStatement()) {
                        st.execute("SET IDENTITY_INSERT dbo.Book OFF");
                    } catch (SQLException ignored) {}
                }
            }
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean isIdentityColumn(Connection c) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sys.columns c " +
                     "JOIN sys.tables t ON c.object_id = t.object_id " +
                     "WHERE t.name = 'Book' AND c.name = 'bookId' AND c.is_identity = 1";
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public boolean update(Book b) {
        String sql = "UPDATE dbo.Book SET bookName = ?, author = ?, bookType = ?, " +
                     "introduction = ? WHERE bookId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getBookName());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getBookType());
            ps.setString(4, b.getIntroduction());
            ps.setInt(5, b.getBookId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int bookId) {
        String sql = "DELETE FROM dbo.Book WHERE bookId = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Book map(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId(rs.getInt("bookId"));
        b.setBookName(rs.getString("bookName"));
        b.setAuthor(rs.getString("author"));
        b.setBookType(rs.getString("bookType"));
        b.setIntroduction(rs.getString("introduction"));
        return b;
    }
}