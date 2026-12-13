package mypack;

import java.util.*;

public class TasDeCartes{
    private List<Carte> cartes;

    public TasDeCartes() {
        this.cartes = new ArrayList<Carte>();
    }

    public void melanger() {
        Collections.shuffle(cartes);
    }

    public Carte piocher() {
        if (cartes.isEmpty()) {
            return null; // or throw an exception
        }
        return cartes.remove(cartes.size() - 1);
    }

    public void ajouterCarte(Carte carte) {
        cartes.add(carte);
    }
}