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

    public boolean estJouable(Commande cmd) {
        boolean result = false;
        switch (this) {
            case STRATEGE: if (!cmd.getCible().getBorneActuelle().isOwned() && cmd.getCible().getBorneActuelle().areYouThere(cmd.getJoueur().getNumero(),cmd.getCible().getCarteVisee()) && !cmd.getCible().getBorneDest().isFull(cmd.getJoueur().getNumero())) {result = true;}
            case BANSHEE: if (!cmd.getCible().getBorneActuelle().isOwned() && cmd.getCible().getBorneActuelle().areYouThere(cmd.getJoueur().getNumero(),cmd.getCible().getCarteVisee())) {result = true;}
            case TRAITRE:
                int index = 0;
                switch (cmd.getJoueur().getNumero()) {
                    case 1: index = 2;
                    case 2: index = 1;
                }
                if (!cmd.getCible().getBorneActuelle().isOwned() && cmd.getCible().getBorneActuelle().areYouThere(index,cmd.getCible().getCarteVisee()) && !cmd.getCible().getBorneDest().isFull(cmd.getJoueur().getNumero())) {result = true;}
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

    public void executer(Vue vue,Commande cmd, Partie partie) {
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                Carte c1 = null;
                int choixPioche1 = saisirNumero(vue, "Choisissez la pioche où piocher la première carte (1 pour clan, 2 pour tactique) : ", "pioche", 1, 2, n -> true, "Mauvais input. Veuillez réessayer");
                int choixPioche2 = saisirNumero(vue, "Choisissez la pioche où piocher la seconde carte (1 pour clan, 2 pour tactique) : ", "pioche", 1, 2, n -> true, "Mauvais input. Veuillez réessayer");
                int choixPioche3 = saisirNumero(vue, "Choisissez la pioche où piocher la troisième carte (1 pour clan, 2 pour tactique) : ", "pioche", 1, 2, n -> true, "Mauvais input. Veuillez réessayer");
                switch (choixPioche1) {
                    case 1: c1 = partie.getPiocheClan().piocher();
                    case 2: c1 = partie.getPiocheTactique().piocher();
                    default:
                }
                vue.say(c1.toString() + "\n");
                Carte c2 = null;
                switch (choixPioche2) {
                    case 1: c2 = partie.getPiocheClan().piocher();
                    case 2: c2 = partie.getPiocheTactique().piocher();
                }
                vue.say(c1.toString() + "\n");
                Carte c3 = null;
                switch (choixPioche3) {
                    case 1: c3 = partie.getPiocheClan().piocher();
                    case 2: c3 = partie.getPiocheTactique().piocher();
                }
                vue.say(c3.toString() + "\n");
                switch (saisirNumero(vue, "Choisissez la carte à garder (1 à 3) : ", "carte", 1, 3, n -> true,"Mauvais input. Veuillez réessayer")) {
                    case 1:cmd.getJoueur().ajouterCarteHaut(c1);
                    switch (choixPioche2) {
                        case 1:partie.getPiocheClan().ajouterCarteBas(c2);
                        case 2:partie.getPiocheTactique().ajouterCarteBas(c2);
                    }
                    switch (choixPioche3) {
                        case 1:partie.getPiocheClan().ajouterCarteBas(c3);
                        case 2:partie.getPiocheTactique().ajouterCarteBas(c3);
                    }
                    case 2:cmd.getJoueur().ajouterCarteHaut(c2);
                    switch (choixPioche1) {
                        case 1:partie.getPiocheClan().ajouterCarteBas(c1);
                        case 2:partie.getPiocheTactique().ajouterCarteBas(c1);
                    }
                    switch (choixPioche3) {
                        case 1:partie.getPiocheClan().ajouterCarteBas(c3);
                        case 2:partie.getPiocheTactique().ajouterCarteBas(c3);
                    }
                    case 3:cmd.getJoueur().ajouterCarteHaut(c3);
                    switch (choixPioche2) {
                        case 1:partie.getPiocheClan().ajouterCarteBas(c2);
                        case 2:partie.getPiocheTactique().ajouterCarteBas(c2);
                    }
                    switch (choixPioche1) {
                        case 1:partie.getPiocheClan().ajouterCarteBas(c1);
                        case 2:partie.getPiocheTactique().ajouterCarteBas(c1);
                    }
                }
                partie.getDefausse().ajouterCarteHaut(cmd.getCarte());
            case STRATEGE:
                Carte c = cmd.getCible().getBorneActuelle().piocher(cmd.getJoueur().getNumero(), cmd.getCible().getCarteVisee());
                cmd.getCible().getBorneDest().addCarte(cmd.getJoueur().getNumero(),c);
                partie.getDefausse().ajouterCarteHaut(cmd.getCarte());
            case BANSHEE:
                Carte d = cmd.getCible().getBorneActuelle().piocher(cmd.getJoueur().getNumero(), cmd.getCible().getCarteVisee());
                partie.getDefausse().ajouterCarteHaut(d);
                partie.getDefausse().ajouterCarteHaut(cmd.getCarte());
            case TRAITRE:
                Carte e = cmd.getCible().getBorneActuelle().piocher(cmd.getJoueur().getNumero(), cmd.getCible().getCarteVisee());
                cmd.getCible().getBorneDest().addCarte(cmd.getJoueur().getNumero(),e);
                partie.getDefausse().ajouterCarteHaut(cmd.getCarte());
        }
    }
    /*partie.getDefausse().ajouterCarteHaut(cmd.getCible().getBorneDest().getRegleSpeciale());
        cmd.getCible().getBorneDest().setRegleSpeciale(cmd.getCarte());*/
}

