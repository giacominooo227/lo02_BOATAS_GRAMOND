package mypack;

public interface Commande {
    public Boolean estValide(Partie partie);
    public void executer(Vue vue,Partie partie);
    public Cible getCible();
    public Joueur getJoueur();
    public Carte getCarte();
}
