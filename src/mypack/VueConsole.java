package mypack;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.IntPredicate;

/**
 * Interface en console (singleton) et boucle principale du jeu.
 * <p>
 * Conventions d'affichage : les questions se terminent par " : " (ajouté par
 * {@link #askForString}), les erreurs commencent par "[!]".
 */
public class VueConsole implements Vue {

    private static final int LIGNES_MASQUAGE = 50;
    private static VueConsole instance;

    private boolean abandon;
    private Partie partie;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Constructeur privé : passer par {@link #getInstance()}.
     */
    private VueConsole() {
        this.partie = null;
        this.abandon = false;
    }

    /**
     * @return l'unique instance de la vue
     */
    public static VueConsole getInstance() {
        if (instance == null) {
            instance = new VueConsole();
        }
        return instance;
    }

    /**
     * Pose une question fermée jusqu'à obtenir o/oui/y/yes ou n/non/no.
     *
     * @param question question, sans ponctuation finale de saisie
     * @return true pour oui
     */
    @Override
    public Boolean askForBoolean(String question) {
        while (true) {
            String saisie = askForString(question + " (o/n)").toLowerCase();
            if (saisie.equals("o") || saisie.equals("oui") || saisie.equals("y") || saisie.equals("yes")) {
                return true;
            }
            if (saisie.equals("n") || saisie.equals("non") || saisie.equals("no")) {
                return false;
            }
            say("[!] Répondez par o (oui) ou n (non).");
        }
    }

    /**
     * Redemande tant que la saisie n'est pas un entier.
     *
     * @param question question posée
     * @return l'entier saisi
     */
    @Override
    public int askForInt(String question) {
        while (true) {
            String saisie = askForString(question);
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                say("[!] Veuillez saisir un nombre entier.");
            }
        }
    }

    /**
     * Affiche la question et lit une ligne au clavier.
     *
     * @param question question posée
     * @return la ligne sans les espaces autour
     * @throws NoSuchElementException si l'entrée clavier est fermée
     */
    @Override
    public String askForString(String question) {
        System.out.print(question + " : ");
        return scanner.nextLine().trim();
    }

    /**
     * Fait choisir une carte jouable puis ses cibles. Taper 0 propose de quitter.
     *
     * @param joueur joueur qui joue
     * @return la commande, ou null si le joueur quitte
     */
    @Override
    public Commande demanderCommande(Joueur joueur) {
        Objects.requireNonNull(joueur, "Joueur absent");
        while (true) {
            int taille = joueur.getTaille();
            int numero = askForInt("\nNuméro de la carte à jouer (1 à " + taille + ", 0 pour quitter)");
            if (numero == 0) {
                if (demanderQuitter()) {
                    return null;
                }
                continue;
            }
            if (numero < 1 || numero > taille) {
                say("[!] Le numéro doit être compris entre 1 et " + taille + ".");
                continue;
            }

            Carte carte = joueur.getCarte(numero);
            if (!partie.peutJouer(carte, joueur)) {
                if (carte.estTactique() && !partie.peutJouerTactique(joueur)) {
                    say("[!] Vous avez déjà une carte Tactique d'avance sur votre adversaire.");
                } else {
                    say("[!] Cette carte n'a aucun coup possible pour le moment.");
                }
                continue;
            }
            if (!askForBoolean("Vous avez choisi : " + carte + ". Confirmez-vous ?")) {
                continue;
            }

            Cible cible = carte.instructionsSupplementaires(this, partie, joueur);
            return new CommandeJouerCarte(joueur, carte, cible);
        }
    }

    /**
     * Fait choisir la couleur d'une troupe d'élite.
     *
     * @param troupeElite troupe à colorer
     * @return la couleur confirmée
     */
    @Override
    public Couleur demanderCouleur(TroupeElite troupeElite) {
        while (true) {
            String choix = askForString(
                    "Couleur de la troupe (rouge, orange, jaune, vert, bleu, violet)").toLowerCase();
            Couleur couleur = couleurDepuisNom(choix);
            if (couleur == null) {
                say("[!] Couleur non reconnue.");
                continue;
            }
            if (askForBoolean("Vous avez choisi la couleur " + choix + ". Confirmez-vous ?")) {
                return couleur;
            }
        }
    }

    /**
     * Saisie confirmée d'un numéro. Vérifie d'abord qu'au moins un numéro
     * convient, pour ne jamais boucler à l'infini.
     *
     * @param invite        question posée
     * @param libelle       nom féminin de ce qu'on choisit
     * @param min           plus petit numéro
     * @param max           plus grand numéro
     * @param valide        condition supplémentaire
     * @param messageErreur message si la condition échoue
     * @return le numéro confirmé
     * @throws IllegalArgumentException si min est supérieur à max
     * @throws IllegalStateException    si aucun numéro ne convient
     */
    @Override
    public int demanderNumero(String invite, String libelle, int min, int max,
            IntPredicate valide, String messageErreur) {
        if (min > max) {
            throw new IllegalArgumentException("Intervalle vide pour : " + invite);
        }
        boolean possible = false;
        for (int n = min; n <= max && !possible; n++) {
            possible = valide.test(n);
        }
        if (!possible) {
            throw new IllegalStateException("Aucun choix possible pour : " + invite);
        }

        while (true) {
            int numero = askForInt(invite);
            if (numero < min || numero > max) {
                say("[!] Le numéro doit être compris entre " + min + " et " + max + ".");
                continue;
            }
            if (!valide.test(numero)) {
                say("[!] " + messageErreur);
                continue;
            }
            if (askForBoolean("Vous avez choisi la " + libelle + " n°" + numero + ". Confirmez-vous ?")) {
                return numero;
            }
        }
    }

    /**
     * @return 1 pour la pioche Clan, 2 pour la pioche Tactique
     */
    @Override
    public int demanderPioche() {
        return demanderNumero("Pioche (1 = " + TypePioche.CLAN + ", 2 = " + TypePioche.TACTIQUE + ")",
                "pioche", 1, 2, n -> true, "");
    }

    /**
     * Demande confirmation avant de quitter et propose de sauvegarder.
     *
     * @return true si le joueur quitte
     */
    @Override
    public Boolean demanderQuitter() {
        if (!askForBoolean("Voulez-vous vraiment quitter la partie ?")) {
            return false;
        }
        if (askForBoolean("Voulez-vous sauvegarder la partie avant de quitter ?")) {
            String nomFichier = askForString("Nom du fichier de sauvegarde");
            while (nomFichier.isEmpty()) {
                say("[!] Le nom du fichier ne peut pas être vide.");
                nomFichier = askForString("Nom du fichier de sauvegarde");
            }
            saveGame(nomFichier);
        }
        return true;
    }

    /**
     * Fait choisir la valeur d'un Joker ou d'un Porte-bouclier.
     *
     * @param troupeElite troupe à configurer
     * @return la valeur confirmée
     */
    @Override
    public int demanderValeur(TroupeElite troupeElite) {
        int min = troupeElite.getType().getMinValue();
        int max = troupeElite.getType().getMaxValue();
        while (true) {
            int valeur = askForInt("Valeur de la troupe (" + min + " à " + max + ")");
            if (valeur < min || valeur > max) {
                say("[!] La valeur doit être comprise entre " + min + " et " + max + ".");
                continue;
            }
            if (askForBoolean("Vous avez choisi la valeur " + valeur + ". Confirmez-vous ?")) {
                return valeur;
            }
        }
    }

    /**
     * Pioche de fin de tour. En mode 1, dans la pioche Clan. En mode 2, le
     * joueur choisit, et l'autre pioche sert de secours.
     *
     * @param joueur numéro du joueur
     */
    public void fairePiocher(int joueur) {
        if (partie.getModeDeJeu() == Partie.MODE_STANDARD) {
            if (!piocherDans(partie.getPiocheClan(), joueur)) {
                say("La pioche est vide, le tour continue.");
            }
            return;
        }

        if (partie.getPiocheClan().estVide() && partie.getPiocheTactique().estVide()) {
            say("Les deux pioches sont vides, le tour continue.");
            return;
        }

        int choix = demanderPioche();
        if (piocherDans(partie.getPioche(choix), joueur)) {
            return;
        }
        say("Cette pioche est vide : pioche dans l'autre.");
        piocherDans(partie.getPioche(3 - choix), joueur);
    }

    /**
     * Tour d'un joueur : écran caché, plateau, main, coup, pioche. Si le joueur
     * quitte, l'abandon est noté et la boucle principale s'arrête.
     *
     * @param joueur numéro du joueur
     */
    @Override
    public void jouerRound(int joueur) {
        Joueur courant = partie.getJoueurByInt(joueur);
        passerLaMain(joueur);
        say(partie.getPlateauToString());
        say("\n" + courant.getDeckToString());

        Commande commande = demanderCommande(courant);
        while (commande != null && !partie.executerCommande(commande, this)) {
            say("[!] Coup invalide, recommencez.");
            commande = demanderCommande(courant);
        }
        if (commande == null) {
            abandon = true;
            return;
        }

        if (!commande.getCarte().remplaceLaPioche()) {
            fairePiocher(joueur);
        }
    }

    /**
     * Chargement non disponible pour l'instant.
     *
     * @param nomFichier fichier demandé
     * @return toujours null
     */
    @Override
    public Partie loadGame(String nomFichier) {
        say("[!] Le chargement n'est pas encore disponible.");
        return null;
    }

    /**
     * Boucle principale : prépare la partie puis enchaîne les tours jusqu'à une
     * victoire, un blocage ou un abandon.
     * <p>
     * Les exceptions sont rattrapées ici seulement, avec leur trace complète,
     * pour ne pas masquer les bugs.
     *
     * @param args non utilisés
     */
    public static void main(String[] args) {
        VueConsole vue = getInstance();
        try {
            vue.preparerPartie();
            while (true) {
                Joueur joueur = vue.partie.getJoueurAFaireJouer();
                if (vue.partie.estBloque(joueur)) {
                    vue.declarerBlocage(joueur);
                    break;
                }
                vue.jouerRound(joueur.getNumero());
                if (vue.abandon) {
                    vue.say("\nPartie abandonnée.");
                    break;
                }
                if (vue.releverRevendication()) {
                    vue.say(vue.partie.getPlateauToString());
                    break;
                }
            }
        } catch (NoSuchElementException e) {
            vue.say("\n[!] Entrée clavier fermée : arrêt du jeu.");
        } catch (RuntimeException e) {
            vue.say("\n[!] Erreur inattendue, la partie s'arrête : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Demande les réglages (nouvelle partie, nombre de joueurs, mode) et crée la
     * partie.
     */
    @Override
    public void preparerPartie() {
        abandon = false;
        say("===== Bienvenue dans le jeu des bornes ! =====");

        while (demanderChoix("1 pour charger une partie, 2 pour une nouvelle partie") == 1) {
            say("[!] Le chargement n'est pas encore disponible.");
        }

        int nbJoueurs = demanderChoix("Nombre de joueurs (1 ou 2)");
        while (nbJoueurs == 1) {
            say("[!] L'IA n'est pas encore disponible : il faut 2 joueurs.");
            nbJoueurs = demanderChoix("Nombre de joueurs (1 ou 2)");
        }

        int mode = demanderChoix("Mode de jeu (1 = normal, 2 = avec cartes Tactiques)");
        partie = new Partie(nbJoueurs == 1, mode);
        say("\nLa partie est prête. Bonne chance !");
    }

    /**
     * Attribue les bornes complètes, rappelle les bornes déjà prises et vérifie
     * la victoire.
     *
     * @return true si la partie est gagnée
     */
    @Override
    public boolean releverRevendication() {
        say("");
        for (int i = 1; i <= Partie.NB_BORNES; i++) {
            Borne borne = partie.getBorneByID(i);
            if (borne.isOwned()) {
                say("Borne n°" + i + " : revendiquée par le joueur " + borne.getNumeroProprietaire());
            } else {
                partie.revendiquerBorne(this, i);
            }
        }
        return partie.verifierFinPartie(this);
    }

    /**
     * Sauvegarde non disponible pour l'instant.
     *
     * @param nomFichier fichier demandé
     */
    @Override
    public void saveGame(String nomFichier) {
        say("[!] La sauvegarde n'est pas encore disponible : " + nomFichier + " n'a pas été créé.");
    }

    /**
     * @param message texte affiché suivi d'un saut de ligne
     */
    @Override
    public void say(String message) {
        System.out.println(message);
    }

    /**
     * @param nom nom de couleur en minuscules
     * @return la couleur, ou null si le nom est inconnu
     */
    private Couleur couleurDepuisNom(String nom) {
        switch (nom) {
            case "rouge":
                return Couleur.ROUGE;
            case "orange":
                return Couleur.ORANGE;
            case "jaune":
                return Couleur.JAUNE;
            case "vert":
                return Couleur.VERT;
            case "bleu":
                return Couleur.BLEU;
            case "violet":
                return Couleur.VIOLET;
            default:
                return null;
        }
    }

    /**
     * Annonce la défaite d'un joueur qui ne peut plus rien jouer (mode 2).
     * En mode 1 ce cas est impossible, d'où l'exception.
     *
     * @param joueur joueur bloqué
     * @throws IllegalStateException en mode 1
     */
    private void declarerBlocage(Joueur joueur) {
        if (partie.getModeDeJeu() != Partie.MODE_TACTIQUE) {
            throw new IllegalStateException("Blocage en mode 1 : cela ne devrait jamais arriver");
        }
        say("\n" + partie.getPlateauToString());
        say("\n" + joueur.getDeckToString());
        say("\nLe joueur " + joueur.getNumero() + " ne peut plus rien jouer : il est bloqué et perd la partie !");
        say("Victoire du joueur " + joueur.getNumeroAdversaire() + " !");
    }

    /**
     * @param invite question posée
     * @return 1 ou 2
     */
    private int demanderChoix(String invite) {
        while (true) {
            int choix = askForInt(invite);
            if (choix == 1 || choix == 2) {
                return choix;
            }
            say("[!] Répondez par 1 ou 2.");
        }
    }

    /**
     * Cache la main du joueur précédent avant d'afficher celle du suivant.
     *
     * @param joueur numéro du joueur qui prend la main
     */
    private void passerLaMain(int joueur) {
        askForString("\nAppuyez sur Entrée pour masquer l'écran");
        say("\n".repeat(LIGNES_MASQUAGE));
        askForString("Passez la main au joueur " + joueur + ", puis appuyez sur Entrée");
    }

    /**
     * Pioche une carte et la met dans la main du joueur.
     *
     * @param pioche pioche utilisée
     * @param joueur numéro du joueur
     * @return false si la pioche était vide
     */
    private boolean piocherDans(TasDeCartes pioche, int joueur) {
        Carte carte = pioche.piocher();
        if (carte == null) {
            return false;
        }
        say("Carte piochée : " + carte);
        partie.getJoueurByInt(joueur).ajouterCarteHaut(carte);
        return true;
    }
}
