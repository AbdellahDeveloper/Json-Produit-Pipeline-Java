package exercice_2.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import exercice_2.db.DBConnection;
import exercice_2.models.Produit;

public class ProduitDao {
	public void insert(Produit produit) throws SQLException {
		Connection con = DBConnection.getInstance().getConnection();
		if (con == null)
			throw new SQLException("Connection to database failed!");
		String sql = "INSERT INTO Produits(Nom, Prix, Description) VALUES (?, ?, ?)";
		try (PreparedStatement stmt = con.prepareStatement(sql)) {
			stmt.setString(1, produit.getNom());
			stmt.setDouble(2, produit.getPrix());
			stmt.setString(3, produit.getDescription());
			stmt.executeUpdate();
		}
	}

	public List<Produit> getAll() throws SQLException {
		List<Produit> produits = new ArrayList<Produit>();
		Connection con = DBConnection.getInstance().getConnection();
		if (con == null)
			return produits;
		String querySQL = "SELECT * FROM Produits";
		try (Statement stmt = con.createStatement(); ResultSet resultSet = stmt.executeQuery(querySQL)) {
			while (resultSet.next()) {
				produits.add(new Produit(
						resultSet.getInt("id"),
						resultSet.getString("Nom"),
						resultSet.getDouble("Prix"),
						resultSet.getString("Description")));
			}
		}
		return produits;
	}
}
