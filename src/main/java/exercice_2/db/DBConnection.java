package exercice_2.db;

import java.io.Closeable;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection implements Closeable {
	private String connectionString = "jdbc:mysql://localhost:3306/base";
	private String username = "root";
	private String password = "root";
	private static DBConnection instance = null;
	private Connection conn = null;

	public static DBConnection getInstance() {
		if (instance == null) {
			instance = new DBConnection();
		}
		return instance;
	}

	private DBConnection() {
	}

	public Connection getConnection() {
		if (conn != null)
			return conn;
		try {
			Connection connection = DriverManager.getConnection(connectionString, username, password);
			conn = connection;
			return connection;
		} catch (SQLException ex) {
			ex.printStackTrace();
			return null;
		}
	}

	@Override
	public void close() throws IOException {
		if (conn != null) {
			try {
				conn.close();
				conn = null;
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
}
