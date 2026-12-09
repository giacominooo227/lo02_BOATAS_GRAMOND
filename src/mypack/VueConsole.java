package mypack;

import java.util.Scanner;
import java.util.concurrent.CancellationException;

public class VueConsole implements Vue {
    private static VueConsole instance;

    public static final String MOT_ANNULATION = "abort";

    private Partie partie;// Reference to the Partie instance
    private final Scanner scanner = new Scanner(System.in);

    private VueConsole() {// Private constructor to prevent instantiation from outside
        this.partie = null; // Initialize partie to null, will be set later
    }

    public static VueConsole getInstance() {// Singleton pattern to ensure only one instance of VueConsole exists
        if (instance == null) {
            instance = new VueConsole();
        }
        return instance;
    }

    @Override
    public Boolean demanderQuitter() {
        return null;
    }

    @Override
    public void preparerTour(Joueur joueur) {
    }

    @Override
    public void preparerPartie() {
        try {
            say("Bienvenue dans le jeu ! Préparez-vous à commencer la partie ! Si vous changez d'avis, tapez à tout moment '" + MOT_ANNULATION + "' pour quitter.");

            int choix = askForIntObligatoire("Souhaitez-vous charger une partie existante ou commencer une nouvelle partie ? (1 pour charger, 2 pour nouvelle partie) : ", 1, 2);

            if (choix == 1) {
                String nomFichier;
                do {
                    nomFichier = askForString("Entrez le nom du fichier de sauvegarde : ");
                    if (nomFichier.isEmpty()) {
                       say("Le nom du fichier ne peut pas être vide.");
                  }
               } while (nomFichier.isEmpty());

               this.partie = loadGame(nomFichier);

                if (this.partie == null) {
                    say("Impossible de charger la partie '" + nomFichier + "'.");
                    return;
                }
                say("Partie chargée ! Bonne chance !");
                return;
            }

            int nbJoueurs = askForIntObligatoire("Entrez le nombre de joueurs (1 ou 2) : ", 1, 2);
            int mode = askForIntObligatoire("Mode de jeu : 1 pour mode normal, 2 pour mode avec cartes spéciales : ", 1, 2);

            // Logique d'initialisation selon nbJoueurs et mode
            // TODO : à compléter quand le constructeur de Partie sera défini, par exemple :
            // this.partie = new Partie(nbJoueurs, mode == 2);

            say("La partie est prête à commencer ! Bonne chance !");
        } catch (CancellationException e) {
            say("Création de la partie annulée, retour au menu.");
        }
    }

    @Override
    public Commande demanderCommande(Joueur joueur) {
        return new CommandeJouerCarte(joueur, askForIntObligatoire("Entrez le numéro de la carte dans le deck à jouer : ", 1, 6), null); //TODO: différencier les cas d'usage et instancier en fonction
    }

    @Override
    public TypePioche demanderPioche() {
        int choice = askForIntObligatoire("Choisissez le type de pioche : 1 pour pioche clan, 2 pour pioche tactique : ", 1, 2);
        if (choice == 1) {
            return TypePioche.CLAN;
        } else {
            return TypePioche.TACTIQUE;
        }
    }

    @Override
    public Couleur demanderCouleur(TroupeElite troupeElite) {
        return null;
    }

    @Override
    public int demanderValeur(TroupeElite troupeElite) {
        return 0;
    }

    @Override
    public void releverRevendication(Borne borne) {
    }

    @Override
    public String askForString(String question) {
        System.out.print(question + " ");
        String saisie = scanner.nextLine().trim();
        if (saisie.equalsIgnoreCase(MOT_ANNULATION)) {
            throw new CancellationException("Saisie annulée (" + MOT_ANNULATION + ")");
        }
        return saisie;
    }

    @Override
    public int askForInt(String question) {
        while (true) {
            String saisie = askForString(question);
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                say("Veuillez saisir un nombre entier (ou '" + MOT_ANNULATION + "' pour annuler).");
            }
        }
    }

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
            say("Répondez par o (oui) ou n (non) (ou '" + MOT_ANNULATION + "' pour annuler).");
        }
    }

    @Override
    public void say(String message) {
        System.out.println(message);
    }

    // Saisie obligatoire : redemande tant que la valeur n'est pas dans [min, max].
    // Un abort déclenche une confirmation ; si elle est acceptée, l'annulation remonte.
    private int askForIntObligatoire(String question, int min, int max) {
        while (true) {
            try {
                int valeur = askForInt(question);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
                say("La valeur doit être comprise entre " + min + " et " + max + ".");
            } catch (CancellationException e) {
                if (confirmerAbandon()) {
                    throw e;
                }
                say("Une valeur correcte est nécessaire ici.");
            }
        }
    }

    private boolean confirmerAbandon() {
        say("Cette saisie est obligatoire pour continuer.");
        try {
            return askForBoolean("Voulez-vous vraiment abandonner ? (o/n)");
        } catch (CancellationException e) {
            return true; // « abort » tapé à la confirmation vaut abandon
        }
    }

    public void saveGame(String nomFichier) {
        // Implémentation de la sauvegarde de la partie dans un fichier
    }

    public Partie loadGame(String nomFichier) {
        // Implémentation du chargement de la partie depuis un fichier
        return null;
    }
}