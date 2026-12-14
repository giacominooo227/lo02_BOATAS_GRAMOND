package mypack;

import java.util.function.IntPredicate;

public enum EffetTactique {
    CHASSEUR_DE_PRIMES,STRATEGE,BANSHEE,TRAITRE;

    private EffetTactique() {
    }

    public String toString() {
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                return "Chasseur de primes";
            case STRATEGE:
                return "Stratège";
            case BANSHEE:
                return "Banshee";
            case TRAITRE:
                return "Traître";
            default:
                return "";
        }
    }

    public String getEffetToString() {
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                return "Piochez 3 cartes, prenez 1 carte, reposez les 2 autres.";
            case STRATEGE:
                return "Prenez une de vos cartes et changez la de borne.";
            case BANSHEE:
                return "Défaussez une carte de l'adversaire.";
            case TRAITRE:
                return "Prenez une carte de l'adversaire et placez la sur une de vos bornes.";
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
            case CHASSEUR_DE_PRIMES:
            case STRATEGE:
                borneDeDepart = saisirNumero(vue,"Entrez le numéro de la borne de départ (1 à 9) : ","borne de départ", 1, 9,n -> !partie.getBorneByID(n).isEmpty(joueur),"Borne vide, choisissez-en une autre.");

                sizeOfSide = partie.getBorneByID(borneDeDepart).getSideSize(joueur);
                carteABouger = saisirNumero(vue,"Entrez le numéro de la carte à bouger (1 à " + sizeOfSide + ") : ","carte", 1, sizeOfSide,n -> true, "");

                cible = saisirNumero(vue,"Entrez le numéro de la borne où jouer la carte (1 à 9) : ","borne d'arrivée", 1, 9,n -> true, "");
                break;
            case BANSHEE:
                cible = saisirNumero(vue,"Entrez le numéro de la borne où jouer la carte (1 à 9) : ","borne", 1, 9,n -> true, "");

                sizeOfSide = partie.getBorneByID(cible).getSideSize(joueur);
                carteABouger = saisirNumero(vue,"Entrez le numéro de la carte à défausser (1 à " + sizeOfSide + ") : ","carte", 1, sizeOfSide,n -> true, "");
                break;
            case TRAITRE:
                borneDeDepart = saisirNumero(vue,"Entrez le numéro de la borne de départ (1 à 9) : ","borne de départ", 1, 9,n -> !partie.getBorneByID(n).isEmpty(joueur),"Borne vide, choisissez-en une autre.");

                sizeOfSide = partie.getBorneByID(borneDeDepart).getSideSize(joueur);
                carteABouger = saisirNumero(vue,"Entrez le numéro de la carte à bouger (1 à " + sizeOfSide + ") : ","carte", 1, sizeOfSide,n -> true, "");

                cible = saisirNumero(vue,"Entrez le numéro de la borne où jouer la carte (1 à 9) : ","borne d'arrivée", 1, 9,n -> true, "");
                break;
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

