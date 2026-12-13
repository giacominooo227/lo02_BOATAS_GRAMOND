package mypack;

import java.util.*;

public class TasDeCartes{
    protected List<Carte> cartes;

    public TasDeCartes() {
        this.cartes = new ArrayList<Carte>();
    }

    public void melanger() {
        Collections.shuffle(cartes);
    }

    public Carte piocher() {
        if (cartes.isEmpty()) {
            return null;
        }
        return cartes.remove(cartes.size() - 1);
    }

    public void ajouterCarteHaut(Carte carte) {
        cartes.add(carte);
    }

    public void ajouterCarteBas(Carte carte) {
        if (carte != null) {
            cartes.add(0, carte);
        }
    }

    public void distribuer(Joueur J1, Joueur J2, int deckSize) {
        this.melanger();
        for (int i=0;i<6;i++) {
            J1.ajouterCarteHaut(this.piocher());
            J2.ajouterCarteHaut(this.piocher());
        }
    }
}