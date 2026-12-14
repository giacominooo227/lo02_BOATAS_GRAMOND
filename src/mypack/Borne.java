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

    public boolean areYouThere(int joueur,Carte toLookFor) {
        boolean result = false;
        switch (joueur) {
            case 1:
                for (int i=0; i<cartesJ1.size();i++) {
                    if (toLookFor == cartesJ1.get(i)) {result = true;}
                }
            case 2:
                for (int i=0; i<cartesJ2.size();i++) {
                    if (toLookFor == cartesJ2.get(i)) {result = true;}
                }
            default:
        }
        return result;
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
            default: size = 0;
        }
        return size;
    }

    public int revendiquer() {
        if (regleSpeciale != null) {
            return this.regleSpeciale.revendiquer(this);
        }
        else {
            int scoreJ1 = this.cartesJ1.get(0).getValeur() + this.cartesJ1.get(1).getValeur() + this.cartesJ1.get(2).getValeur();
            int scoreJ2 = this.cartesJ2.get(0).getValeur() + this.cartesJ2.get(1).getValeur() + this.cartesJ2.get(2).getValeur();

            scoreJ1 += this.checkForCombination(1);
            scoreJ2 += this.checkForCombination(2);

            if (scoreJ1 > scoreJ2) {
                return 1;
            }
            else if (scoreJ1 < scoreJ2) {
                return 2;
            }
            else if (scoreJ1 == scoreJ2) {
                return -1;
            }
        }
        return 0;
    }

    public int checkForCombination(int joueur) {
    List<Carte> cartes = (joueur == 1) ? this.cartesJ1 : this.cartesJ2;

    int v1 = cartes.get(0).getValeur();
    int v2 = cartes.get(1).getValeur();
    int v3 = cartes.get(2).getValeur();

    boolean memeCouleur = this.checkForSameColor(joueur);
    boolean suite = this.checkForSuite(joueur);
    boolean memeValeur = v1 == v2 && v1 == v3;

    if (memeCouleur && suite) {
        return 400;
    }
    else if (memeValeur) {
        return 300;
    }
    else if (memeCouleur) {
        return 200;
    }
    else if (suite) {
        return 100;
    }
    return 0;
}

    public boolean checkForSameColor(int joueur) {
        switch (joueur) {
            case 1: if (this.cartesJ1.get(0).getCouleur() == this.cartesJ1.get(1).getCouleur() && this.cartesJ1.get(0).getCouleur() == this.cartesJ1.get(2).getCouleur()) {return true;}
            case 2: if (this.cartesJ2.get(0).getCouleur() == this.cartesJ2.get(1).getCouleur() && this.cartesJ2.get(0).getCouleur() == this.cartesJ2.get(2).getCouleur()) {return true;}
            default:
        }
        return false;
    }

    public boolean checkForSuite(int joueur) {
        int v1 = 0;
        int v2 = 0;
        int v3 = 0;
        List<Integer> listeDeValeurs = new ArrayList<>();
        switch (joueur) {
            case 1:
                v1 = this.cartesJ1.get(0).getValeur();
                v2 = this.cartesJ1.get(1).getValeur();
                v3 = this.cartesJ1.get(2).getValeur();
                listeDeValeurs.add(v1);
                listeDeValeurs.add(v2);
                listeDeValeurs.add(v3);
                listeDeValeurs.sort(Comparator.naturalOrder());
                v1 = listeDeValeurs.get(0);
                v2 = listeDeValeurs.get(1);
                v3 = listeDeValeurs.get(2);
                if (v1 == v2-1 && v1 == v3-2) {return true;}
                break;
            case 2: 
                v1 = this.cartesJ2.get(0).getValeur();
                v2 = this.cartesJ2.get(1).getValeur();
                v3 = this.cartesJ2.get(2).getValeur();
                listeDeValeurs.add(v1);
                listeDeValeurs.add(v2);
                listeDeValeurs.add(v3);
                listeDeValeurs.sort(Comparator.naturalOrder());
                v1 = listeDeValeurs.get(0);
                v2 = listeDeValeurs.get(1);
                v3 = listeDeValeurs.get(2);
                if (v1 == v2-1 && v1 == v3-2) {return true;}
                break;
            default: break;
        }
        return false;
    }

    public Carte getCardBySideAndID(Joueur joueur,int id) {
        switch (joueur.getNumero()) {
            case 1: if (id > 0 && id <= this.getSideSize(joueur)) {return cartesJ1.get(id - 1);} else {return  null;}
            case 2: if (id > 0 && id <= this.getSideSize(joueur)) {return cartesJ2.get(id - 1);} else {return  null;}
            default: return null;
        }
    }

    public Carte getCardBySideAndID(int joueur,int id) {
        switch (joueur) {
            case 1: if (id > 0 && id <= this.cartesJ1.size()) {return cartesJ1.get(id - 1);} else {return  null;}
            case 2: if (id > 0 && id <= this.cartesJ2.size()) {return cartesJ2.get(id - 1);} else {return  null;}
            default: return null;
        }
    }

    public String getBorneToString() {
        String result = "Borne " + this.idBorne + " ; Revendiquée par " + this.proprietaire + "\n";
        result += "Cartes du joueur 1: " + "\n";
        for (int i=0; i<cartesJ1.size();i++) {
            result += "(" + i + ") " + this.cartesJ1.get(i).toString() + "\n";
        }
        result += "Cartes du joueur 2: " + "\n";
        for (int i=0; i<cartesJ2.size();i++) {
            result += "(" + i + ") " + this.cartesJ2.get(i).toString() + "\n";
        }
        result += "\n";
        return result;
    }

    public void addCarte(int joueur,Carte toAdd) {
        switch (joueur) {
            case 1: this.cartesJ1.add(toAdd);
            case 2: this.cartesJ2.add(toAdd);
        }
    }

    public void removeCarte(int joueur, int id) {
        switch (joueur) {
            case 1: this.cartesJ1.remove(id-1);
            case 2: this.cartesJ2.remove(id-1);
        }
    }

    public Carte piocher(int joueur,Carte toPick) {
        switch (joueur) {
            case 1: for (int i=0;i<cartesJ1.size();i++) {
                if (cartesJ1.get(i) == toPick) {
                    Carte c = toPick;
                    cartesJ1.remove(toPick);
                    return c;
                }
            }
            case 2: for (int i=0;i<cartesJ2.size();i++) {
                if (cartesJ2.get(i) == toPick) {
                    Carte c = toPick;
                    cartesJ2.remove(toPick);
                    return c;
                }
            }
            default: return null;
        }
    }
}