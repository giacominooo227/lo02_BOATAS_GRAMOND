package mypack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Photographie d'une borne pour la sauvegarde : uniquement des nombres, des ids
 * de cartes et des couleurs. Les cartes sont retrouvées grâce à leurs ids.
 * <p>
 * Une troupe d'élite posée garde la couleur et la valeur choisies par le
 * joueur : elles ne peuvent pas se déduire de l'id, donc elles sont stockées à
 * part, avec l'id comme clé.
 */
@SuppressWarnings("serial") // les listes déclarées en interface sont des ArrayList/HashMap, sérialisables
public class EtatBorne implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Integer> cartesJ1;
    private final List<Integer> cartesJ2;
    private final Map<Integer, Couleur> couleursElite;
    private final long dernierAjoutJ1;
    private final long dernierAjoutJ2;
    private final int idBorne;
    private final int idRegleSpeciale;
    private final int numeroProprietaire;
    private final Map<Integer, Integer> valeursElite;

    /**
     * Construit l'état d'une borne. Les listes et tables sont copiées.
     *
     * @param idBorne            numéro de la borne, de 1 à 9
     * @param cartesJ1           ids des cartes du joueur 1, dans l'ordre de pose
     * @param cartesJ2           ids des cartes du joueur 2, dans l'ordre de pose
     * @param idRegleSpeciale    id de la carte de mode de combat, ou 0 s'il n'y en a pas
     * @param numeroProprietaire 1, 2, ou 0 si la borne est libre
     * @param dernierAjoutJ1     moment de la dernière pose du joueur 1 (départage les égalités)
     * @param dernierAjoutJ2     moment de la dernière pose du joueur 2
     * @param couleursElite      couleur choisie pour chaque troupe d'élite posée
     * @param valeursElite       valeur choisie pour chaque troupe d'élite posée
     * @throws IllegalArgumentException si un numéro est invalide
     */
    public EtatBorne(int idBorne, List<Integer> cartesJ1, List<Integer> cartesJ2, int idRegleSpeciale,
            int numeroProprietaire, long dernierAjoutJ1, long dernierAjoutJ2,
            Map<Integer, Couleur> couleursElite, Map<Integer, Integer> valeursElite) {
        if (idBorne < 1 || idBorne > Partie.NB_BORNES) {
            throw new IllegalArgumentException("Numéro de borne invalide : " + idBorne);
        }
        if (numeroProprietaire < 0 || numeroProprietaire > 2) {
            throw new IllegalArgumentException("Propriétaire invalide : " + numeroProprietaire);
        }
        this.idBorne = idBorne;
        this.cartesJ1 = new ArrayList<>(Objects.requireNonNull(cartesJ1));
        this.cartesJ2 = new ArrayList<>(Objects.requireNonNull(cartesJ2));
        this.idRegleSpeciale = idRegleSpeciale;
        this.numeroProprietaire = numeroProprietaire;
        this.dernierAjoutJ1 = dernierAjoutJ1;
        this.dernierAjoutJ2 = dernierAjoutJ2;
        this.couleursElite = new HashMap<>(Objects.requireNonNull(couleursElite));
        this.valeursElite = new HashMap<>(Objects.requireNonNull(valeursElite));
    }

    /**
     * @param joueur 1 ou 2
     * @return les ids des cartes de ce côté, dans l'ordre de pose
     * @throws IllegalArgumentException pour un autre numéro
     */
    public List<Integer> getCartes(int joueur) {
        switch (joueur) {
            case 1:
                return Collections.unmodifiableList(cartesJ1);
            case 2:
                return Collections.unmodifiableList(cartesJ2);
            default:
                throw new IllegalArgumentException("Numéro de joueur invalide : " + joueur);
        }
    }

    /**
     * @param idCarte id d'une troupe d'élite posée
     * @return sa couleur, ou null si elle n'est pas enregistrée
     */
    public Couleur getCouleurElite(int idCarte) {
        return couleursElite.get(idCarte);
    }

    /**
     * @param joueur 1 ou 2
     * @return le moment de la dernière pose de ce joueur
     * @throws IllegalArgumentException pour un autre numéro
     */
    public long getDernierAjout(int joueur) {
        switch (joueur) {
            case 1:
                return dernierAjoutJ1;
            case 2:
                return dernierAjoutJ2;
            default:
                throw new IllegalArgumentException("Numéro de joueur invalide : " + joueur);
        }
    }

    /**
     * @return le numéro de la borne, de 1 à 9
     */
    public int getIdBorne() {
        return idBorne;
    }

    /**
     * @return l'id de la carte de mode de combat, ou 0 s'il n'y en a pas
     */
    public int getIdRegleSpeciale() {
        return idRegleSpeciale;
    }

    /**
     * @return 1, 2, ou 0 si la borne est libre
     */
    public int getNumeroProprietaire() {
        return numeroProprietaire;
    }

    /**
     * @param idCarte id d'une troupe d'élite posée
     * @return sa valeur, ou null si elle n'est pas enregistrée
     */
    public Integer getValeurElite(int idCarte) {
        return valeursElite.get(idCarte);
    }

    /**
     * Compare deux états champ par champ (utile pour tester la sauvegarde).
     *
     * @param autre objet à comparer
     * @return true si tous les champs sont identiques
     */
    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof EtatBorne)) {
            return false;
        }
        EtatBorne e = (EtatBorne) autre;
        return idBorne == e.idBorne && idRegleSpeciale == e.idRegleSpeciale
                && numeroProprietaire == e.numeroProprietaire
                && dernierAjoutJ1 == e.dernierAjoutJ1 && dernierAjoutJ2 == e.dernierAjoutJ2
                && cartesJ1.equals(e.cartesJ1) && cartesJ2.equals(e.cartesJ2)
                && couleursElite.equals(e.couleursElite) && valeursElite.equals(e.valeursElite);
    }

    /**
     * @return un code cohérent avec {@link #equals(Object)}
     */
    @Override
    public int hashCode() {
        return Objects.hash(idBorne, idRegleSpeciale, numeroProprietaire, dernierAjoutJ1, dernierAjoutJ2,
                cartesJ1, cartesJ2, couleursElite, valeursElite);
    }

    /**
     * @return un résumé lisible, pratique pour déboguer
     */
    @Override
    public String toString() {
        return "EtatBorne[" + idBorne + " J1=" + cartesJ1 + " J2=" + cartesJ2 + " règle=" + idRegleSpeciale
                + " propriétaire=" + numeroProprietaire + "]";
    }
}
