package mypack;
public abstract class Carte {
	protected int id;

	protected Carte(int id) {
		this.id = id;
	}

	public abstract Boolean estTactique();
	public abstract void jouerCarte();
	public abstract Boolean estJouable();
}
