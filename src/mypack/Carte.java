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
	public abstract void jouerCarte();
	public abstract Boolean estJouable();
	public abstract String toString();
}
