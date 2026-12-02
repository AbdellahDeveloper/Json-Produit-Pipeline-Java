package exercice_2.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import org.junit.Test;

import exercice_2.db.DBConnection;
import exercice_2.models.Produit;

public class ProduitDaoTest {
	@Test
	public void testInsertAndGetAll() throws Exception {
		ProduitDao dao = new ProduitDao();
		List<Produit> before = dao.getAll();
		int beforeCount = before.size();
		int maxIdBefore = 0;
		for (Produit p : before) {
			if (p.getId() > maxIdBefore) {
				maxIdBefore = p.getId();
			}
		}

		try {
			Produit testProduit = new Produit(0, "TestProduitJUnit", 125.0, "Test insertion DAO");
			dao.insert(testProduit);

			List<Produit> after = dao.getAll();
			assertEquals(beforeCount + 1, after.size());

			boolean found = false;
			for (Produit p : after) {
				if (p.getId() > maxIdBefore && "TestProduitJUnit".equals(p.getNom())) {
					assertEquals(Double.valueOf(125.0), p.getPrix());
					assertEquals("Test insertion DAO", p.getDescription());
					found = true;
				}
			}
			assertTrue(found);
		} finally {
			Connection con = DBConnection.getInstance().getConnection();
			if (con != null) {
				try (PreparedStatement stmt = con.prepareStatement("DELETE FROM Produits WHERE id > ?")) {
					stmt.setInt(1, maxIdBefore);
					stmt.executeUpdate();
				}
			}
		}
	}
}
