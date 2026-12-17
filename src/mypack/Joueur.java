package mypack;

/**
 * Un joueur, humain ou IA. Sa main est le tas de cartes dont il hérite.
 */
public class Joueur extends TasDeCartes {

    private static final long serialVersionUID = 1L;

    private int nbTactiquesJouees;
    private final int numero;
    private boolean playedJoker;
    private final TypeAI typeAI;

    /**
     * Construit un joueur avec une main vide.
     *
     * @param numero 1 ou 2
     * @param typeAI type d'IA qui joue à sa place, ou null pour un humain
     * @throws IllegalArgumentException si le numéro est invalide
     */
    public Joueur(int numero, TypeAI typeAI) {
        if (numero != 1 && numero != 2) {
            throw new IllegalArgumentException("Numéro de joueur invalide : " + numero);
        }
        this.numero = numero;
        this.typeAI = typeAI;
        this.nbTactiquesJouees = 0;
        this.playedJoker = false;
    }

    /**
     * Carte de la main, numérotée à partir de 1 comme à l'écran.
     *
     * @param numeroCarte position dans la main
     * @return la carte (elle reste dans la main)
     * @throws IllegalArgumentException si la position n'existe pas
     */
    public Carte getCarte(int numeroCarte) {
        if (numeroCarte < 1 || numeroCarte > cartes.size()) {
            throw new IllegalArgumentException("Pas de carte n°" + numeroCarte + " dans la main du " + this);
        }
        return cartes.get(numeroCarte - 1);
    }

    /**
     * @return la main, une carte numérotée par ligne
     */
    public String getDeckToString() {
        String result = "Main du joueur " + numero + " :";
        for (int i = 0; i < cartes.size(); i++) {
            result += "\n  (" + (i + 1) + ") " + cartes.get(i);
        }
        return result;
    }

    /**
     * Qui joue ce joueur : "humain" ou "IA Aléatoire", "IA Maître (expérimental)".
     *
     * @return un texte court
     */
    public String getDescription() {
        return typeAI == null ? "humain" : "IA " + typeAI.getLibelle();
    }

    /**
     * @return true pour une IA
     */
    public boolean getIsAI() {
        return typeAI != null;
    }

    /**
     * @return le nombre de cartes Tactiques jouées depuis le début
     */
    public int getNbTactiquesJouees() {
        return nbTactiquesJouees;
    }

    /**
     * @return 1 ou 2
     */
    public int getNumero() {
        return numero;
    }

    /**
     * @return le numéro de l'autre joueur
     */
    public int getNumeroAdversaire() {
        return 3 - numero;
    }

    /**
     * @return le type d'IA, ou null pour un humain
     */
    public TypeAI getTypeAI() {
        return typeAI;
    }

    /**
     * Note que ce joueur a utilisé son Joker.
     *
     * @throws IllegalStateException si c'était déjà le cas
     */
    public void enregistrerJoker() {
        if (playedJoker) {
            throw new IllegalStateException("Le " + this + " a déjà joué un Joker");
        }
        playedJoker = true;
    }

    /**
     * Ajoute une carte Tactique au compteur.
     */
    public void enregistrerTactique() {
        nbTactiquesJouees++;
    }

    /**
     * Demande à l'IA de ce joueur de choisir son coup. La commande renvoyée est
     * légale mais pas encore exécutée.
     *
     * @param partie partie en cours
     * @return la commande choisie
     * @throws IllegalStateException si le joueur est humain ou ne peut rien jouer
     */
    public Commande genererCommande(Partie partie) {
        if (typeAI == null) {
            throw new IllegalStateException("Le " + this + " est humain : pas de commande automatique");
        }
        return typeAI.genererCommande(partie, this);
    }

    /**
     * Rétablit les compteurs du joueur lors du chargement d'une sauvegarde.
     * (La main se charge avec {@link TasDeCartes#load(java.util.List, java.util.Map)}.)
     *
     * @param nbTactiques nombre de Tactiques déjà jouées
     * @param jokerJoue   true si le Joker a déjà été joué
     * @throws IllegalArgumentException si le nombre est négatif
     */
    public void load(int nbTactiques, boolean jokerJoue) {
        if (nbTactiques < 0) {
            throw new IllegalArgumentException("Nombre de Tactiques négatif : " + nbTactiques);
        }
        this.nbTactiquesJouees = nbTactiques;
        this.playedJoker = jokerJoue;
    }

    /**
     * @return true si le Joker a déjà été joué
     */
    public boolean playedJoker() {
        return playedJoker;
    }

    /**
     * Retire une carte précise de la main.
     *
     * @param carte carte à retirer
     * @throws IllegalStateException si elle n'est pas dans la main
     */
    public void removeFromDeck(Carte carte) {
        if (!cartes.remove(carte)) {
            throw new IllegalStateException("Carte absente de la main du " + this + " : " + carte);
        }
    }

    /**
     * @return "joueur 1" ou "joueur 2"
     */
    @Override
    public String toString() {
        return "joueur " + numero;
    }
}

