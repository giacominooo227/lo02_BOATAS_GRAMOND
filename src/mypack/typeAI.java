package mypack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Les types d'IA. Chacun sait choisir une commande, comme chaque carte sait
 * demander ses cibles.
 * <ul>
 * <li>{@link #ALEATOIRE} : choisit au hasard une carte jouable puis une cible
 * légale au hasard.</li>
 * <li>{@link #MAITRE} : <b>à titre d'expérience</b>. Évalue tous les coups
 * légaux (voir {@link StrategieMaitre}). Aucune garantie de force : c'est un
 * essai.</li>
 * </ul>
 */
public enum TypeAI {
    ALEATOIRE, MAITRE;

    private static Random alea = new Random();

    /**
     * Générateur de hasard commun aux IA.
     *
     * @return le générateur courant
     */
    static Random getAlea() {
        return alea;
    }

    /**
     * Fixe la graine du hasard pour rejouer des parties à l'identique (tests).
     *
     * @param graine graine du générateur
     */
    public static void setGraine(long graine) {
        alea = new Random(graine);
    }

    /**
     * Nom affiché dans les menus et les messages. Le mode MAITRE est signalé
     * comme expérimental.
     *
     * @return le libellé
     */
    public String getLibelle() {
        switch (this) {
            case ALEATOIRE:
                return "Aléatoire";
            case MAITRE:
                return "Maître (expérimental)";
            default:
                return name();
        }
    }

    /**
     * Choisit la carte à garder avec le Chasseur de primes.
     *
     * @param partie   partie en cours
     * @param joueur   joueur qui choisit
     * @param piochees les cartes piochées (au moins une)
     * @return le numéro de la carte gardée, à partir de 1
     */
    public int choisirCarteAGarder(Partie partie, Joueur joueur, List<Carte> piochees) {
        switch (this) {
            case ALEATOIRE:
                return 1 + alea.nextInt(piochees.size());
            case MAITRE:
                return StrategieMaitre.choisirCarteAGarder(partie, joueur, piochees);
            default:
                throw new IllegalStateException("Type d'IA inconnu : " + name());
        }
    }

    /**
     * Choisit la pioche où piocher. Seules les pioches non vides sont proposées.
     *
     * @param partie partie en cours
     * @param joueur joueur qui pioche
     * @return 1 pour la pioche Clan, 2 pour la pioche Tactique
     * @throws IllegalStateException si les deux pioches sont vides
     */
    public int choisirPioche(Partie partie, Joueur joueur) {
        List<Integer> options = new ArrayList<>();
        if (!partie.getPiocheClan().estVide()) {
            options.add(1);
        }
        if (!partie.getPiocheTactique().estVide()) {
            options.add(2);
        }
        if (options.isEmpty()) {
            throw new IllegalStateException("Les deux pioches sont vides : rien à choisir");
        }

        switch (this) {
            case ALEATOIRE:
                return options.get(alea.nextInt(options.size()));
            case MAITRE:
                return StrategieMaitre.choisirPioche(partie, joueur, options);
            default:
                throw new IllegalStateException("Type d'IA inconnu : " + name());
        }
    }

    /**
     * Génère la commande du joueur : la carte, sa cible et, pour une troupe
     * d'élite, sa couleur et sa valeur. La commande est vérifiée mais pas
     * exécutée.
     *
     * @param partie partie en cours
     * @param joueur joueur qui joue (une IA de ce type)
     * @return la commande choisie
     * @throws IllegalStateException si le joueur ne peut rien jouer
     */
    public Commande genererCommande(Partie partie, Joueur joueur) {
        Objects.requireNonNull(partie, "Partie absente");
        Objects.requireNonNull(joueur, "Joueur absent");
        switch (this) {
            case ALEATOIRE:
                return commandeAleatoire(partie, joueur);
            case MAITRE:
                return StrategieMaitre.genererCommande(partie, joueur);
            default:
                throw new IllegalStateException("Type d'IA inconnu : " + name());
        }
    }

    /**
     * Algorithme ALEATOIRE : une carte jouable au hasard, puis une de ses
     * cibles légales au hasard. Une troupe d'élite reçoit une couleur et une
     * valeur au hasard.
     *
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return la commande choisie
     */
    private Commande commandeAleatoire(Partie partie, Joueur joueur) {
        List<Carte> jouables = partie.getCartesJouables(joueur);
        if (jouables.isEmpty()) {
            throw new IllegalStateException("L'IA du " + joueur + " ne peut rien jouer");
        }
        Carte carte = jouables.get(alea.nextInt(jouables.size()));
        List<Cible> cibles = carte.genererCibles(partie, joueur);
        Cible cible = cibles.get(alea.nextInt(cibles.size()));

        if (carte instanceof TroupeElite) {
            TroupeElite troupe = (TroupeElite) carte;
            troupe.setCouleur(Couleur.values()[alea.nextInt(6)]);
            int min = troupe.getType().getMinValue();
            int max = troupe.getType().getMaxValue();
            troupe.setValeur(min + alea.nextInt(max - min + 1));
        }

        Commande commande = new CommandeJouerCarte(joueur, carte, cible);
        if (!commande.estValide(partie)) {
            throw new IllegalStateException("L'IA aléatoire a généré une commande invalide : "
                    + commande.getDescription());
        }
        return commande;
    }

    /**
     * @return le libellé du type
     */
    @Override
    public String toString() {
        return getLibelle();
    }
}

