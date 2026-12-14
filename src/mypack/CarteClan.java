package mypack;

import java.util.Comparator;
import java.util.Objects;

/**
 * Carte Clan : une couleur et une valeur de 1 à 9.
 * Classe mère de {@link TroupeElite}.
 */
public class CarteClan extends Carte {

    public static final Comparator<CarteClan> PAR_VALEUR = Comparator.comparingInt(c -> c.valeur);

    protected Couleur couleur;
    protected int valeur;

    /**
     * Construit une carte Clan.
     *
     * @param id      identifiant unique
     * @param couleur couleur de la carte (NEUTRE pour une troupe d'élite non résolue)
     * @param valeur  valeur entre 0 et 9 (0 pour une troupe d'élite non résolue)
     * @throws NullPointerException     si la couleur est null
     * @throws IllegalArgumentException si la valeur est hors limites
     */
    public CarteClan(int id, Couleur couleur, int valeur) {
        super(id);
        this.couleur = Objects.requireNonNull(couleur, "La couleur d'une carte Clan est obligatoire");
        if (valeur < 0 || valeur > 9) {
            throw new IllegalArgumentException("Valeur de carte invalide : " + valeur);
        }
        this.valeur = valeur;
    }

    /**
     * Couleur de la carte.
     * Pas de setter ici : seule une troupe d'élite peut changer de couleur.
     *
     * @return la couleur
     */
    @Override
    public Couleur getCouleur() {
        return couleur;
    }

    /**
     * Valeur de la carte.
     *
     * @return la valeur
     */
    @Override
    public int getValeur() {
        return valeur;
    }

    /**
     * Une carte Clan peut être jouée s'il reste une borne libre et non pleine
     * du côté du joueur.
     *
     * @param partie partie en cours
     * @param joueur joueur qui possède la carte
     * @return true si au moins une borne est disponible
     */
    @Override
    public boolean aUnCoupPossible(Partie partie, Joueur joueur) {
        return partie.existeBorneOuverte(joueur);
    }

    /**
     * Vérifie que la borne visée existe, n'est pas revendiquée et a encore
     * de la place du côté du joueur.
     *
     * @param cmd commande à vérifier
     * @return true si la carte peut être posée
     */
    @Override
    public Boolean estJouable(Commande cmd) {
        Borne destination = cmd.getBorneDest();
        return destination != null && destination.estOuverte(cmd.getNumeroJoueur());
    }

    /**
     * Les cartes Clan ne comptent pas dans la limite des Tactiques.
     *
     * @return false
     */
    @Override
    public Boolean estTactique() {
        return false;
    }

    /**
     * Pose la carte sur la borne choisie puis la retire de la main.
     *
     * @param vue    non utilisée
     * @param cmd    commande validée
     * @param partie partie en cours
     */
    @Override
    public void executer(Vue vue, Commande cmd, Partie partie) {
        cmd.getBorneDest().addCarte(cmd.getNumeroJoueur(), cmd.getCarte());
        cmd.getJoueur().removeFromDeck(cmd.getCarte());
    }

    /**
     * Demande sur quelle borne poser la carte.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return une cible ne contenant que la borne de destination
     */
    @Override
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        return new Cible(null, partie.demanderBorneOuverte(vue, joueur), null);
    }

    /**
     * Une carte Clan n'impose aucune règle à une borne.
     *
     * @param borne borne concernée
     * @return jamais de valeur
     * @throws UnsupportedOperationException toujours
     */
    @Override
    public int revendiquer(Borne borne) {
        throw new UnsupportedOperationException("Une carte Clan ne peut pas servir de règle spéciale : " + this);
    }

    /**
     * Exemple d'affichage : "Rouge 7".
     *
     * @return couleur puis valeur
     */
    @Override
    public String toString() {
        return couleur + " " + valeur;
    }
}
