package mypack;

import java.util.List;
import java.util.Objects;

/**
 * Carte de ruse (Chasseur de primes, Stratège, Banshee, Traître) : effet immédiat,
 * puis défausse.
 */
public class CarteTactique extends Carte {

    private static final long serialVersionUID = 1L;

    private final EffetTactique effet;

    /**
     * Construit une carte de ruse.
     *
     * @param id    identifiant unique
     * @param effet effet de la ruse
     * @throws NullPointerException si l'effet est null
     */
    public CarteTactique(int id, EffetTactique effet) {
        super(id);
        this.effet = Objects.requireNonNull(effet, "L'effet d'une ruse est obligatoire");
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
     * Effet de la ruse.
     *
     * @return l'effet
     */
    public EffetTactique getEffet() {
        return effet;
    }

    /**
     * @return le nom de la ruse, sans son explication
     */
    @Override
    public String getNomCourt() {
        return effet.toString();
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
     * Délègue la vérification à l'effet.
     *
     * @param cmd commande à vérifier
     * @return true si le coup est légal
     */
    @Override
    public Boolean estJouable(Commande cmd) {
        return effet.estJouable(cmd);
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
     * Applique l'effet puis retire la ruse de la main.
     *
     * @param vue    interface (le Chasseur de primes pose des questions)
     * @param cmd    commande validée
     * @param partie partie en cours
     */
    @Override
    public void executer(Vue vue, Commande cmd, Partie partie) {
        effet.executer(vue, cmd, partie);
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    /**
     * Délègue à l'effet, qui connaît ses propres cibles.
     *
     * @param partie partie en cours
     * @param joueur joueur qui jouerait la ruse
     * @return la liste des cibles légales
     */
    @Override
    public List<Cible> genererCibles(Partie partie, Joueur joueur) {
        return effet.genererCibles(partie, joueur);
    }

    /**
     * Demande les cibles nécessaires à l'effet.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return la cible choisie
     */
    @Override
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        return effet.instructionsSupplementaires(vue, partie, joueur);
    }

    /**
     * Le Chasseur de primes remplace la pioche de fin de tour.
     *
     * @return true uniquement pour le Chasseur de primes
     */
    @Override
    public boolean remplaceLaPioche() {
        return effet == EffetTactique.CHASSEUR_DE_PRIMES;
    }

    /**
     * Une ruse n'impose aucune règle à une borne.
     *
     * @param borne borne concernée
     * @return jamais de valeur
     * @throws UnsupportedOperationException toujours
     */
    @Override
    public int revendiquer(Borne borne) {
        throw new UnsupportedOperationException("Une ruse ne peut pas servir de règle spéciale : " + this);
    }

    /**
     * Nom et effet de la ruse.
     *
     * @return la description de la carte
     */
    @Override
    public String toString() {
        return effet + " : " + effet.getEffetToString();
    }
}
