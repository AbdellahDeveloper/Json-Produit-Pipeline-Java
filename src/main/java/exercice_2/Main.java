package exercice_2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import exercice_2.dao.ProduitDao;
import exercice_2.exceptions.MalformedFileException;
import exercice_2.models.Produit;
import exercice_2.models.Produits;
import exercice_2.ui.contollers.Dashboard;
import javafx.application.Application;

public class Main {
	public static void processInput() {
		Path inputDir = Paths.get("input");
		Path outputDir = Paths.get("output");
		Path errorDir = Paths.get("error");
		Path errorLog = Paths.get("errors.log");
		try {
			Files.createDirectories(inputDir);
			Files.createDirectories(outputDir);
			Files.createDirectories(errorDir);
			if (!Files.exists(errorLog)) {
				Files.createFile(errorLog);
			}
		} catch (IOException e) {
			throw new MalformedFileException("Erreur création dossiers", e);
		}

		Gson gson = new Gson();
		ProduitDao dao = new ProduitDao();
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		try (Stream<Path> files = Files.list(inputDir)) {
			files.filter(f -> Files.isRegularFile(f) && f.getFileName().toString().toLowerCase().endsWith(".json"))
					.forEach(file -> {
						try {
							String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
							if (content.trim().isEmpty()) {
								throw new MalformedFileException("Fichier vide : " + file.getFileName());
							}
							Produits data;
							try {
								data = gson.fromJson(content, Produits.class);
							} catch (JsonParseException | NumberFormatException e) {
								throw new MalformedFileException("JSON mal formé : " + file.getFileName(), e);
							}
							List<Produit> produits = data != null ? data.getProduits() : null;
							if (produits == null) {
								throw new MalformedFileException("Liste nulle : " + file.getFileName());
							}
							for (Produit p : produits) {
								if (p == null || p.getNom() == null || p.getNom().trim().isEmpty()
										|| p.getPrix() == null) {
									throw new MalformedFileException("Produit invalide dans : " + file.getFileName());
								}
							}
							for (Produit p : produits) {
								dao.insert(p);
							}
							Files.move(file, outputDir.resolve(file.getFileName()),
									StandardCopyOption.REPLACE_EXISTING);
						} catch (Exception e) {
							String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
							String logLine = LocalDateTime.now().format(fmt) + " - " + msg;
							System.err.println(logLine);
							try {
								Files.write(errorLog, (logLine + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
										StandardOpenOption.CREATE, StandardOpenOption.APPEND);
								Files.move(file, errorDir.resolve(file.getFileName()),
										StandardCopyOption.REPLACE_EXISTING);
							} catch (IOException ignored) {
							}
						}
					});
		} catch (IOException e) {
			throw new MalformedFileException("Erreur lecture dossier input", e);
		}
	}

	public static void main(String[] args) {
		processInput();
		Application.launch(Dashboard.class, args);
	}
}
