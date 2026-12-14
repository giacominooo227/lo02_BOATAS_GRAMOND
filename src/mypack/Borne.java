package mypack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Une des neuf bornes. Elle porte les cartes des deux joueurs, une éventuelle
 * règle spéciale et son propriétaire.
 * <p>
 * Convention : les numéros de joueur, de borne et de carte commencent à 1.
 * La conversion vers les indices des listes (à partir de 0) se fait uniquement
 * à l'intérieur des méthodes d'accès.
 */
public class Borne {

    public static final int CAPACITE_BOUE = 4;
    public static final int CAPACITE_STANDARD = 3;

    private static long compteurAjouts = 0;

    private final List<Carte> cartesJ1;
    private final List<Carte> cartesJ2;
    private long dernierAjoutJ1;
    private long dernierAjoutJ2;
    private final int idBorne;
    private int maxSideCapacity;
    private Joueur proprietaire;
    private Carte regleSpeciale;

    /**
     * Construit une borne vide et libre, de capacité 3.
     *
     * @param idBorne numéro de la borne, de 1 à 9
     * @throws IllegalArgumentException si le numéro est hors limites
     */
    public Borne(int idBorne) {
        if (idBorne < 1 || idBorne > Partie.NB_BORNES) {
            throw new IllegalArgumentException("Numéro de borne invalide : " + idBorne);
        }
        this.idBorne = idBorne;
        this.cartesJ1 = new ArrayList<>();
        this.cartesJ2 = new ArrayList<>();
        this.regleSpeciale = null;
        this.proprietaire = null;
        this.maxSideCapacity = CAPACITE_STANDARD;
    }

    /**
     * Représentation texte de la borne : propriétaire, règle spéciale et cartes
     * des deux côtés, numérotées à partir de 1. Pas de saut de ligne final.
     *
     * @return trois lignes de texte
     */
    public String getBorneToString() {
        String etat = isOwned() ? "revendiquée par le joueur " + getNumeroProprietaire() : "libre";
        String regle = "";
        if (regleSpeciale != null) {
            regle = " - " + ((CarteCDB) regleSpeciale).getRegleSpeciale();
        }
        return "Borne " + idBorne + " [" + etat + "]" + regle + "\n"
                + "  J1 : " + coteToString(1) + "\n"
                + "  J2 : " + coteToString(2);
    }

    /**
     * Carte située d'un côté de la borne.
     *
     * @param joueur numéro du joueur (1 ou 2)
     * @param numero numéro de la carte sur ce côté, à partir de 1
     * @return la carte
     * @throws IllegalArgumentException si le joueur ou le numéro est invalide
     */
    public Carte getCardBySideAndID(int joueur, int numero) {
        List<Carte> cote = coteDe(joueur);
        if (numero < 1 || numero > cote.size()) {
            throw new IllegalArgumentException("Borne " + idBorne + " : pas de carte n°" + numero
                    + " du côté du joueur " + joueur);
        }
        return cote.get(numero - 1);
    }

    /**
     * Cartes d'un côté, en lecture seule.
     *
     * @param joueur numéro du joueur
     * @return la liste non modifiable des cartes
     */
    public List<Carte> getCartes(int joueur) {
        return Collections.unmodifiableList(coteDe(joueur));
    }

    /**
     * @return le numéro de la borne (1 à 9)
     */
    public int getIdBorne() {
        return idBorne;
    }

    /**
     * @return le nombre maximal de cartes par côté (3 ou 4)
     */
    public int getMaxSideCapacity() {
        return maxSideCapacity;
    }

    /**
     * Numéro du propriétaire, pratique pour les comparaisons : évite de tester
     * null partout.
     *
     * @return 1, 2, ou 0 si la borne est libre
     */
    public int getNumeroProprietaire() {
        return proprietaire == null ? 0 : proprietaire.getNumero();
    }

    /**
     * @return le propriétaire, ou null
     */
    public Joueur getProprietaire() {
        return proprietaire;
    }

    /**
     * @return la carte de mode de combat posée sur la borne, ou null
     */
    public Carte getRegleSpeciale() {
        return regleSpeciale;
    }

    /**
     * Nombre de cartes d'un côté.
     *
     * @param joueur numéro du joueur
     * @return le nombre de cartes
     */
    public int getSideSize(int joueur) {
        return coteDe(joueur).size();
    }

    /**
     * Change la capacité de la borne.
     *
     * @param maxSideCapacity 3 ou 4
     * @throws IllegalArgumentException pour toute autre valeur
     */
    public void setMaxSideCapacity(int maxSideCapacity) {
        if (maxSideCapacity != CAPACITE_STANDARD && maxSideCapacity != CAPACITE_BOUE) {
            throw new IllegalArgumentException("Capacité de borne invalide : " + maxSideCapacity);
        }
        this.maxSideCapacity = maxSideCapacity;
    }

    /**
     * Donne la borne à un joueur. Une borne ne change plus de main ensuite.
     *
     * @param proprietaire vainqueur de la borne
     * @throws IllegalStateException si la borne est déjà revendiquée
     */
    public void setProprietaire(Joueur proprietaire) {
        Objects.requireNonNull(proprietaire, "Propriétaire absent");
        if (isOwned()) {
            throw new IllegalStateException("La borne " + idBorne + " est déjà revendiquée");
        }
        this.proprietaire = proprietaire;
    }

    /**
     * Pose (ou remplace) la règle spéciale et ajuste la capacité en conséquence.
     * Si la capacité redescend à 3, les côtés qui ont 4 cartes les gardent.
     *
     * @param regleSpeciale une CarteCDB, ou null pour retirer la règle
     * @throws IllegalArgumentException si la carte n'est pas une CarteCDB
     * @throws IllegalStateException    si la borne est déjà revendiquée
     */
    public void setRegleSpeciale(Carte regleSpeciale) {
        if (isOwned()) {
            throw new IllegalStateException("Borne " + idBorne + " revendiquée : sa règle ne change plus");
        }
        if (regleSpeciale == null) {
            this.regleSpeciale = null;
            setMaxSideCapacity(CAPACITE_STANDARD);
            return;
        }
        if (!(regleSpeciale instanceof CarteCDB)) {
            throw new IllegalArgumentException("Seule une carte de mode de combat peut être une règle : "
                    + regleSpeciale);
        }
        this.regleSpeciale = regleSpeciale;
        setMaxSideCapacity(((CarteCDB) regleSpeciale).getRegleSpeciale().getCapacite());
    }

    /**
     * Ajoute une carte d'un côté et mémorise le moment de l'ajout, qui sert à
     * départager les égalités.
     *
     * @param joueur numéro du joueur
     * @param carte  carte Clan ou troupe d'élite
     * @throws IllegalArgumentException si la carte n'est pas posable
     * @throws IllegalStateException    si la borne est revendiquée ou le côté plein
     */
    public void addCarte(int joueur, Carte carte) {
        Objects.requireNonNull(carte, "Impossible de poser une carte null");
        if (!(carte instanceof CarteClan)) {
            throw new IllegalArgumentException("Cette carte ne se pose pas sur un côté : " + carte);
        }
        if (isOwned()) {
            throw new IllegalStateException("La borne " + idBorne + " est déjà revendiquée");
        }
        if (isFull(joueur)) {
            throw new IllegalStateException("Borne " + idBorne + " pleine pour le joueur " + joueur);
        }
        coteDe(joueur).add(carte);
        compteurAjouts++;
        if (joueur == 1) {
            dernierAjoutJ1 = compteurAjouts;
        } else {
            dernierAjoutJ2 = compteurAjouts;
        }
    }

    /**
     * Indique si une carte précise est du côté d'un joueur.
     *
     * @param joueur    numéro du joueur
     * @param toLookFor carte recherchée (comparaison par identité)
     * @return true si la carte y est
     */
    public boolean areYouThere(int joueur, Carte toLookFor) {
        for (Carte carte : coteDe(joueur)) {
            if (carte == toLookFor) {
                return true;
            }
        }
        return false;
    }

    /**
     * Bonus de la combinaison formée par trois cartes :
     * suite couleur 400, brelan 300, couleur 200, suite 100, somme simple 0.
     *
     * @param trio exactement trois cartes
     * @return le bonus
     */
    public int checkForCombination(List<Carte> trio) {
        boolean memeCouleur = checkForSameColor(trio);
        boolean suite = checkForSuite(trio);
        boolean memeValeur = trio.get(0).getValeur() == trio.get(1).getValeur()
                && trio.get(0).getValeur() == trio.get(2).getValeur();

        if (memeCouleur && suite) {
            return 400;
        } else if (memeValeur) {
            return 300;
        } else if (memeCouleur) {
            return 200;
        } else if (suite) {
            return 100;
        }
        return 0;
    }

    /**
     * Indique si les trois cartes ont la même couleur.
     *
     * @param trio exactement trois cartes
     * @return true pour une couleur
     */
    public boolean checkForSameColor(List<Carte> trio) {
        return trio.get(0).getCouleur() == trio.get(1).getCouleur()
                && trio.get(0).getCouleur() == trio.get(2).getCouleur();
    }

    /**
     * Indique si les trois valeurs se suivent, dans n'importe quel ordre de pose.
     *
     * @param trio exactement trois cartes
     * @return true pour une suite
     */
    public boolean checkForSuite(List<Carte> trio) {
        int[] valeurs = {trio.get(0).getValeur(), trio.get(1).getValeur(), trio.get(2).getValeur()};
        Arrays.sort(valeurs);
        return valeurs[0] + 1 == valeurs[1] && valeurs[1] + 1 == valeurs[2];
    }

    /**
     * Liste interne d'un côté. C'est le seul endroit qui traduit un numéro de
     * joueur en liste.
     *
     * @param joueur 1 ou 2
     * @return la liste modifiable
     * @throws IllegalArgumentException pour tout autre numéro
     */
    private List<Carte> coteDe(int joueur) {
        switch (joueur) {
            case 1:
                return cartesJ1;
            case 2:
                return cartesJ2;
            default:
                throw new IllegalArgumentException("Numéro de joueur invalide : " + joueur);
        }
    }

    /**
     * Cartes d'un côté sur une ligne : "(1) Rouge 7   (2) Bleu 3", ou "-".
     *
     * @param joueur numéro du joueur
     * @return la ligne
     */
    private String coteToString(int joueur) {
        List<Carte> cote = coteDe(joueur);
        if (cote.isEmpty()) {
            return "-";
        }
        String result = "";
        for (int i = 0; i < cote.size(); i++) {
            result += (i > 0 ? "   " : "") + "(" + (i + 1) + ") " + cote.get(i);
        }
        return result;
    }

    /**
     * Compare deux scores. En cas d'égalité, le joueur qui a complété son côté
     * en premier (dernière carte posée le plus tôt) l'emporte.
     *
     * @param scoreJ1 score du joueur 1
     * @param scoreJ2 score du joueur 2
     * @return 1 ou 2
     */
    public int designerVainqueur(int scoreJ1, int scoreJ2) {
        if (scoreJ1 > scoreJ2) {
            return 1;
        }
        if (scoreJ2 > scoreJ1) {
            return 2;
        }
        return dernierAjoutJ1 < dernierAjoutJ2 ? 1 : 2;
    }

    /**
     * Indique si un joueur peut encore poser une carte ici.
     *
     * @param joueur numéro du joueur
     * @return true si la borne est libre et son côté non plein
     */
    public boolean estOuverte(int joueur) {
        return !isOwned() && !isFull(joueur);
    }

    /**
     * Indique si une ruse peut retirer une carte de ce côté.
     *
     * @param joueur propriétaire des cartes
     * @return true si la borne est libre et le côté non vide
     */
    public boolean estRetirable(int joueur) {
        return !isOwned() && !isEmpty(joueur);
    }

    /**
     * @return true si la borne est libre et que les deux côtés sont complets
     */
    public boolean estRevendicable() {
        return !isOwned() && isFull(1) && isFull(2);
    }

    /**
     * @param joueur numéro du joueur
     * @return true si ce côté n'a aucune carte
     */
    public boolean isEmpty(int joueur) {
        return coteDe(joueur).isEmpty();
    }

    /**
     * @param joueur numéro du joueur
     * @return true si ce côté a atteint la capacité
     */
    public boolean isFull(int joueur) {
        return coteDe(joueur).size() >= maxSideCapacity;
    }

    /**
     * @return true si la borne a un propriétaire
     */
    public boolean isOwned() {
        return proprietaire != null;
    }

    /**
     * Indique si une ruse peut retirer cette carte précise.
     *
     * @param joueur propriétaire de la carte
     * @param carte  carte visée
     * @return true si la borne est libre et contient la carte
     */
    public boolean peutRetirer(int joueur, Carte carte) {
        return !isOwned() && areYouThere(joueur, carte);
    }

    /**
     * Retire une carte d'un côté et la renvoie.
     *
     * @param joueur propriétaire de la carte
     * @param toPick carte à retirer
     * @return la carte retirée
     * @throws IllegalStateException    si la borne est revendiquée
     * @throws IllegalArgumentException si la carte n'est pas de ce côté
     */
    public Carte piocher(int joueur, Carte toPick) {
        if (isOwned()) {
            throw new IllegalStateException("La borne " + idBorne + " est déjà revendiquée");
        }
        if (!areYouThere(joueur, toPick)) {
            throw new IllegalArgumentException("Carte absente de la borne " + idBorne + " : " + toPick);
        }
        coteDe(joueur).remove(toPick);
        return toPick;
    }

    /**
     * Désigne le vainqueur d'une borne complète, selon sa règle spéciale s'il y
     * en a une, sinon selon la combinaison puis la somme.
     *
     * @return 1 ou 2
     * @throws IllegalStateException si la borne n'est pas revendicable
     */
    public int revendiquer() {
        if (!estRevendicable()) {
            throw new IllegalStateException("La borne " + idBorne + " n'est pas revendicable");
        }
        if (regleSpeciale != null) {
            return regleSpeciale.revendiquer(this);
        }
        return designerVainqueur(scoreMeilleurTriplet(1), scoreMeilleurTriplet(2));
    }

    /**
     * Score du meilleur groupe de trois cartes d'un côté. Avec trois cartes il
     * n'y en a qu'un ; avec quatre (Combat de boue) on teste les quatre.
     *
     * @param joueur numéro du joueur
     * @return le meilleur score (bonus + somme)
     * @throws IllegalStateException s'il y a moins de trois cartes
     */
    public int scoreMeilleurTriplet(int joueur) {
        List<Carte> cote = coteDe(joueur);
        if (cote.size() < 3) {
            throw new IllegalStateException("Borne " + idBorne + " : il faut au moins 3 cartes pour compter");
        }
        int max = 0;
        for (int a = 0; a < cote.size(); a++) {
            for (int b = a + 1; b < cote.size(); b++) {
                for (int c = b + 1; c < cote.size(); c++) {
                    max = Math.max(max, scoreTriplet(Arrays.asList(cote.get(a), cote.get(b), cote.get(c))));
                }
            }
        }
        return max;
    }

    /**
     * Score d'un groupe de trois cartes.
     *
     * @param trio exactement trois cartes
     * @return somme des valeurs plus bonus de combinaison
     */
    private int scoreTriplet(List<Carte> trio) {
        int somme = trio.get(0).getValeur() + trio.get(1).getValeur() + trio.get(2).getValeur();
        return somme + checkForCombination(trio);
    }

    /**
     * Somme des trois plus fortes valeurs d'un côté, sans combinaisons
     * (Colin-Maillard).
     *
     * @param joueur numéro du joueur
     * @return la somme
     * @throws IllegalStateException s'il y a moins de trois cartes
     */
    public int sommeMeilleuresCartes(int joueur) {
        List<Integer> valeurs = new ArrayList<>();
        for (Carte carte : coteDe(joueur)) {
            valeurs.add(carte.getValeur());
        }
        if (valeurs.size() < 3) {
            throw new IllegalStateException("Borne " + idBorne + " : il faut au moins 3 cartes pour compter");
        }
        valeurs.sort(Collections.reverseOrder());
        return valeurs.get(0) + valeurs.get(1) + valeurs.get(2);
    }
}
