package mypack;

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

    public boolean estJouable(Joueur joueur) {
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
}
