package mypack;

import java.util.Arrays;
import java.util.function.IntPredicate;

public enum RegleSpeciale {
    COLIN_MAILLARD,COMBAT_DE_BOUE;

    private RegleSpeciale() {
    }

    public String toString() {
        switch (this) {
            case COLIN_MAILLARD:
                return "Colin Maillard";
            case COMBAT_DE_BOUE:
                return "Combat de boue";
            default:
                return "";
        }
    }

    public String getRegleToString() {
        switch (this) {
            case COLIN_MAILLARD:
                return "Le gagnant de la borne est celui avec la somme la plus élevée";
            case COMBAT_DE_BOUE:
                return "La borne peut accueillir 4 cartes par côté au lieu de 3";
            default:
                return "";
        }
    }

    public boolean estJouable(Commande cmd) {
        boolean result = false;
        switch (this) {
            default: result = true;
            break;
        }
        return result;
    }

    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        int cible = 0;
        int borneDeDepart = 0;
        int carteABouger = 0;
        int sizeOfSide = 0;

        switch (this) {
            default: break;
        }

        return new Cible(partie.getBorneByID(borneDeDepart),partie.getBorneByID(cible),partie.getBorneByID(borneDeDepart).getCardBySideAndID(joueur, carteABouger));
    }

    private int saisirNumero(Vue vue, String invite, String libelle, int min, int max,IntPredicate valide, String messageErreur) {
        while (true) {
            int numero = vue.askForInt(invite);
            if (numero < min || numero > max) {
                vue.say("Le numéro doit être compris entre " + min + " et " + max + ".");
                continue;
            }
            if (!valide.test(numero)) {
                vue.say(messageErreur);
                continue;
            }
            if (vue.askForBoolean("Vous avez choisi la " + libelle + " n°" + numero
                    + ". Confirmez-vous ? (o/n) : ")) {
                return numero;
            }
        }
    }

    public int revendiquer(Borne borne) {
        switch (this) {
            case COLIN_MAILLARD:
                int scoreJ1 = borne.getCardBySideAndID(1, 1).getValeur() + borne.getCardBySideAndID(1, 2).getValeur() + borne.getCardBySideAndID(1, 3).getValeur();
                int scoreJ2 = borne.getCardBySideAndID(2, 1).getValeur() + borne.getCardBySideAndID(2, 2).getValeur() + borne.getCardBySideAndID(2, 3).getValeur();
                if (scoreJ1 > scoreJ2) {
                    return 1;
                }
                else if (scoreJ1 < scoreJ2) {
                    return 2;
                }
                else if (scoreJ1 == scoreJ2) {
                    return -1;
                }
            case COMBAT_DE_BOUE: {
    int maxJ1 = scoreMeilleurTriplet(borne, 1);
    int maxJ2 = scoreMeilleurTriplet(borne, 2);
    if (maxJ1 > maxJ2) {
        return 1;
    }
    else if (maxJ1 < maxJ2) {
        return 2;
    }
    else {
        return -1;
    }
}
            default: break;
        }
        return 0;
    }

private static Carte carte(Borne borne, int joueur, int id) {
    return borne.getCardBySideAndID(joueur, id);
}

private static boolean checkForSameColor(Borne borne, int joueur, int a, int b, int c) {
    return carte(borne, joueur, a).getCouleur() == carte(borne, joueur, b).getCouleur()
        && carte(borne, joueur, a).getCouleur() == carte(borne, joueur, c).getCouleur();
}

private static boolean checkForSuite(Borne borne, int joueur, int a, int b, int c) {
    int[] valeurs = {
        carte(borne, joueur, a).getValeur(),
        carte(borne, joueur, b).getValeur(),
        carte(borne, joueur, c).getValeur()
    };
    Arrays.sort(valeurs);
    return valeurs[0] + 1 == valeurs[1] && valeurs[1] + 1 == valeurs[2];
}

private static int checkForCombination(Borne borne, int joueur, int a, int b, int c) {
    int v1 = carte(borne, joueur, a).getValeur();
    int v2 = carte(borne, joueur, b).getValeur();
    int v3 = carte(borne, joueur, c).getValeur();

    boolean memeCouleur = checkForSameColor(borne, joueur, a, b, c);
    boolean suite = checkForSuite(borne, joueur, a, b, c);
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

private static int scoreTriplet(Borne borne, int joueur, int a, int b, int c) {
    int somme = carte(borne, joueur, a).getValeur()
              + carte(borne, joueur, b).getValeur()
              + carte(borne, joueur, c).getValeur();
    return somme + checkForCombination(borne, joueur, a, b, c);
}

private static int scoreMeilleurTriplet(Borne borne, int joueur) {
    int[][] triplets = {
        {1, 2, 3},
        {1, 2, 4},
        {1, 3, 4},
        {2, 3, 4}
    };
    int max = Integer.MIN_VALUE;
    for (int[] t : triplets) {
        max = Math.max(max, scoreTriplet(borne, joueur, t[0], t[1], t[2]));
    }
    return max;
}
}
