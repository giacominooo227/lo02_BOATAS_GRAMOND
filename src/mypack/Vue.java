package mypack;

public interface Vue {
    public Boolean demanderQuitter();
    public void preparerPartie();
    public void preparerTour(Joueur joueur);
    public Commande demanderCommande(Joueur joueur, Partie partie);
    public TypePioche demanderPioche(Joueur joueur, Partie partie);
    public Couleur demanderCouleur(TroupeElite troupeElite);
    public int demanderValeur(TroupeElite troupeElite);
    public void releverRevendication(Borne borne);
    public String askForString(String question);
    public int askForInt(String question);
    public Boolean askForBoolean(String question);
    public void say(String message);
    public void saveGame(String nomFichier);
    public Partie loadGame(String nomFichier);
}
