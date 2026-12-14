package mypack;

import java.util.function.IntPredicate;

/**
 * Tout ce que le jeu attend d'une interface utilisateur.
 */
public interface Vue {

    /**
     * @param question question posée
     * @return true pour oui
     */
    Boolean askForBoolean(String question);

    /**
     * @param question question posée
     * @return l'entier saisi
     */
    int askForInt(String question);

    /**
     * @param question question posée
     * @return le texte saisi
     */
    String askForString(String question);

    /**
     * @param joueur joueur qui joue
     * @return sa commande, ou null s'il quitte la partie
     */
    Commande demanderCommande(Joueur joueur);

    /**
     * @param troupeElite troupe à colorer
     * @return la couleur choisie
     */
    Couleur demanderCouleur(TroupeElite troupeElite);

    /**
     * Saisie confirmée d'un numéro qui respecte une condition.
     *
     * @param invite        question posée
     * @param libelle       nom féminin de ce qu'on choisit ("borne", "carte"...)
     * @param min           plus petit numéro accepté
     * @param max           plus grand numéro accepté
     * @param valide        condition supplémentaire
     * @param messageErreur message si la condition n'est pas respectée
     * @return le numéro confirmé
     */
    int demanderNumero(String invite, String libelle, int min, int max,
            IntPredicate valide, String messageErreur);

    /**
     * @return 1 pour la pioche Clan, 2 pour la pioche Tactique
     */
    int demanderPioche();

    /**
     * @return true si le joueur confirme qu'il quitte
     */
    Boolean demanderQuitter();

    /**
     * @param troupeElite troupe à configurer
     * @return la valeur choisie
     */
    int demanderValeur(TroupeElite troupeElite);

    /**
     * Déroule le tour complet d'un joueur.
     *
     * @param joueur numéro du joueur
     */
    void jouerRound(int joueur);

    /**
     * @param nomFichier fichier de sauvegarde
     * @return la partie chargée, ou null
     */
    Partie loadGame(String nomFichier);

    /**
     * Demande les réglages et crée la partie.
     */
    void preparerPartie();

    /**
     * Attribue les bornes complètes.
     *
     * @return true si la partie est gagnée
     */
    boolean releverRevendication();

    /**
     * @param nomFichier fichier de sauvegarde
     */
    void saveGame(String nomFichier);

    /**
     * @param message texte à afficher
     */
    void say(String message);
}

