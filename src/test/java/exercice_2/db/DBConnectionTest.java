package exercice_2.db;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import java.sql.Connection;

import org.junit.Test;

public class DBConnectionTest {
	@Test
	public void testSingleton() {
		DBConnection first = DBConnection.getInstance();
		DBConnection second = DBConnection.getInstance();
		assertNotNull(first);
		assertSame(first, second);
	}

	@Test
	public void testGetConnectionAndClose() throws Exception {
		DBConnection db = DBConnection.getInstance();
		Connection conn = db.getConnection();
		assertNotNull(conn);
		assertFalse(conn.isClosed());

		db.close();
		Connection reopened = db.getConnection();
		assertNotNull(reopened);
		assertFalse(reopened.isClosed());
	}
}
