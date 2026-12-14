package mypack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Un paquet de cartes : pioche, défausse ou, via {@link Joueur}, main d'un joueur.
 * Le haut du tas est la fin de la liste.
 */
public class TasDeCartes {

    protected List<Carte> cartes;

    /**
     * Construit un tas vide.
     */
    public TasDeCartes() {
        this.cartes = new ArrayList<>();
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
}
