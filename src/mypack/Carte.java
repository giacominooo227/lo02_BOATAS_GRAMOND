package mypack;
public abstract class Carte {
	protected int id;
	protected Vue interfaceVue;

	protected Carte(int id, Vue interfaceVue) {
		this.id = id;
		this.interfaceVue = interfaceVue;
	}

	//L'id ne doit pas changer => pas de setter
	public int getId() {
		return id;
	}

	//Méthodes abstraites redéfinies pas les classes filles
	public abstract Boolean estTactique();
	public abstract void jouerCarte();
	public abstract Boolean estJouable();
}
