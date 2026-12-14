package mypack;

import java.util.function.IntPredicate;

public enum TypeTroupe {
    JOKER(1, 9), PORTE_BOUCLIER(1, 3), ESPION(7, 7);

    private final int minValue;
    private final int maxValue;

    private TypeTroupe(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
    }

    public Couleur resoudreCouleur() {
        switch (this) {
            case JOKER:
                return Couleur.NEUTRE;
            case PORTE_BOUCLIER:
                return Couleur.ROUGE;
            case ESPION:
                return Couleur.BLEU;
            default:
                throw new IllegalStateException("Type de troupe inconnu : " + this);
        }
    }

    public int resoudreValeur(int valeurChoisie) {
        switch (this) {
            case JOKER:
            case PORTE_BOUCLIER:
                if (valeurChoisie < minValue || valeurChoisie > maxValue) {
                    throw new IllegalArgumentException(
                        this + " accepte une valeur entre " + minValue + " et " + maxValue);
                }
                return valeurChoisie;
            case ESPION:
                // Valeur fixe, car min == max
                return minValue;
            default:
                throw new IllegalStateException("Type de troupe inconnu : " + this);
        }
    }
    public int getMinValue() {
        return minValue;
    }

    public int getMaxValue() {
        return maxValue;
    }

    public boolean estJouable(Commande cmd) {
        boolean result = false;
        switch (this) {
            case JOKER: if (!cmd.getJoueur().playedJoker()) {result = true;}
            default: result = true;
            break;
        }
        return result;
    }

    public Cible instructionsSupplementaires(Vue vue,Partie partie,Joueur joueur,TroupeElite moi) {
        int cible = 0;
        while (true) { 
            cible = vue.askForInt("Entrez le numéro de la borne où jouer la carte (1 à 9) : ");
            if (cible < 1 || cible > 9) {
                vue.say("Le numéro doit être compris entre 1 et 9.");
                continue;
            }
            if (vue.askForBoolean("Vous avez choisi la borne n°" + cible + ". Confirmez-vous ? (o/n) : ")) {
                break;
            }
        }
        switch (this) {
            case JOKER:
                moi.setCouleur(vue.demanderCouleur(moi));
                moi.setValeur(vue.demanderValeur(moi));
            case ESPION:
                moi.setCouleur(vue.demanderCouleur(moi));
            case PORTE_BOUCLIER:
                moi.setCouleur(vue.demanderCouleur(moi));
                moi.setValeur(vue.demanderValeur(moi));
            default:
        }
        return new Cible(null,partie.getBorneByID(cible),null);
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