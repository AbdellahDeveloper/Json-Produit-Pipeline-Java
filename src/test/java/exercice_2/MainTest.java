package exercice_2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.stream.Stream;

import org.junit.Test;

import exercice_2.dao.ProduitDao;
import exercice_2.db.DBConnection;
import exercice_2.models.Produit;

public class MainTest {
	@Test
	public void testProcessInputWithExamplesFolder() throws Exception {
		Path examplesDir = Paths.get("tests", "exercice_2");
		ProduitDao dao = new ProduitDao();
		List<Produit> beforeProduits = dao.getAll();
		int beforeCount = beforeProduits.size();
		int maxIdBefore = 0;
		for (Produit p : beforeProduits) {
			if (p.getId() > maxIdBefore) {
				maxIdBefore = p.getId();
			}
		}

		Path errorLog = Paths.get("errors.log");
		int logLinesBefore = Files.exists(errorLog) ? Files.readAllLines(errorLog, StandardCharsets.UTF_8).size() : 0;

		Path inputDir = Paths.get("input");
		Files.createDirectories(inputDir);
		try (Stream<Path> exampleFiles = Files.list(examplesDir)) {
			for (Path src : (Iterable<Path>) exampleFiles::iterator) {
				Files.copy(src, inputDir.resolve(src.getFileName()), StandardCopyOption.REPLACE_EXISTING);
			}
		}

		Main.processInput();

		try {
			try (Stream<Path> remaining = Files.list(inputDir)) {
				long jsonRemaining = remaining
						.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json")).count();
				assertEquals(0, jsonRemaining);
			}

			Path outputDir = Paths.get("output");
			assertTrue(Files.exists(outputDir.resolve("produits.json")));
			assertTrue(Files.exists(outputDir.resolve("produits_bureau.json")));
			assertTrue(Files.exists(outputDir.resolve("produits_reseau.json")));

			Path errorDir = Paths.get("error");
			assertTrue(Files.exists(errorDir.resolve("empty_file.json")));
			assertTrue(Files.exists(errorDir.resolve("bad_syntax.json")));
			assertTrue(Files.exists(errorDir.resolve("wrong_structure.json")));
			assertTrue(Files.exists(errorDir.resolve("missing_nom.json")));
			assertTrue(Files.exists(errorDir.resolve("missing_prix.json")));
			assertTrue(Files.exists(errorDir.resolve("invalid_prix_type.json")));
			assertTrue(Files.exists(errorDir.resolve("null_element.json")));

			List<String> logLinesAfter = Files.readAllLines(errorLog, StandardCharsets.UTF_8);
			assertEquals(logLinesBefore + 7, logLinesAfter.size());

			List<Produit> afterProduits = dao.getAll();
			assertEquals(beforeCount + 25, afterProduits.size());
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
