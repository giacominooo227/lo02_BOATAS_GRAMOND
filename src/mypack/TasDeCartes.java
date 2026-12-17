package mypack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Un paquet de cartes : pioche, défausse ou, via {@link Joueur}, main d'un joueur.
 * Le haut du tas est la fin de la liste.
 */
@SuppressWarnings("serial") // les listes déclarées en interface sont des ArrayList/HashMap, sérialisables
public class TasDeCartes implements Serializable {

    private static final long serialVersionUID = 1L;

    protected List<Carte> cartes;

    /**
     * Construit un tas vide.
     */
    public TasDeCartes() {
        this.cartes = new ArrayList<>();
    }

    /**
     * Contenu du tas, en lecture seule, du bas vers le haut.
     * <p>
     * Attention : une IA ne doit lire que sa propre main et la défausse, jamais
     * les pioches ni la main de l'adversaire.
     *
     * @return la liste non modifiable des cartes
     */
    public List<Carte> getCartes() {
        return Collections.unmodifiableList(cartes);
    }

    /**
     * @return le nombre de cartes du tas
     */
    public int getTaille() {
        return cartes.size();
    }

    /**
     * Glisse une carte sous le tas.
     *
     * @param carte carte à ajouter
     * @throws NullPointerException si la carte est null
     */
    public void ajouterCarteBas(Carte carte) {
        cartes.add(0, Objects.requireNonNull(carte, "Impossible d'ajouter une carte null"));
    }

    /**
     * Pose une carte sur le tas.
     *
     * @param carte carte à ajouter
     * @throws NullPointerException si la carte est null
     */
    public void ajouterCarteHaut(Carte carte) {
        cartes.add(Objects.requireNonNull(carte, "Impossible d'ajouter une carte null"));
    }

    /**
     * Mélange le tas puis distribue les cartes une à une aux deux joueurs.
     *
     * @param j1       premier joueur
     * @param j2       second joueur
     * @param deckSize nombre de cartes par main
     * @throws IllegalStateException si le tas ne contient pas assez de cartes
     */
    public void distribuer(Joueur j1, Joueur j2, int deckSize) {
        if (cartes.size() < 2 * deckSize) {
            throw new IllegalStateException("Pas assez de cartes pour distribuer " + deckSize + " cartes par joueur");
        }
        melanger();
        for (int i = 0; i < deckSize; i++) {
            j1.ajouterCarteHaut(piocher());
            j2.ajouterCarteHaut(piocher());
        }
    }

    /**
     * @return true si le tas ne contient plus de carte
     */
    public boolean estVide() {
        return cartes.isEmpty();
    }

    /**
     * Remplace le contenu du tas par les cartes désignées par leurs ids.
     * Chaque carte est retirée de la réserve : une carte ne peut donc être
     * placée qu'une seule fois dans toute la partie.
     *
     * @param ids          ids des cartes, du bas vers le haut
     * @param disponibles  réserve des cartes pas encore placées (modifiée)
     * @throws IllegalArgumentException si un id est inconnu ou déjà utilisé
     */
    public void load(List<Integer> ids, Map<Integer, Carte> disponibles) {
        cartes.clear();
        for (int id : ids) {
            cartes.add(retirerDe(disponibles, id));
        }
    }

    /**
     * Mélange les cartes au hasard.
     */
    public void melanger() {
        Collections.shuffle(cartes);
    }

    /**
     * Retire la carte du dessus.
     *
     * @return la carte, ou null si le tas est vide
     */
    public Carte piocher() {
        if (cartes.isEmpty()) {
            return null;
        }
        return cartes.remove(cartes.size() - 1);
    }

    /**
     * Prend une carte dans la réserve de chargement.
     *
     * @param disponibles réserve des cartes pas encore placées (modifiée)
     * @param id          id de la carte voulue
     * @return la carte
     * @throws IllegalArgumentException si l'id est inconnu ou déjà utilisé
     */
    static Carte retirerDe(Map<Integer, Carte> disponibles, int id) {
        Carte carte = disponibles.remove(id);
        if (carte == null) {
            throw new IllegalArgumentException("Sauvegarde invalide : carte " + id + " inconnue ou placée deux fois");
        }
        return carte;
    }

    /**
     * Contenu du tas sous forme d'ids, pour la sauvegarde.
     *
     * @return les ids des cartes, du bas vers le haut
     */
    public List<Integer> save() {
        List<Integer> ids = new ArrayList<>();
        for (Carte carte : cartes) {
            ids.add(carte.getId());
        }
        return ids;
    }
}

