package mypack;

import java.util.ArrayList;
import java.util.List;

/**
 * Les quatre ruses et leurs effets.
 */
public enum EffetTactique {
    CHASSEUR_DE_PRIMES, STRATEGE, BANSHEE, TRAITRE, SHAMAN;

    private static final int NB_CARTES_CHASSEUR = 3; 
    private static final int NB_CARTES_SHAMAN = 3;

    /**
     * @return l'explication de l'effet
     */
    public String getEffetToString() {
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                return "Piochez 3 cartes, prenez 1 carte, reposez les 2 autres.";
            case STRATEGE:
                return "Prenez une de vos cartes et changez-la de borne.";
            case BANSHEE:
                return "Défaussez une carte de l'adversaire.";
            case TRAITRE:
                return "Prenez une carte de l'adversaire et placez-la sur une de vos bornes.";
            case SHAMAN:
                return "Piochez 3 cartes dans la défausse, prenez 1 carte, reposez les 2 autres.";
            default:
                throw new IllegalStateException("Effet inconnu : " + name());
        }
    }

    /**
     * Liste toutes les cibles légales de l'effet, sans poser de question.
     * Le Chasseur de primes n'a qu'une cible vide (et seulement si une pioche
     * n'est pas vide). Le Stratège déplace une de vos cartes vers une autre
     * borne ; la Banshee et le Traître visent une carte adverse.
     *
     * @param partie partie en cours
     * @param joueur joueur qui jouerait la ruse
     * @return la liste des cibles légales, vide si la ruse est injouable
     */
    public List<Cible> genererCibles(Partie partie, Joueur joueur) {
        int moi = joueur.getNumero();
        int adversaire = joueur.getNumeroAdversaire();
        List<Cible> cibles = new ArrayList<>();

        switch (this) {
            case CHASSEUR_DE_PRIMES:
                if (!partie.getPiocheClan().estVide() || !partie.getPiocheTactique().estVide()) {
                    cibles.add(new Cible(null, null, null));
                }
                break;

            case STRATEGE:
                for (Borne depart : partie.getBornes()) {
                    if (!depart.estRetirable(moi)) {
                        continue;
                    }
                    for (Carte carte : depart.getCartes(moi)) {
                        for (Borne arrivee : partie.getBornes()) {
                            if (arrivee != depart && arrivee.estOuverte(moi)) {
                                cibles.add(new Cible(depart, arrivee, carte));
                            }
                        }
                    }
                }
                break;

            case BANSHEE:
                for (Borne depart : partie.getBornes()) {
                    if (!depart.estRetirable(adversaire)) {
                        continue;
                    }
                    for (Carte carte : depart.getCartes(adversaire)) {
                        cibles.add(new Cible(depart, null, carte));
                    }
                }
                break;

            case TRAITRE:
                for (Borne depart : partie.getBornes()) {
                    if (!depart.estRetirable(adversaire)) {
                        continue;
                    }
                    for (Carte carte : depart.getCartes(adversaire)) {
                        for (Borne arrivee : partie.getBornes()) {
                            if (arrivee.estOuverte(moi)) {
                                cibles.add(new Cible(depart, arrivee, carte));
                            }
                        }
                    }
                }
                break;
            case SHAMAN:
                if (!partie.getDefausse().estVide()) {
                    cibles.add(new Cible(null, null, null));
                }
                break;

            default:
                throw new IllegalStateException("Effet inconnu : " + name());
        }
        return cibles;
    }

    /**
     * Vérifie les cibles choisies.
     *
     * @param cmd commande à vérifier
     * @return true si le coup est légal
     */
    public boolean estJouable(Commande cmd) {
        int moi = cmd.getNumeroJoueur();
        int adversaire = cmd.getJoueur().getNumeroAdversaire();
        Borne depart = cmd.getBorneActuelle();
        Borne arrivee = cmd.getBorneDest();
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                return true;
            case STRATEGE:
                return depart != null && arrivee != null && depart != arrivee
                        && depart.peutRetirer(moi, cmd.getCarteVisee()) && arrivee.estOuverte(moi);
            case BANSHEE:
                return depart != null && depart.peutRetirer(adversaire, cmd.getCarteVisee());
            case TRAITRE:
                return depart != null && arrivee != null
                        && depart.peutRetirer(adversaire, cmd.getCarteVisee()) && arrivee.estOuverte(moi);
            case SHAMAN:
                return true;
            default:
                throw new IllegalStateException("Effet inconnu : " + name());
        }
    }

    /**
     * Demande les cibles de l'effet. Le Chasseur de primes n'en a pas, le
     * Stratège vise une de vos cartes, la Banshee et le Traître une carte adverse.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return la cible choisie
     */
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        int moi = joueur.getNumero();
        int adversaire = joueur.getNumeroAdversaire();
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                return new Cible(null, null, null);

            case STRATEGE: {
                Borne depart = partie.demanderBorne(vue, "Numéro de la borne de départ (1 à 9)",
                        borne -> partie.estDepartStratege(borne, joueur),
                        "Choisissez une borne libre où vous avez une carte à déplacer.");
                Carte carte = demanderCarte(vue, depart, moi, "déplacer");
                Borne arrivee = partie.demanderBorne(vue, "Numéro de la borne d'arrivée (1 à 9)",
                        borne -> borne != depart && borne.estOuverte(moi),
                        "Choisissez une autre borne, libre et non pleine de votre côté.");
                return new Cible(depart, arrivee, carte);
            }

            case BANSHEE: {
                Borne depart = partie.demanderBorne(vue, "Numéro de la borne visée (1 à 9)",
                        borne -> borne.estRetirable(adversaire),
                        "Choisissez une borne libre où l'adversaire a une carte.");
                Carte carte = demanderCarte(vue, depart, adversaire, "défausser");
                return new Cible(depart, null, carte);
            }

            case TRAITRE: {
                Borne depart = partie.demanderBorne(vue, "Numéro de la borne de départ (1 à 9)",
                        borne -> borne.estRetirable(adversaire),
                        "Choisissez une borne libre où l'adversaire a une carte.");
                Carte carte = demanderCarte(vue, depart, adversaire, "voler");
                Borne arrivee = partie.demanderBorne(vue, "Numéro de la borne d'arrivée (1 à 9)",
                        borne -> borne.estOuverte(moi),
                        "Choisissez une borne libre et non pleine de votre côté.");
                return new Cible(depart, arrivee, carte);
            }

            case SHAMAN:
                return new Cible(null, null, null);

            default:
                throw new IllegalStateException("Effet inconnu : " + name());
        }
    }

    /**
     * Applique l'effet puis place la ruse dans la défausse. Le retrait de la
     * main est fait par {@link CarteTactique#executer}.
     *
     * @param vue    interface
     * @param cmd    commande validée
     * @param partie partie en cours
     */
    public void executer(Vue vue, Commande cmd, Partie partie) {
        int moi = cmd.getNumeroJoueur();
        int adversaire = cmd.getJoueur().getNumeroAdversaire();
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                chasserPrimes(vue, cmd.getJoueur(), partie);
                break;
            case STRATEGE: {
                Carte carte = cmd.getBorneActuelle().piocher(moi, cmd.getCarteVisee());
                cmd.getBorneDest().addCarte(moi, carte);
                break;
            }
            case BANSHEE:
                partie.defausser(cmd.getBorneActuelle().piocher(adversaire, cmd.getCarteVisee()));
                break;
            case TRAITRE: {
                Carte carte = cmd.getBorneActuelle().piocher(adversaire, cmd.getCarteVisee());
                cmd.getBorneDest().addCarte(moi, carte);
                break;
            }
            case SHAMAN:
                shamaniser(vue, cmd.getJoueur(), partie);
                break;
            default:
                throw new IllegalStateException("Effet inconnu : " + name());
        }
        partie.defausser(cmd.getCarte());
    }

    /**
     * @return le nom affiché de la ruse
     */
    @Override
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
            case SHAMAN:
                return "Shaman";
            default:
                return name();
        }
    }

    /**
     * Chasseur de primes : le joueur choisit trois fois une pioche, voit les
     * cartes, en garde une et remet les autres sous leur pioche d'origine. Si
     * une pioche est vide, l'autre est utilisée.
     * <p>
     * Si le joueur est une IA, ses choix viennent de son {@link TypeAI} et rien
     * n'est affiché : l'adversaire ne doit pas voir les cartes piochées.
     *
     * @param vue    interface
     * @param joueur joueur qui pioche
     * @param partie partie en cours
     * @throws IllegalStateException si les deux pioches sont vides
     */
    private void chasserPrimes(Vue vue, Joueur joueur, Partie partie) {
        boolean ia = joueur.getIsAI();

        int[] choix = new int[NB_CARTES_CHASSEUR];
        for (int i = 0; i < NB_CARTES_CHASSEUR; i++) {
            choix[i] = ia ? joueur.getTypeAI().choisirPioche(partie, joueur) : vue.demanderPioche();
        }

        List<Carte> piochees = new ArrayList<>();
        List<TasDeCartes> origines = new ArrayList<>();
        for (int i = 0; i < NB_CARTES_CHASSEUR; i++) {
            TasDeCartes pioche = partie.getPioche(choix[i]);
            if (pioche.estVide()) {
                pioche = partie.getPioche(3 - choix[i]);
            }
            if (pioche.estVide()) {
                if (!ia) {
                    vue.say("Les deux pioches sont vides.");
                }
                break;
            }
            Carte carte = pioche.piocher();
            piochees.add(carte);
            origines.add(pioche);
            if (!ia) {
                vue.say("Carte " + piochees.size() + " : " + carte);
            }
        }

        if (piochees.isEmpty()) {
            throw new IllegalStateException("Chasseur de primes joué avec des pioches vides");
        }

        int taille = piochees.size();
        int numeroGarde;
        if (ia) {
            numeroGarde = joueur.getTypeAI().choisirCarteAGarder(partie, joueur, piochees);
        } else {
            numeroGarde = vue.demanderNumero("Numéro de la carte à garder (1 à " + taille + ")",
                    "carte", 1, taille, n -> true, "");
        }
        int gardee = numeroGarde - 1;

        joueur.ajouterCarteHaut(piochees.get(gardee));
        for (int i = 0; i < taille; i++) {
            if (i != gardee) {
                origines.get(i).ajouterCarteBas(piochees.get(i));
            }
        }
    }

    /*Même fonctionnement que chasserPrimes, mais avec la défausse */
    private void shamaniser(Vue vue, Joueur joueur, Partie partie) {
        boolean ia = joueur.getIsAI();
        TasDeCartes defausse = partie.getDefausse();

        if (defausse.estVide()) {
            if (!ia) {
                vue.say("La défausse est vide, le Shaman n'a aucun effet.");
            }
            return;
        }

        List<Carte> piochees = new ArrayList<>();
        for (int i = 0; i < NB_CARTES_SHAMAN && !defausse.estVide(); i++) {
            Carte carte = defausse.piocher();
            piochees.add(carte);
            if (!ia) {
                vue.say("Carte " + piochees.size() + " : " + carte);
            }
        }

        int taille = piochees.size();
       int numeroGarde;
        if (ia) {
            numeroGarde = joueur.getTypeAI().choisirCarteAGarder(partie, joueur, piochees);
        } else {
            numeroGarde = vue.demanderNumero("Numéro de la carte à garder (1 à " + taille + ")",
                    "carte", 1, taille, n -> true, "");
        }
        int gardee = numeroGarde - 1;

        joueur.ajouterCarteHaut(piochees.get(gardee));
        for (int i = 0; i < taille; i++) {
            if (i != gardee) {
                defausse.ajouterCarteBas(piochees.get(i));
            }
        }
    }

    /**
     * Affiche la borne et demande quelle carte d'un côté est visée.
     *
     * @param vue          interface
     * @param borne        borne choisie
     * @param proprietaire numéro du joueur dont on vise la carte
     * @param action       verbe affiché ("déplacer", "voler"...)
     * @return la carte choisie
     */
    private Carte demanderCarte(Vue vue, Borne borne, int proprietaire, String action) {
        vue.say("\n" + borne.getBorneToString());
        int taille = borne.getSideSize(proprietaire);
        int numero = vue.demanderNumero(
                "Numéro de la carte à " + action + " du côté J" + proprietaire + " (1 à " + taille + ")",
                "carte", 1, taille, n -> true, "");
        return borne.getCardBySideAndID(proprietaire, numero);
    }
}
