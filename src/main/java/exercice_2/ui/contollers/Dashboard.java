package exercice_2.ui.contollers;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import exercice_2.Main;
import exercice_2.dao.ProduitDao;
import exercice_2.models.Produit;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class Dashboard extends Application {
	@FXML
	private Label totalLabel;
	@FXML
	private Label avgLabel;
	@FXML
	private Label outputLabel;
	@FXML
	private Label errorLabel;
	@FXML
	private TableView<Produit> table;
	@FXML
	private TableColumn<Produit, Integer> idCol;
	@FXML
	private TableColumn<Produit, String> nomCol;
	@FXML
	private TableColumn<Produit, Double> prixCol;
	@FXML
	private TableColumn<Produit, String> descCol;
	@FXML
	private TextArea consoleArea;

	private final ProduitDao dao = new ProduitDao();
	private final ObservableList<Produit> data = FXCollections.observableArrayList();

	@Override
	public void start(Stage stage) throws Exception {
		Parent root = FXMLLoader.load(getClass().getResource("/exercice_2/main.fxml"));
		stage.setTitle("Dashboard Produits");
		stage.setScene(new Scene(root));
		stage.show();
	}

	@FXML
	public void initialize() {
		idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<Integer>(c.getValue().getId()));
		nomCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<String>(c.getValue().getNom()));
		prixCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<Double>(c.getValue().getPrix()));
		descCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<String>(c.getValue().getDescription()));
		table.setItems(data);
		onRefresh();
	}

	@FXML
	private void onProcessInput() {
		Main.processInput();
		onRefresh();
	}

	@FXML
	private void onRefresh() {
		try {
			List<Produit> produits = dao.getAll();
			data.setAll(produits);
			double sum = 0;
			for (Produit p : produits) {
				if (p.getPrix() != null) {
					sum += p.getPrix();
				}
			}
			double avg = produits.isEmpty() ? 0 : sum / produits.size();
			totalLabel.setText("Produits : " + produits.size());
			avgLabel.setText(String.format("Prix moyen : %.2f", avg));
			long outCount = 0;
			if (Files.exists(Paths.get("output"))) {
				try (Stream<Path> s = Files.list(Paths.get("output"))) {
					outCount = s.count();
				}
			}
			long errCount = 0;
			if (Files.exists(Paths.get("error"))) {
				try (Stream<Path> s = Files.list(Paths.get("error"))) {
					errCount = s.count();
				}
			}
			outputLabel.setText("Output : " + outCount);
			errorLabel.setText("Error : " + errCount);
			Path errorLog = Paths.get("errors.log");
			if (Files.exists(errorLog)) {
				String logs = new String(Files.readAllBytes(errorLog), StandardCharsets.UTF_8);
				consoleArea.setText(logs);
				consoleArea.positionCaret(logs.length());
			}
		} catch (Exception ex) {
			totalLabel.setText("Erreur DB : " + ex.getMessage());
			consoleArea.appendText(ex.getMessage() + System.lineSeparator());
		}
	}
}
