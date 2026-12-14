package mypack;
public abstract class Carte {
	protected int id;

	protected Carte(int id) {
		this.id = id;
	}

	//L'id ne doit pas changer => pas de setter
	public int getId() {
		return id;
	}

	//Méthodes abstraites redéfinies pas les classes filles
	public abstract Boolean estTactique();
	public abstract Boolean estJouable(Commande cmd);
	public abstract String toString(); 
	public abstract Couleur getCouleur();
	public abstract int getValeur();
	public abstract Cible instructionsSupplementaires(Vue vue,Partie partie,Joueur joueur);
	public abstract void executer(Vue vue,Commande cmd, Partie partie);
	public abstract int revendiquer(Borne borne);
}
