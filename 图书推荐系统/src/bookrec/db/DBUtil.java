package bookrec.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    // 适配Windows身份验证的连接URL
	private static final String URL = 
		    "jdbc:sqlserver://localhost:1433;databaseName=books;encrypt=false;trustServerCertificate=true;integratedSecurity=true";

    static {
        try {
            // 手动加载SQL Server驱动，避免低版本JDK出现自动加载失效问题
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("数据库驱动加载失败，请检查mssql-jdbc依赖是否导入", e);
        }
    }

    // 获取数据库连接方法
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // 测试连接主方法
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Windows身份验证连接SQL Server成功！");
        } catch (SQLException e) {
            System.err.println("❌ 连接失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}