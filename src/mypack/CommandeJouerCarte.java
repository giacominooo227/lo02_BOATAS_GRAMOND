package mypack;

import java.util.Objects;

/**
 * Commande "jouer une carte de sa main".
 */
public class CommandeJouerCarte implements Commande {

    private final Carte carteAJouer;
    private final Cible cible;
    private final Joueur joueur;

    /**
     * Construit la commande.
     *
     * @param joueur      joueur qui joue
     * @param carteAJouer carte choisie dans sa main
     * @param cible       cibles choisies
     * @throws NullPointerException si un argument est null
     */
    public CommandeJouerCarte(Joueur joueur, Carte carteAJouer, Cible cible) {
        this.joueur = Objects.requireNonNull(joueur, "Commande sans joueur");
        this.carteAJouer = Objects.requireNonNull(carteAJouer, "Commande sans carte");
        this.cible = Objects.requireNonNull(cible, "Commande sans cible");
    }

    /**
     * @return la borne de départ, ou null
     */
    @Override
    public Borne getBorneActuelle() {
        return cible.getBorneActuelle();
    }

    /**
     * @return la borne de destination, ou null
     */
    @Override
    public Borne getBorneDest() {
        return cible.getBorneDest();
    }

    /**
     * @return la carte jouée
     */
    @Override
    public Carte getCarte() {
        return carteAJouer;
    }

    /**
     * @return la carte visée, ou null
     */
    @Override
    public Carte getCarteVisee() {
        return cible.getCarteVisee();
    }

    /**
     * @return la cible complète
     */
    @Override
    public Cible getCible() {
        return cible;
    }

    /**
     * Décrit le coup en une ligne : la carte jouée, puis la carte visée et sa
     * borne, puis la borne de destination.
     * Exemples : "Rouge 7 vers la borne 3", "Banshee sur Bleu 3 (borne 4)".
     *
     * @return le texte du coup
     */
    @Override
    public String getDescription() {
        String description = carteAJouer.getNomCourt();
        if (cible.getCarteVisee() != null) {
            description += " sur " + cible.getCarteVisee().getNomCourt()
                    + " (borne " + cible.getBorneActuelle().getIdBorne() + ")";
        }
        if (cible.getBorneDest() != null) {
            description += " vers la borne " + cible.getBorneDest().getIdBorne();
        }
        return description;
    }

    /**
     * @return le joueur qui joue
     */
    @Override
    public Joueur getJoueur() {
        return joueur;
    }

    /**
     * @return le numéro du joueur qui joue
     */
    @Override
    public int getNumeroJoueur() {
        return joueur.getNumero();
    }

    /**
     * Applique les règles du mode de jeu.
     * <ul>
     * <li>Mode 1 : pas de carte Tactique, et la carte doit être jouable.</li>
     * <li>Mode 2 : une carte Tactique est refusée si le joueur a déjà une
     * Tactique d'avance. Les cartes Clan ne sont pas concernées.</li>
     * </ul>
     *
     * @param partie partie en cours
     * @return true si la commande est légale
     * @throws IllegalStateException si le mode de jeu est inconnu
     */
    @Override
    public Boolean estValide(Partie partie) {
        Objects.requireNonNull(partie, "Partie absente");
        switch (partie.getModeDeJeu()) {
            case Partie.MODE_STANDARD:
                return !carteAJouer.estTactique() && carteAJouer.estJouable(this);

            case Partie.MODE_TACTIQUE:
                if (carteAJouer.estTactique() && !partie.peutJouerTactique(joueur)) {
                    return false;
                }
                return carteAJouer.estJouable(this);

            default:
                throw new IllegalStateException("Mode de jeu inconnu : " + partie.getModeDeJeu());
        }
    }

    /**
     * Exécute la carte et, si c'est une Tactique, l'ajoute au compteur du joueur.
     *
     * @param vue    interface
     * @param partie partie en cours
     */
    @Override
    public void executer(Vue vue, Partie partie) {
        carteAJouer.executer(vue, this, partie);
        if (carteAJouer.estTactique()) {
            joueur.enregistrerTactique();
        }
    }
}
