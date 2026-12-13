package mypack;

public class CarteTactique extends Carte {
    private EffetTactique effet;

    public CarteTactique(int id, EffetTactique effet) {
        super(id);
        this.effet = effet;
    }

    public String toString() {
        return "CarteTactique [id=" + id + ", nom=" + effet.toString() + ", effet=" + effet.getEffetToString() + "]";
    }

    public EffetTactique getEffet() {
        return effet;
    }

    public Boolean estJouable() {
        return true;
    }

    public Boolean estTactique() {
        return true;
    }

    public void jouerCarte() {
        // Implémentation de l'effet de la carte tactique
    }
}