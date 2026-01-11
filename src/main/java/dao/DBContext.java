package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBContext {
	private static final String SERVER = "TINHTHANH";
	private static final String DATABASE = "qlsv";
	private static final String USER = "java2025";
	private static final String PASSWORD = "123";

	private static final String URL = "jdbc:sqlserver://" + SERVER + ";" +
			"databaseName=" + DATABASE + ";" +
			"encrypt=false;trustServerCertificate=true;";

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}

}
