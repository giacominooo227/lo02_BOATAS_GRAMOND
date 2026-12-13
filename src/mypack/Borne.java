package mypack;

import java.util.*;

public class Borne{
    private int idBorne;
    private List<Carte> cartesJ1;
    private List<Carte> cartesJ2;
    private Carte regleSpeciale;
    private Joueur proprietaire;
    private int maxSideCapacity;

    public Borne(int idBorne) {
        this.idBorne = idBorne;
        this.cartesJ1 = new ArrayList<>();
        this.cartesJ2 = new ArrayList<>();
        this.regleSpeciale = null;
        this.proprietaire = null;
        this.maxSideCapacity = 3;
    }

    public void addCarte(Carte carte, int joueur) {
        if (joueur == 1) {
            cartesJ1.add(carte);
        } else if (joueur == 2) {
            cartesJ2.add(carte);
        }
    }

    public void removeCarte(Carte carte, int joueur) {
        if (joueur == 1) {
            cartesJ1.remove(carte);
        } else if (joueur == 2) {
            cartesJ2.remove(carte);
        }
    }

    public List<Carte> getCartes(int joueur) {
        if (joueur == 1) {
            return cartesJ1;
        } else if (joueur == 2) {
            return cartesJ2;
        }
        return null;
    }

    public void setRegleSpeciale(Carte regleSpeciale) {
        this.regleSpeciale = regleSpeciale;
    }

    public Carte getRegleSpeciale() {
        return regleSpeciale;
    }

    public boolean isOwned() {
        return proprietaire != null;
    }

    public boolean isEmpty(Joueur joueur) {
        if (joueur.getNumero() == 1) {
            return cartesJ1.size() == 0;
        } else {
            return cartesJ2.size() == 0;
        }
    }

    public Joueur getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Joueur proprietaire) {
        this.proprietaire = proprietaire;
    }

    public int getIdBorne() {
        return idBorne;
    }

    public int getMaxSideCapacity() {
        return maxSideCapacity;
    }

    public void setMaxSideCapacity(int maxSideCapacity) {
        this.maxSideCapacity = maxSideCapacity;
    }

    public boolean isFull(int joueur) {
        if (joueur == 1) {
            return cartesJ1.size() >= maxSideCapacity;
        } else if (joueur == 2) {
            return cartesJ2.size() >= maxSideCapacity;
        }
        return false;
    }

    public int getSideSize(Joueur joueur) {
        int size = 0;
        switch (joueur.getNumero()) {
            case 1: size = cartesJ1.size();
            case 2: size = cartesJ2.size();
        }
        return size;
    }

    public int revendiquer() {
        if (regleSpeciale != null) {
            
        }
        else {
            //algo de revendication standard
        }
        return 0;
    }

    public Carte getCardBySideAndID(Joueur joueur,int id) {
        switch (joueur.getNumero()) {
            case 1: return cartesJ1.get(id - 1);
            case 2: return cartesJ2.get(id - 1);
            default: return null;
        }
    }
}