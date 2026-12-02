package exercice_2.models;

public class Produit {
	private int id;
	private String Nom;
	private Double Prix;
	private String Description;

	public Produit() {
	}

	public Produit(int id, String nom, Double prix, String description) {
		super();
		this.id = id;
		Nom = nom;
		Prix = prix;
		Description = description;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNom() {
		return Nom;
	}

	public void setNom(String nom) {
		Nom = nom;
	}

	public Double getPrix() {
		return Prix;
	}

	public void setPrix(Double prix) {
		Prix = prix;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}
}
