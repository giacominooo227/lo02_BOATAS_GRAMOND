package mypack;

/**
 * Action d'un joueur (patron Command).
 * Les raccourcis évitent les chaînes du type getCible().getBorneDest().
 */
public interface Commande {

    /**
     * @return la borne de départ de la cible, ou null
     */
    Borne getBorneActuelle();

    /**
     * @return la borne de destination de la cible, ou null
     */
    Borne getBorneDest();

    /**
     * @return la carte jouée
     */
    Carte getCarte();

    /**
     * @return la carte visée par la carte jouée, ou null
     */
    Carte getCarteVisee();

    /**
     * @return la cible complète
     */
    Cible getCible();

    /**
     * Description du coup en une ligne, par exemple "Rouge 7 vers la borne 3".
     * À appeler avant l'exécution : après, les cartes ont changé de place.
     *
     * @return le texte du coup
     */
    String getDescription();

    /**
     * @return le joueur qui joue
     */
    Joueur getJoueur();

    /**
     * @return le numéro (1 ou 2) du joueur qui joue
     */
    int getNumeroJoueur();

    /**
     * Vérifie que la commande respecte les règles.
     *
     * @param partie partie en cours
     * @return true si elle peut être exécutée
     */
    Boolean estValide(Partie partie);

    /**
     * Exécute la commande. Elle doit avoir été validée.
     *
     * @param vue    interface pour les effets qui posent des questions
     * @param partie partie en cours
     */
    void executer(Vue vue, Partie partie);
}
