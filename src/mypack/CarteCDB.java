package mypack;

import java.util.List;
import java.util.Objects;

/**
 * Carte de mode de combat (Colin-Maillard, Combat de boue) : elle se pose sur une
 * borne et en modifie la règle. Une seule règle par borne.
 */
public class CarteCDB extends Carte {

    private static final long serialVersionUID = 1L;

    private final RegleSpeciale regleSpeciale;

    /**
     * Construit une carte de mode de combat.
     *
     * @param id            identifiant unique
     * @param regleSpeciale règle apportée par la carte
     * @throws NullPointerException si la règle est null
     */
    public CarteCDB(int id, RegleSpeciale regleSpeciale) {
        super(id);
        this.regleSpeciale = Objects.requireNonNull(regleSpeciale, "La règle spéciale est obligatoire");
    }

    /**
     * Cette carte n'a pas de couleur.
     *
     * @return null
     */
    @Override
    public Couleur getCouleur() {
        return null;
    }

    /**
     * @return le nom de la règle, sans son explication
     */
    @Override
    public String getNomCourt() {
        return regleSpeciale.toString();
    }

    /**
     * Règle apportée par la carte.
     *
     * @return la règle spéciale
     */
    public RegleSpeciale getRegleSpeciale() {
        return regleSpeciale;
    }

    /**
     * Cette carte n'a pas de valeur.
     *
     * @return 0
     */
    @Override
    public int getValeur() {
        return 0;
    }

    /**
     * Délègue la vérification à la règle spéciale.
     *
     * @param cmd commande à vérifier
     * @return true si la borne visée peut recevoir la règle
     */
    @Override
    public Boolean estJouable(Commande cmd) {
        return regleSpeciale.estJouable(cmd);
    }

    /**
     * Compte dans la limite des Tactiques.
     *
     * @return true
     */
    @Override
    public Boolean estTactique() {
        return true;
    }

    /**
     * Pose la règle sur la borne. L'ancienne règle, s'il y en a une, part à la
     * défausse.
     *
     * @param vue    non utilisée
     * @param cmd    commande validée
     * @param partie partie en cours
     */
    @Override
    public void executer(Vue vue, Commande cmd, Partie partie) {
        Borne borne = cmd.getBorneDest();
        Carte ancienne = borne.getRegleSpeciale();
        if (ancienne != null) {
            partie.defausser(ancienne);
        }
        borne.setRegleSpeciale(cmd.getCarte());
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    /**
     * Délègue à la règle : toute borne non revendiquée convient.
     *
     * @param partie partie en cours
     * @param joueur joueur qui jouerait la carte
     * @return une cible par borne libre
     */
    @Override
    public List<Cible> genererCibles(Partie partie, Joueur joueur) {
        return regleSpeciale.genererCibles(partie);
    }

    /**
     * Demande sur quelle borne poser la règle.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return la cible choisie
     */
    @Override
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        return regleSpeciale.instructionsSupplementaires(vue, partie, joueur);
    }

    /**
     * Départage la borne selon la règle de la carte.
     *
     * @param borne borne à départager
     * @return le numéro du joueur vainqueur
     */
    @Override
    public int revendiquer(Borne borne) {
        return regleSpeciale.revendiquer(borne);
    }

    /**
     * Nom et effet de la règle.
     *
     * @return la description de la carte
     */
    @Override
    public String toString() {
        return regleSpeciale + " : " + regleSpeciale.getRegleToString();
    }
}
