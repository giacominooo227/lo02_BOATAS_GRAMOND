package mypack;

import java.io.IOException;
import java.io.InvalidClassException;
import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.IntPredicate;

/**
 * Interface en console de Schotten Totten (singleton) et boucle principale du jeu.
 * <p>
 * Conventions d'affichage : les questions se terminent par " : " (ajouté par
 * {@link #askForString}), les erreurs commencent par "[!]".
 * <p>
 * Les joueurs peuvent être humains ou IA (0, 1 ou 2 humains). Le plateau et la
 * main ne sont affichés qu'aux humains ; entre deux IA, seuls les événements
 * importants et le plateau final sont affichés.
 */
public class VueConsole implements Vue {

    private static final int LIGNES_MASQUAGE = 50;
    private static VueConsole instance;

    private boolean abandon;
    private final GestionnaireSauvegarde gestionnaire;
    private Partie partie;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Constructeur privé : passer par {@link #getInstance()}.
     */
    private VueConsole() {
        this.partie = null;
        this.abandon = false;
        this.gestionnaire = new GestionnaireSauvegarde();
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
     * Propose les sauvegardes existantes, demande laquelle charger et la charge.
     *
     * @return la partie chargée, ou null si le chargement est annulé ou échoue
     */
    private Partie demanderChargement() {
        try {
            List<String> noms = gestionnaire.listerSauvegardes();
            if (noms.isEmpty()) {
                say("[!] Aucune sauvegarde disponible.");
                return null;
            }
            say("Sauvegardes disponibles : " + String.join(", ", noms));
        } catch (IOException e) {
            say("[!] Impossible de lire le dossier des sauvegardes : " + e.getMessage());
            return null;
        }
        String nom = askForString("Nom de la sauvegarde à charger (vide pour annuler)");
        if (nom.isEmpty()) {
            return null;
        }
        return loadGame(nom);
    }

    /**
     * Pose une question dont la réponse est un entier dans un intervalle.
     *
     * @param invite question posée
     * @param min    plus petite réponse acceptée
     * @param max    plus grande réponse acceptée
     * @return la réponse
     */
    private int demanderChoix(String invite, int min, int max) {
        while (true) {
            int choix = askForInt(invite);
            if (choix >= min && choix <= max) {
                return choix;
            }
            say("[!] Répondez par un nombre entre " + min + " et " + max + ".");
        }
    }

    /**
     * Fait choisir une carte jouable puis ses cibles. Taper 0 propose de quitter.
     * Réservé aux joueurs humains.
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
     * La sauvegarde reflète le début du tour en cours (rien n'a encore été joué).
     *
     * @return true si le joueur quitte
     */
    @Override
    public Boolean demanderQuitter() {
        if (!askForBoolean("Voulez-vous vraiment quitter la partie ?")) {
            return false;
        }
        if (!askForBoolean("Voulez-vous sauvegarder la partie avant de quitter ?")) {
            return true;
        }
        while (true) {
            String nom = askForString("Nom de la sauvegarde");
            if (nom.isEmpty()) {
                if (askForBoolean("Nom vide. Quitter sans sauvegarder ?")) {
                    return true;
                }
                continue;
            }
            try {
                if (gestionnaire.existe(nom) && !askForBoolean("Cette sauvegarde existe déjà. L'écraser ?")) {
                    continue;
                }
            } catch (IllegalArgumentException e) {
                say("[!] " + e.getMessage());
                continue;
            }
            if (sauvegarder(nom)) {
                return true;
            }
            if (askForBoolean("La sauvegarde a échoué. Quitter quand même ?")) {
                return true;
            }
            return false;
        }
    }

    /**
     * Fait choisir le type d'IA d'un joueur.
     *
     * @param joueur numéro du joueur contrôlé par l'IA
     * @return le type d'IA choisi
     */
    private TypeAI demanderTypeAI(int joueur) {
        TypeAI[] types = TypeAI.values();
        String invite = "Difficulté de l'IA du joueur " + joueur + " (";
        for (int i = 0; i < types.length; i++) {
            invite += (i > 0 ? ", " : "") + (i + 1) + " = " + types[i].getLibelle();
        }
        return types[demanderChoix(invite + ")", 1, types.length) - 1];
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
     * joueur (ou son IA) choisit, et l'autre pioche sert de secours.
     * La carte piochée n'est montrée qu'à un humain.
     *
     * @param joueur numéro du joueur
     */
    public void fairePiocher(int joueur) {
        Joueur courant = partie.getJoueurByInt(joueur);
        if (partie.getModeDeJeu() == Partie.MODE_STANDARD) {
            if (!piocherDans(partie.getPiocheClan(), courant)) {
                info("La pioche est vide, le tour continue.");
            }
            return;
        }

        if (partie.getPiocheClan().estVide() && partie.getPiocheTactique().estVide()) {
            info("Les deux pioches sont vides, le tour continue.");
            return;
        }

        int choix = courant.getIsAI() ? courant.getTypeAI().choisirPioche(partie, courant) : demanderPioche();
        if (piocherDans(partie.getPioche(choix), courant)) {
            return;
        }
        info("Cette pioche est vide : pioche dans l'autre.");
        piocherDans(partie.getPioche(3 - choix), courant);
    }

    /**
     * Affiche un message sauf quand deux IA jouent seules (rien à lire).
     *
     * @param message texte à afficher
     */
    private void info(String message) {
        if (!silencieux()) {
            say(message);
        }
    }

    /**
     * Tour d'un joueur. Une IA joue seule (voir {@link #jouerRoundIA}). Un
     * humain voit l'écran masqué (si deux humains), le plateau et sa main, puis
     * joue et pioche. S'il quitte, l'abandon est noté et la boucle principale
     * s'arrête.
     *
     * @param joueur numéro du joueur
     */
    @Override
    public void jouerRound(int joueur) {
        Joueur courant = partie.getJoueurByInt(joueur);
        if (courant.getIsAI()) {
            jouerRoundIA(courant);
            return;
        }

        if (partie.getNbHumains() == 2) {
            passerLaMain(joueur);
        }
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
     * Tour d'une IA : génération de la commande, vérification, exécution, puis
     * pioche silencieuse. Face à un humain, une ligne décrit son coup. Une
     * commande invalide est un bug : exception.
     *
     * @param ia joueur contrôlé par une IA
     * @throws IllegalStateException si l'IA génère une commande refusée
     */
    private void jouerRoundIA(Joueur ia) {
        Commande commande = ia.genererCommande(partie);
        String description = commande.getDescription();
        if (!partie.executerCommande(commande, this)) {
            throw new IllegalStateException("L'IA du " + ia + " a généré une commande refusée : " + description);
        }
        info("\nL'IA du " + ia + " joue : " + description);
        if (!commande.getCarte().remplaceLaPioche()) {
            fairePiocher(ia.getNumero());
        }
    }

    /**
     * Charge une partie sauvegardée. Affiche un message en cas d'échec.
     *
     * @param nomFichier nom de la sauvegarde
     * @return la partie chargée, ou null en cas d'échec
     */
    @Override
    public Partie loadGame(String nomFichier) {
        try {
            gestionnaire.cheminDe(nomFichier);
        } catch (IllegalArgumentException e) {
            say("[!] " + e.getMessage());
            return null;
        }
        try {
            return new Partie(gestionnaire.charger(nomFichier));
        } catch (NoSuchFileException e) {
            say("[!] Sauvegarde introuvable : " + nomFichier);
        } catch (InvalidClassException e) {
            say("[!] Sauvegarde incompatible avec cette version du jeu : " + e.getMessage());
        } catch (IOException | ClassNotFoundException e) {
            say("[!] Lecture impossible : " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            say("[!] Sauvegarde invalide ou corrompue : " + e.getMessage());
        }
        return null;
    }

    /**
     * Boucle principale : prépare la partie puis enchaîne les tours jusqu'à une
     * victoire, un blocage ou un abandon. Quand les deux joueurs sont des IA,
     * le plateau est affiché une dernière fois à la fin.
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
                    vue.terminer();
                    break;
                }
                vue.jouerRound(joueur.getNumero());
                if (vue.abandon) {
                    vue.say("\nPartie abandonnée.");
                    break;
                }
                if (vue.releverRevendication()) {
                    vue.say("\n" + vue.partie.getPlateauToString());
                    vue.terminer();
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
     * Cache l'écran du joueur précédent avant d'afficher celui du suivant
     * (uniquement quand deux humains partagent l'écran).
     *
     * @param joueur numéro du joueur qui prend la main
     */
    private void passerLaMain(int joueur) {
        askForString("\nAppuyez sur Entrée pour masquer l'écran");
        say("\n".repeat(LIGNES_MASQUAGE));
        askForString("Passez la main au joueur " + joueur + ", puis appuyez sur Entrée");
    }

    /**
     * Pioche une carte et la met dans la main du joueur. Seul un humain voit la
     * carte piochée.
     *
     * @param pioche pioche utilisée
     * @param joueur joueur qui pioche
     * @return false si la pioche était vide
     */
    private boolean piocherDans(TasDeCartes pioche, Joueur joueur) {
        Carte carte = pioche.piocher();
        if (carte == null) {
            return false;
        }
        if (!joueur.getIsAI()) {
            say("Carte piochée : " + carte);
        }
        joueur.ajouterCarteHaut(carte);
        return true;
    }

    /**
     * Demande les réglages et crée la partie : charger ou nouvelle partie,
     * nombre de joueurs humains (0, 1 ou 2), difficulté des IA, mode de jeu.
     */
    @Override
    public void preparerPartie() {
        abandon = false;
        say("===== Bienvenue dans Schotten Totten ! =====");

        while (true) {
            int choix = demanderChoix("1 pour charger une partie, 2 pour une nouvelle partie", 1, 2);
            if (choix == 2) {
                break;
            }
            Partie chargee = demanderChargement();
            if (chargee != null) {
                partie = chargee;
                say("\nPartie chargée (tour " + partie.getNumeroTour() + ", mode " + partie.getModeDeJeu() + ").");
                say(partie.getDescriptionJoueurs());
                return;
            }
        }

        int nbHumains = demanderChoix("Nombre de joueurs humains (0 = deux IA, 1 ou 2)", 0, 2);
        TypeAI typeJoueur1 = null;
        TypeAI typeJoueur2 = null;
        if (nbHumains == 0) {
            typeJoueur1 = demanderTypeAI(1);
            typeJoueur2 = demanderTypeAI(2);
        } else if (nbHumains == 1) {
            typeJoueur2 = demanderTypeAI(2);
        }

        int mode = demanderChoix("Mode de jeu (1 = normal, 2 = avec cartes Tactiques)", 1, 2);
        partie = new Partie(typeJoueur1, typeJoueur2, mode);
        say("\nLa partie est prête. Bonne chance !");
        say(partie.getDescriptionJoueurs());
    }

    /**
     * Attribue les bornes complètes, rappelle les bornes déjà prises (sauf
     * entre deux IA) et vérifie la victoire.
     *
     * @return true si la partie est gagnée
     */
    @Override
    public boolean releverRevendication() {
        info("");
        for (int i = 1; i <= Partie.NB_BORNES; i++) {
            Borne borne = partie.getBorneByID(i);
            if (borne.isOwned()) {
                info("Borne n°" + i + " : revendiquée par le joueur " + borne.getNumeroProprietaire());
            } else {
                partie.revendiquerBorne(this, i);
            }
        }
        return partie.verifierFinPartie(this);
    }

    /**
     * Sauvegarde la partie en cours dans un fichier .ser.
     *
     * @param nom nom de la sauvegarde
     * @return true si la sauvegarde a réussi
     */
    private boolean sauvegarder(String nom) {
        try {
            gestionnaire.sauvegarder(Objects.requireNonNull(partie, "Aucune partie à sauvegarder").getEtatPartie(), nom);
            say("Partie sauvegardée : " + gestionnaire.cheminDe(nom));
            return true;
        } catch (IOException | IllegalArgumentException e) {
            say("[!] Sauvegarde impossible : " + e.getMessage());
            return false;
        }
    }

    /**
     * Sauvegarde la partie en cours dans un fichier .ser.
     *
     * @param nomFichier nom de la sauvegarde
     */
    @Override
    public void saveGame(String nomFichier) {
        sauvegarder(nomFichier);
    }

    /**
     * @param message texte affiché suivi d'un saut de ligne
     */
    @Override
    public void say(String message) {
        System.out.println(message);
    }

    /**
     * @return true quand les deux joueurs sont des IA : on n'affiche alors que
     *         les événements importants
     */
    private boolean silencieux() {
        return partie != null && partie.getNbHumains() == 0;
    }

    /**
     * Fin de partie : rappelle qui jouait quoi et la durée de la partie.
     * Utile surtout entre deux IA, où le plateau final est le seul affichage.
     */
    private void terminer() {
        say("\n" + partie.getDescriptionJoueurs());
        say("Partie terminée en " + partie.getNumeroTour() + " coups.");
    }
}
