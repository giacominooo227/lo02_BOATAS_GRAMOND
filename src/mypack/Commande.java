package mypack;

public interface Commande {
    public Boolean estValide(Partie partie);
    public void executer();
    public Cible getCible();
    public Joueur getJoueur();
    public Carte getCarte();
}
