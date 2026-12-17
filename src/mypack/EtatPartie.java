package mypack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Photographie d'une partie de Schotten Totten pour la sauvegarde : un simple
 * conteneur de données (token) composé de nombres, de listes d'ids de cartes et
 * de neuf {@link EtatBorne}. Aucune carte n'y figure en entier : la partie les
 * recrée par leur id.
 * <p>
 * Les listes d'ids sont dans l'ordre exact (bas vers haut pour les tas), car
 * l'ordre des pioches et des côtés de borne compte.
 */
@SuppressWarnings("serial") // les listes déclarées en interface sont des ArrayList/HashMap, sérialisables
public class EtatPartie implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<EtatBorne> bornes;
    private final List<Integer> defausse;
    private final boolean[] jokersJoues;
    private final List<List<Integer>> mains;
    private final int modeDeJeu;
    private final int[] nbTactiquesJouees;
    private final int numeroJoueurCourant;
    private final int numeroTour;
    private final List<Integer> piocheClan;
    private final List<Integer> piocheTactique;
    private final TypeAI[] typesIA;

    /**
     * Construit l'état d'une partie. Tout est copié : l'état ne change plus ensuite.
     *
     * @param modeDeJeu           1 (standard) ou 2 (Tactique)
     * @param numeroTour          nombre de coups déjà joués
     * @param numeroJoueurCourant joueur dont c'est le tour (1 ou 2)
     * @param typesIA             type d'IA de chaque joueur (null pour un humain), tableau de 2
     * @param mains               ids de la main de chaque joueur, liste de 2
     * @param nbTactiquesJouees   Tactiques jouées par chaque joueur, tableau de 2
     * @param jokersJoues         true si le joueur a déjà joué son Joker, tableau de 2
     * @param piocheClan          ids de la pioche Clan
     * @param piocheTactique      ids de la pioche Tactique
     * @param defausse            ids de la défausse
     * @param bornes              les neuf bornes, dans l'ordre
     * @throws IllegalArgumentException si une donnée est incohérente
     */
    public EtatPartie(int modeDeJeu, int numeroTour, int numeroJoueurCourant, TypeAI[] typesIA,
            List<List<Integer>> mains, int[] nbTactiquesJouees, boolean[] jokersJoues,
            List<Integer> piocheClan, List<Integer> piocheTactique, List<Integer> defausse,
            List<EtatBorne> bornes) {
        if (modeDeJeu != Partie.MODE_STANDARD && modeDeJeu != Partie.MODE_TACTIQUE) {
            throw new IllegalArgumentException("Mode de jeu invalide : " + modeDeJeu);
        }
        if (numeroJoueurCourant != 1 && numeroJoueurCourant != 2) {
            throw new IllegalArgumentException("Joueur courant invalide : " + numeroJoueurCourant);
        }
        if (numeroTour < 0) {
            throw new IllegalArgumentException("Numéro de tour négatif : " + numeroTour);
        }
        if (typesIA.length != 2 || mains.size() != 2 || nbTactiquesJouees.length != 2 || jokersJoues.length != 2) {
            throw new IllegalArgumentException("Il faut des données pour exactement 2 joueurs");
        }
        if (bornes.size() != Partie.NB_BORNES) {
            throw new IllegalArgumentException("Il faut exactement " + Partie.NB_BORNES + " bornes");
        }
        this.modeDeJeu = modeDeJeu;
        this.numeroTour = numeroTour;
        this.numeroJoueurCourant = numeroJoueurCourant;
        this.typesIA = typesIA.clone();
        this.mains = new ArrayList<>();
        for (List<Integer> main : mains) {
            this.mains.add(new ArrayList<>(main));
        }
        this.nbTactiquesJouees = nbTactiquesJouees.clone();
        this.jokersJoues = jokersJoues.clone();
        this.piocheClan = new ArrayList<>(Objects.requireNonNull(piocheClan));
        this.piocheTactique = new ArrayList<>(Objects.requireNonNull(piocheTactique));
        this.defausse = new ArrayList<>(Objects.requireNonNull(defausse));
        this.bornes = new ArrayList<>(bornes);
    }

    /**
     * @param id numéro de borne, de 1 à 9
     * @return l'état de cette borne
     * @throws IllegalArgumentException si le numéro est hors limites
     */
    public EtatBorne getBorne(int id) {
        if (id < 1 || id > Partie.NB_BORNES) {
            throw new IllegalArgumentException("Numéro de borne invalide : " + id);
        }
        return bornes.get(id - 1);
    }

    /**
     * @return les ids de la défausse, du bas vers le haut
     */
    public List<Integer> getDefausse() {
        return Collections.unmodifiableList(defausse);
    }

    /**
     * @param joueur 1 ou 2
     * @return true si ce joueur a déjà joué son Joker
     */
    public boolean getJokerJoue(int joueur) {
        return jokersJoues[indexDe(joueur)];
    }

    /**
     * @param joueur 1 ou 2
     * @return les ids de la main de ce joueur
     */
    public List<Integer> getMain(int joueur) {
        return Collections.unmodifiableList(mains.get(indexDe(joueur)));
    }

    /**
     * @return 1 (standard) ou 2 (Tactique)
     */
    public int getModeDeJeu() {
        return modeDeJeu;
    }

    /**
     * @param joueur 1 ou 2
     * @return le nombre de Tactiques jouées par ce joueur
     */
    public int getNbTactiquesJouees(int joueur) {
        return nbTactiquesJouees[indexDe(joueur)];
    }

    /**
     * @return le joueur dont c'est le tour
     */
    public int getNumeroJoueurCourant() {
        return numeroJoueurCourant;
    }

    /**
     * @return le nombre de coups déjà joués
     */
    public int getNumeroTour() {
        return numeroTour;
    }

    /**
     * @return les ids de la pioche Clan, du bas vers le haut
     */
    public List<Integer> getPiocheClan() {
        return Collections.unmodifiableList(piocheClan);
    }

    /**
     * @return les ids de la pioche Tactique, du bas vers le haut
     */
    public List<Integer> getPiocheTactique() {
        return Collections.unmodifiableList(piocheTactique);
    }

    /**
     * @param joueur 1 ou 2
     * @return le type d'IA de ce joueur, ou null pour un humain
     */
    public TypeAI getTypeIA(int joueur) {
        return typesIA[indexDe(joueur)];
    }

    /**
     * Convertit un numéro de joueur (1 ou 2) en indice de tableau (0 ou 1).
     *
     * @param joueur numéro du joueur
     * @return l'indice
     * @throws IllegalArgumentException pour un autre numéro
     */
    private int indexDe(int joueur) {
        if (joueur != 1 && joueur != 2) {
            throw new IllegalArgumentException("Numéro de joueur invalide : " + joueur);
        }
        return joueur - 1;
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
        if (!(autre instanceof EtatPartie)) {
            return false;
        }
        EtatPartie e = (EtatPartie) autre;
        return modeDeJeu == e.modeDeJeu && numeroTour == e.numeroTour
                && numeroJoueurCourant == e.numeroJoueurCourant
                && Arrays.equals(typesIA, e.typesIA) && mains.equals(e.mains)
                && Arrays.equals(nbTactiquesJouees, e.nbTactiquesJouees)
                && Arrays.equals(jokersJoues, e.jokersJoues)
                && piocheClan.equals(e.piocheClan) && piocheTactique.equals(e.piocheTactique)
                && defausse.equals(e.defausse) && bornes.equals(e.bornes);
    }

    /**
     * @return un code cohérent avec {@link #equals(Object)}
     */
    @Override
    public int hashCode() {
        int code = Objects.hash(modeDeJeu, numeroTour, numeroJoueurCourant, mains, piocheClan,
                piocheTactique, defausse, bornes);
        code = 31 * code + Arrays.hashCode(typesIA);
        code = 31 * code + Arrays.hashCode(nbTactiquesJouees);
        return 31 * code + Arrays.hashCode(jokersJoues);
    }

    /**
     * @return un résumé lisible, pratique pour déboguer
     */
    @Override
    public String toString() {
        return "EtatPartie[mode=" + modeDeJeu + " tour=" + numeroTour + " joueur=" + numeroJoueurCourant + "]";
    }
}
