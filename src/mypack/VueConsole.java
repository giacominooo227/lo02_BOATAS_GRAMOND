package mypack;

import java.util.Scanner;

public class VueConsole implements Vue {
    private static VueConsole instance;

    private Partie partie;
    private final Scanner scanner = new Scanner(System.in);

    private VueConsole() {
        this.partie = null;
    }

    public static VueConsole getInstance() {
        if (instance == null) {
            instance = new VueConsole();
        }
        return instance;
    }

    public static void main(String[] args) {
        
    }

    /**
     * Demande confirmation de la volonté de quitter.
     * Si le joueur confirme, propose une sauvegarde avant de quitter.
     * @return true si le joueur quitte, false sinon.
     */
    @Override
    public Boolean demanderQuitter() {
        if (!askForBoolean("Voulez-vous vraiment quitter la partie ? (o/n) : ")) {
            return false;
        }

        if (askForBoolean("Voulez-vous sauvegarder la partie avant de quitter ? (o/n) : ")) {
            String nomFichier;
            do {
                nomFichier = askForString("Entrez le nom du fichier de sauvegarde : ");
                if (nomFichier.isEmpty()) {
                    say("Le nom du fichier ne peut pas être vide.");
                }
            } while (nomFichier.isEmpty());

            saveGame(nomFichier);
        }
        return true;
    }

    @Override
    public void jouerRound(int joueur) {

    }

    private boolean piocherDans(TasDeCartes pioche, int joueur) {
        Carte carte = pioche.piocher();
        if (carte == null) {
            return false;
        }
        this.say("Carte piochée: " + carte);
        this.partie.getJoueurByInt(joueur).ajouterCarteHaut(carte);
        return true;
    }

    public void fairePiocher(int joueur) {
        if (partie.getModeDeJeu() == 1) { // Cas de partie standard
            if (!piocherDans(partie.getPiocheClan(), joueur)) {
                this.say("La pioche est vide, le tour continue");
            }
            return;
        }

        // Autres modes de jeu : le joueur choisit sa pioche
        int piocheChoisie = this.demanderPioche();
        TasDeCartes principale = (piocheChoisie == 1) ? partie.getPiocheClan() : partie.getPiocheTactique();
        TasDeCartes secondaire = (piocheChoisie == 1) ? partie.getPiocheTactique() : partie.getPiocheClan();

        if (piocherDans(principale, joueur)) {
            return;
        }
        this.say("La pioche est vide, tentative de pioche dans l'autre pioche");
        if (!piocherDans(secondaire, joueur)) {
            this.say("L'autre pioche est vide, le tour continue");
        }
    }

    @Override
    public void preparerPartie() {
        say("Bienvenue dans le jeu ! Préparez-vous à commencer la partie !");

        int choix;
        while (true) {
            choix = askForInt("Souhaitez-vous charger une partie existante ou commencer une nouvelle partie ? (1 pour charger, 2 pour nouvelle partie) : ");
            if (choix == 1 || choix == 2) {
                break;
            }
            say("Veuillez répondre 1 (charger) ou 2 (nouvelle partie).");
        }

        if (choix == 1) {
            /*String nomFichier;
            while (true) {
                nomFichier = askForString("Entrez le nom du fichier de sauvegarde : ");
                if (!nomFichier.isEmpty()) {
                    break;
                }
                say("Le nom du fichier ne peut pas être vide.");
            }

            this.partie = loadGame(nomFichier);
            if (this.partie == null) {
                say("Impossible de charger la partie '" + nomFichier + "'.");
                return;
            }
            say("Partie chargée ! Bonne chance !");
            return;*/
            this.say("WIP");
            return;
        }

        int nbJoueurs;
        while (true) {
            nbJoueurs = askForInt("Entrez le nombre de joueurs (1 ou 2) : ");
            if (nbJoueurs == 1 || nbJoueurs == 2) {
                break;
            }
            say("Le nombre de joueurs doit être 1 ou 2.");
        }

        int mode;
        while (true) {
            mode = askForInt("Mode de jeu : 1 pour mode normal, 2 pour mode avec cartes spéciales : ");
            if (mode == 1 || mode == 2) {
                break;
            }
            say("Le mode doit être 1 (normal) ou 2 (cartes spéciales).");
        }

        // TODO : à compléter quand le constructeur de Partie sera défini, par exemple :
        // this.partie = new Partie(nbJoueurs, mode == 2);

        say("La partie est prête à commencer ! Bonne chance !");
    }

    @Override
    public Commande demanderCommande(Joueur joueur) {
        int numero;
        while (true) {
            numero = askForInt("Entrez le numéro de la carte dans le deck à jouer (1 à 6) : ");
            if (numero < 1 || numero > 6) {
                say("Le numéro doit être compris entre 1 et 6.");
                continue;
            }
            if (askForBoolean("Vous avez choisi la carte n°" + numero + ". Confirmez-vous ? (o/n) : ")) {
                break;
            }
        }
        Carte carte = joueur.getCarte(numero);
        Cible cible = carte.instructionsSupplementaires(this,partie,joueur);
        return new CommandeJouerCarte(joueur, carte, cible); //TODO: différencier les cas d'usage et instancier en fonction
    }

    @Override
    public int demanderPioche() {
        while (true) {
            int choix = askForInt("Choisissez le type de pioche : 1 pour pioche clan, 2 pour pioche tactique : ");
            if (choix != 1 && choix != 2) {
                say("Veuillez répondre 1 ou 2.");
                continue;
            }
            String libelle = (choix == 1) ? "pioche clan" : "pioche tactique";
            if (askForBoolean("Vous avez choisi la " + libelle + ". Confirmez-vous ? (o/n) : ")) {
                return choix;
            }
        }
    }

    @Override
    public Couleur demanderCouleur(TroupeElite troupeElite) {
        while (true) {
            String choix = askForString("Choisissez une couleur pour la troupe élite (rouge, orange, jaune, vert, bleu, violet) : ").toLowerCase();
            Couleur couleur = couleurDepuisNom(choix);
            if (couleur == null) {
                say("Couleur non reconnue.");
                continue;
            }
            if (askForBoolean("Vous avez choisi la couleur " + choix + ". Confirmez-vous ? (o/n) : ")) {
                return couleur;
            }
        }
    }

    private Couleur couleurDepuisNom(String nom) {
        switch (nom) {
            case "rouge":  return Couleur.ROUGE;
            case "orange": return Couleur.ORANGE;
            case "jaune":  return Couleur.JAUNE;
            case "vert":   return Couleur.VERT;
            case "bleu":   return Couleur.BLEU;
            case "violet": return Couleur.VIOLET;
            default:       return null;
        }
    }

    @Override
    public int demanderValeur(TroupeElite troupeElite) {
        int min = troupeElite.getType().getMinValue();
        int max = troupeElite.getType().getMaxValue();
        while (true) {
            int valeur = askForInt("Choisissez une valeur pour la troupe élite (entre " + min + " et " + max + ") : ");
            if (valeur < min || valeur > max) {
                say("La valeur doit être comprise entre " + min + " et " + max + ".");
                continue;
            }
            if (askForBoolean("Vous avez choisi la valeur " + valeur + ". Confirmez-vous ? (o/n) : ")) {
                return valeur;
            }
        }
    }

    @Override
    public boolean releverRevendication() {
        boolean result = false;
        for (int i=1;i<=9;i++) {
            if (this.partie.getBorneByID(i).isOwned()) {
            this.say("Borne n°"+i+" : Renvendiquée par joueur "+this.partie.getBorneByID(i).getProprietaire().getNumero());
            }
            else {this.partie.revendiquerBorne(this, i);}
        }
        if (this.partie.verifierFinPartie(this)) {
            result = true;
        }
        return result;
    }

    @Override
    public String askForString(String question) {
        System.out.print(question + " ");
        return scanner.nextLine().trim();
    }

    /** Redemande tant que la saisie n'est pas un entier. */
    @Override
    public int askForInt(String question) {
        while (true) {
            String saisie = askForString(question);
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                say("Veuillez saisir un nombre entier.");
            }
        }
    }

    /** Redemande tant que la saisie n'est pas o/oui/y/yes ou n/non/no. */
    @Override
    public Boolean askForBoolean(String question) {
        while (true) {
            String saisie = askForString(question).toLowerCase();
            if (saisie.equals("o") || saisie.equals("oui") || saisie.equals("y") || saisie.equals("yes")) {
                return true;
            }
            if (saisie.equals("n") || saisie.equals("non") || saisie.equals("no")) {
                return false;
            }
            say("Répondez par o (oui) ou n (non).");
        }
    }

    @Override
    public void say(String message) {
        System.out.println(message);
    }

    public void saveGame(String nomFichier) {
        // Implémentation de la sauvegarde de la partie dans un fichier
    }

    public Partie loadGame(String nomFichier) {
        // Implémentation du chargement de la partie depuis un fichier
        return null;
    }
}