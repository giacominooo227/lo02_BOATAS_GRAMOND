package mypack;

import java.io.Serializable;
import java.util.List;

/**
 * Classe mère de toutes les cartes de Schotten Totten : Clan, Troupe d'élite,
 * mode de combat (CarteCDB) et ruse (CarteTactique).
 */
public abstract class Carte implements Serializable {

    private static final long serialVersionUID = 1L;

    protected final int id;

    /**
     * Construit une carte à partir de son identifiant.
     * <p>
     * Les identifiants 1 à 54 sont les cartes Clan, 55 à 64 les cartes Tactiques.
     * L'identifiant ne change jamais, il n'y a donc pas de setter.
     *
     * @param id identifiant unique, entre 1 et 64
     * @throws IllegalArgumentException si l'identifiant est hors limites
     */
    protected Carte(int id) {
        if (id < 1 || id > 66) {
            throw new IllegalArgumentException("Id de carte invalide : " + id + " (attendu : 1 à 64)");
        }
        this.id = id;
    }

    /**
     * Couleur de la carte.
     *
     * @return la couleur, ou null pour les cartes qui ne se posent pas sur un côté de borne
     */
    public abstract Couleur getCouleur();

    /**
     * Identifiant de la carte.
     *
     * @return un entier entre 1 et 64
     */
    public int getId() {
        return id;
    }

    /**
     * Nom court de la carte, utilisé pour décrire un coup en une ligne
     * (par exemple le coup d'une IA).
     *
     * @return un nom sans la description de l'effet
     */
    public abstract String getNomCourt();

    /**
     * Valeur de la carte.
     *
     * @return la valeur, ou 0 pour les cartes sans valeur
     */
    public abstract int getValeur();

    /**
     * Indique s'il existe au moins une façon légale de jouer cette carte maintenant.
     * <p>
     * Défini à partir de {@link #genererCibles(Partie, Joueur)}, ce qui garantit
     * que les deux méthodes ne se contredisent jamais. Sert à refuser le choix
     * d'une carte injouable (sinon la saisie des cibles tournerait en boucle) et
     * à détecter le blocage d'un joueur. La limite de cartes Tactiques n'est pas
     * vérifiée ici mais dans {@link Partie#peutJouer(Carte, Joueur)}.
     *
     * @param partie partie en cours
     * @param joueur joueur qui possède la carte
     * @return true si au moins un coup est possible
     */
    public boolean aUnCoupPossible(Partie partie, Joueur joueur) {
        return !genererCibles(partie, joueur).isEmpty();
    }

    /**
     * Vérifie que la commande précise (carte et cibles choisies) est légale.
     *
     * @param cmd commande à vérifier
     * @return true si le coup respecte les règles
     */
    public abstract Boolean estJouable(Commande cmd);

    /**
     * Indique si la carte compte dans la limite des cartes Tactiques.
     *
     * @return true pour les troupes d'élite, modes de combat et ruses
     */
    public abstract Boolean estTactique();

    /**
     * Applique l'effet de la carte sur la partie et la retire de la main du joueur.
     * La commande doit avoir été validée au préalable.
     *
     * @param vue    interface utilisée par les effets qui posent des questions
     * @param cmd    commande contenant le joueur, la carte et les cibles
     * @param partie partie en cours
     */
    public abstract void executer(Vue vue, Commande cmd, Partie partie);

    /**
     * Liste toutes les cibles légales de cette carte, sans poser de question.
     * C'est l'équivalent, pour une IA, de {@link #instructionsSupplementaires}.
     * Pour une troupe d'élite, la couleur et la valeur ne font pas partie de la
     * cible : l'appelant les choisit ensuite.
     *
     * @param partie partie en cours
     * @param joueur joueur qui jouerait la carte
     * @return la liste des cibles possibles, vide si la carte est injouable
     */
    public abstract List<Cible> genererCibles(Partie partie, Joueur joueur);

    /**
     * Demande au joueur les informations nécessaires pour jouer la carte
     * (borne visée, carte visée, couleur, valeur...).
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue la carte
     * @return la cible construite à partir des réponses
     */
    public abstract Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur);

    /**
     * Indique si jouer cette carte dispense de piocher en fin de tour.
     * Seul le Chasseur de primes le fait, puisqu'il fait déjà piocher.
     *
     * @return false par défaut
     */
    public boolean remplaceLaPioche() {
        return false;
    }

    /**
     * Désigne le vainqueur d'une borne quand cette carte y impose sa règle.
     * Seules les cartes de mode de combat le font.
     *
     * @param borne borne à départager
     * @return le numéro du joueur vainqueur (1 ou 2)
     */
    public abstract int revendiquer(Borne borne);

    /**
     * Texte affiché au joueur pour désigner la carte.
     *
     * @return une description courte de la carte
     */
    @Override
    public abstract String toString();
}
