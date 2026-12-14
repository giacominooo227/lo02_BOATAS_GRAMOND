package mypack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Une partie : les joueurs, les bornes, les pioches, la défausse et les règles
 * qui portent sur l'ensemble du plateau.
 */
public class Partie {

    public static final int MODE_STANDARD = 1;
    public static final int MODE_TACTIQUE = 2;
    public static final int NB_BORNES = 9;

    private final TasDeCartes defausse;
    private FabriqueCartes fabrique;
    private final Joueur joueur1;
    private final Joueur joueur2;
    private Joueur joueurAFaireJouer;
    private final List<Borne> listeBornes;
    private int maxDeckSize;
    private final int modeDeJeu;
    private int numeroTour;
    private final TasDeCartes piocheClan;
    private final TasDeCartes piocheTactique;

    /**
     * Prépare une nouvelle partie : crée les joueurs, les cartes, mélange,
     * distribue et installe les neuf bornes. Le joueur 1 commence.
     *
     * @param avecIa    true si le joueur 2 est une IA
     * @param modeDeJeu 1 (standard, 6 cartes) ou 2 (Tactique, 7 cartes)
     * @throws IllegalArgumentException si le mode est inconnu
     */
    public Partie(Boolean avecIa, int modeDeJeu) {
        Objects.requireNonNull(avecIa, "Il faut préciser s'il y a une IA");
        if (modeDeJeu != MODE_STANDARD && modeDeJeu != MODE_TACTIQUE) {
            throw new IllegalArgumentException("Mode de jeu inconnu : " + modeDeJeu);
        }

        this.modeDeJeu = modeDeJeu;
        this.joueur1 = new Joueur(1, false);
        this.joueur2 = new Joueur(2, avecIa);
        this.joueurAFaireJouer = joueur1;
        this.listeBornes = new ArrayList<>();
        this.piocheClan = new TasDeCartes();
        this.piocheTactique = new TasDeCartes();
        this.defausse = new TasDeCartes();
        this.numeroTour = 0;

        if (modeDeJeu == MODE_STANDARD) {
            this.fabrique = new FabriqueCartesStandard();
            this.maxDeckSize = 6;
            remplirPioche(piocheClan, 1, 54);
        } else {
            this.fabrique = new FabriqueCartesTactique();
            this.maxDeckSize = 7;
            remplirPioche(piocheClan, 1, 54);
            remplirPioche(piocheTactique, 55, 64);
            piocheTactique.melanger();
        }
        piocheClan.distribuer(joueur1, joueur2, maxDeckSize);

        for (int i = 1; i <= NB_BORNES; i++) {
            listeBornes.add(new Borne(i));
        }
    }

    //Constructeur alternatif pour système de chargement de partie
    /*public Partie(EtatPartie etat, Vue vue, FabriqueCartes fabrique) {//TODO: définir etat partie
        this.avecTactiques = etat.getAvecTactiques();
        this.modeDeJeu = etat.getModeDeJeu();
        this.joueur1 = etat.getJoueur1();
        this.joueur2 = etat.getJoueur2();
        this.fabrique = fabrique;
        this.listeBornes = etat.getListeBornes();
        this.piocheClan = etat.getPiocheClan();
        this.piocheTactique = etat.getPiocheTactique();
        this.defausse = etat.getDefausse();
        this.numeroTour = etat.getNumeroTour();
    }*/
    //private GestionnaireSauvegarde gestionnaireSauvegarde;

    /**
     * @param joueur un joueur de la partie
     * @return son adversaire
     */
    public Joueur getAdversaire(Joueur joueur) {
        return getJoueurByInt(joueur.getNumeroAdversaire());
    }

    /**
     * @param id numéro de borne, de 1 à 9
     * @return la borne
     * @throws IllegalArgumentException si le numéro est hors limites
     */
    public Borne getBorneByID(int id) {
        if (id < 1 || id > NB_BORNES) {
            throw new IllegalArgumentException("Numéro de borne invalide : " + id);
        }
        return listeBornes.get(id - 1);
    }

    /**
     * @return la défausse
     */
    public TasDeCartes getDefausse() {
        return defausse;
    }

    /**
     * @return le joueur dont c'est le tour
     */
    public Joueur getJoueurAFaireJouer() {
        return joueurAFaireJouer;
    }

    /**
     * @param id 1 ou 2
     * @return le joueur
     * @throws IllegalArgumentException pour tout autre numéro
     */
    public Joueur getJoueurByInt(int id) {
        switch (id) {
            case 1:
                return joueur1;
            case 2:
                return joueur2;
            default:
                throw new IllegalArgumentException("Numéro de joueur invalide : " + id);
        }
    }

    /**
     * @return 1 (standard) ou 2 (Tactique)
     */
    public int getModeDeJeu() {
        return modeDeJeu;
    }

    /**
     * @return le nombre de coups joués
     */
    public int getNumeroTour() {
        return numeroTour;
    }

    /**
     * @param choix 1 pour la pioche Clan, 2 pour la pioche Tactique
     * @return la pioche
     * @throws IllegalArgumentException pour tout autre choix
     */
    public TasDeCartes getPioche(int choix) {
        switch (choix) {
            case 1:
                return piocheClan;
            case 2:
                return piocheTactique;
            default:
                throw new IllegalArgumentException("Pioche inconnue : " + choix);
        }
    }

    /**
     * @return la pioche des cartes Clan
     */
    public TasDeCartes getPiocheClan() {
        return piocheClan;
    }

    /**
     * @return la pioche des cartes Tactiques (vide en mode 1)
     */
    public TasDeCartes getPiocheTactique() {
        return piocheTactique;
    }

    /**
     * @return le texte des neuf bornes
     */
    public String getPlateauToString() {
        String result = "===== PLATEAU =====";
        for (Borne borne : listeBornes) {
            result += "\n" + borne.getBorneToString();
        }
        return result + "\n===================";
    }

    /**
     * Met une carte à la défausse.
     *
     * @param carte carte défaussée
     */
    public void defausser(Carte carte) {
        defausse.ajouterCarteHaut(carte);
    }

    /**
     * Fait choisir au joueur une borne qui respecte une condition.
     *
     * @param vue    interface de saisie
     * @param invite question posée
     * @param valide condition à respecter
     * @param erreur message si la borne ne convient pas
     * @return la borne choisie
     */
    public Borne demanderBorne(Vue vue, String invite, Predicate<Borne> valide, String erreur) {
        int numero = vue.demanderNumero(invite, "borne", 1, NB_BORNES,
                n -> valide.test(getBorneByID(n)), erreur);
        return getBorneByID(numero);
    }

    /**
     * Fait choisir une borne où le joueur peut poser une carte.
     *
     * @param vue    interface de saisie
     * @param joueur joueur qui pose
     * @return la borne choisie
     */
    public Borne demanderBorneOuverte(Vue vue, Joueur joueur) {
        return demanderBorne(vue, "Numéro de la borne où jouer la carte (1 à 9)",
                borne -> borne.estOuverte(joueur.getNumero()),
                "Cette borne est pleine ou déjà revendiquée.");
    }

    /**
     * Un joueur est bloqué si aucune carte de sa main n'a de coup légal
     * (limite des Tactiques comprise). Une main vide compte comme un blocage.
     *
     * @param joueur joueur à tester
     * @return true s'il ne peut rien jouer
     */
    public boolean estBloque(Joueur joueur) {
        for (int i = 1; i <= joueur.getTaille(); i++) {
            if (peutJouer(joueur.getCarte(i), joueur)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Le Stratège peut partir d'une borne si le joueur y a une carte et s'il
     * existe une autre borne où la poser.
     *
     * @param depart borne de départ envisagée
     * @param joueur joueur qui joue le Stratège
     * @return true si la borne convient
     */
    public boolean estDepartStratege(Borne depart, Joueur joueur) {
        int numero = joueur.getNumero();
        return depart.estRetirable(numero)
                && existeBorne(autre -> autre != depart && autre.estOuverte(numero));
    }

    /**
     * Valide et exécute une commande, puis passe la main à l'autre joueur.
     *
     * @param cmd commande du joueur courant
     * @param vue interface
     * @return false si le coup est refusé (rien n'a changé)
     * @throws IllegalStateException si ce n'est pas le tour de ce joueur
     */
    public boolean executerCommande(Commande cmd, Vue vue) {
        Objects.requireNonNull(cmd, "Commande absente");
        if (cmd.getJoueur() != joueurAFaireJouer) {
            throw new IllegalStateException("Ce n'est pas le tour du " + cmd.getJoueur());
        }
        if (!cmd.estValide(this)) {
            return false;
        }
        cmd.executer(vue, this);
        numeroTour++;
        joueurAFaireJouer = getAdversaire(joueurAFaireJouer);
        return true;
    }

    /**
     * @param condition condition recherchée
     * @return true si au moins une borne la respecte
     */
    public boolean existeBorne(Predicate<Borne> condition) {
        return listeBornes.stream().anyMatch(condition);
    }

    /**
     * @param joueur joueur concerné
     * @return true s'il reste une borne où il peut poser une carte
     */
    public boolean existeBorneOuverte(Joueur joueur) {
        return existeBorne(borne -> borne.estOuverte(joueur.getNumero()));
    }

    /**
     * Indique si une carte de la main peut être jouée maintenant.
     *
     * @param carte  carte de la main
     * @param joueur son propriétaire
     * @return true si la limite des Tactiques est respectée et qu'un coup existe
     */
    public boolean peutJouer(Carte carte, Joueur joueur) {
        if (carte.estTactique() && !peutJouerTactique(joueur)) {
            return false;
        }
        return carte.aUnCoupPossible(this, joueur);
    }

    /**
     * Un joueur ne peut jamais avoir plus d'une Tactique d'avance.
     *
     * @param joueur joueur concerné
     * @return true s'il peut jouer une Tactique
     */
    public boolean peutJouerTactique(Joueur joueur) {
        return joueur.getNbTactiquesJouees() <= getAdversaire(joueur).getNbTactiquesJouees();
    }

    /**
     * Si la borne est complète des deux côtés, désigne son vainqueur et la lui
     * attribue. Sinon ne fait rien.
     *
     * @param vue        interface pour annoncer le résultat
     * @param indexBorne numéro de borne, de 1 à 9
     */
    public void revendiquerBorne(Vue vue, int indexBorne) {
        Borne borne = getBorneByID(indexBorne);
        if (!borne.estRevendicable()) {
            return;
        }
        int vainqueur = borne.revendiquer();
        borne.setProprietaire(getJoueurByInt(vainqueur));
        vue.say("Borne n°" + indexBorne + " : revendiquée par le joueur " + vainqueur);
    }

    /**
     * Cherche un vainqueur : 3 bornes côte à côte, puis 5 bornes au total.
     *
     * @param vue interface pour annoncer la victoire
     * @return true si la partie est gagnée
     */
    public boolean verifierFinPartie(Vue vue) {
        for (int i = 1; i <= NB_BORNES - 2; i++) {
            int proprietaire = getBorneByID(i).getNumeroProprietaire();
            if (proprietaire != 0
                    && proprietaire == getBorneByID(i + 1).getNumeroProprietaire()
                    && proprietaire == getBorneByID(i + 2).getNumeroProprietaire()) {
                vue.say("\nVictoire ! Le joueur " + proprietaire + " possède 3 bornes côte à côte !");
                return true;
            }
        }

        int[] nbBornes = new int[3];
        for (Borne borne : listeBornes) {
            nbBornes[borne.getNumeroProprietaire()]++;
        }
        for (int joueur = 1; joueur <= 2; joueur++) {
            if (nbBornes[joueur] >= 5) {
                vue.say("\nVictoire ! Le joueur " + joueur + " possède 5 bornes !");
                return true;
            }
        }
        return false;
    }

    /**
     * Fabrique les cartes d'une plage d'identifiants et les met dans une pioche.
     *
     * @param pioche  pioche à remplir
     * @param premier premier identifiant
     * @param dernier dernier identifiant
     */
    private void remplirPioche(TasDeCartes pioche, int premier, int dernier) {
        for (int id = premier; id <= dernier; id++) {
            pioche.ajouterCarteHaut(fabrique.creerCarte(id));
        }
    }
}
