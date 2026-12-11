package mypack;

public class TroupeElite extends CarteClan {
    private TypeTroupe type;
    private Boolean resolue;

    public TroupeElite (int id, Vue interfaceVue, Couleur couleur, int valeur, TypeTroupe type) {
        super(id, interfaceVue, couleur, valeur);
        this.type = type;
        this.resolue = false;
    }

    public Boolean estJouable() {
        if (!resolue) {this.resoudre();}
        return true;
    }

    public void resoudre() {

    }

    public TypeTroupe getType() {
        return type;
    }
}
