package mypack;

public interface Vue {
    public int demanderChoixMenu();
    public Boolean demanderQuitter();
    public void preparerTour(Joueur joueur);
    public Commande demanderCommande(Joueur joueur, Partie partie);
    public TypePioche demanderPioche(Joueur joueur, Partie partie);
    public Couleur demanderCouleur(TroupeElite troupeElite);
    public int demanderValeur(TroupeElite troupeElite);
    public void releverRevendication(Borne borne);
}
