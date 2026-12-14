package mypack;

/**
 * Un joueur. Sa main est le tas de cartes dont il hérite.
 */
public class Joueur extends TasDeCartes {

    private final boolean isAI;
    private int nbTactiquesJouees;
    private final int numero;
    private boolean playedJoker;

    /**
     * Construit un joueur avec une main vide.
     *
     * @param numero 1 ou 2
     * @param isAI   true pour un joueur contrôlé par la machine (pas encore géré)
     * @throws IllegalArgumentException si le numéro est invalide
     */
    public Joueur(int numero, boolean isAI) {
        if (numero != 1 && numero != 2) {
            throw new IllegalArgumentException("Numéro de joueur invalide : " + numero);
        }
        this.numero = numero;
        this.isAI = isAI;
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
     * @return true pour une IA
     */
    public boolean getIsAI() {
        return isAI;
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
