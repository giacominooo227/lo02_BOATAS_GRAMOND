package mypack;

import java.util.List;
import java.util.Objects;

/**
 * Troupe d'élite (Joker, Espion, Porte-bouclier) : une carte Tactique qui se pose
 * comme une carte Clan après avoir choisi sa couleur et éventuellement sa valeur.
 */
public class TroupeElite extends CarteClan {

    private static final long serialVersionUID = 1L;

    private boolean resolue;
    private final TypeTroupe type;

    /**
     * Construit une troupe d'élite non encore résolue.
     *
     * @param id      identifiant unique
     * @param couleur couleur initiale (NEUTRE)
     * @param valeur  valeur initiale
     * @param type    type de troupe
     * @throws NullPointerException si le type est null
     */
    public TroupeElite(int id, Couleur couleur, int valeur, TypeTroupe type) {
        super(id, couleur, valeur);
        this.type = Objects.requireNonNull(type, "Le type d'une troupe d'élite est obligatoire");
        this.resolue = false;
    }

    /**
     * Nom court avec la couleur et la valeur actuelles, par exemple
     * "Joker (Rouge 5)".
     *
     * @return le nom court
     */
    @Override
    public String getNomCourt() {
        return type + " (" + couleur + " " + valeur + ")";
    }

    /**
     * Type de la troupe.
     *
     * @return JOKER, ESPION ou PORTE_BOUCLIER
     */
    public TypeTroupe getType() {
        return type;
    }

    /**
     * Fixe la couleur choisie par le joueur.
     *
     * @param toSet une des six couleurs de clan
     * @throws IllegalArgumentException si la couleur est null ou NEUTRE
     */
    public void setCouleur(Couleur toSet) {
        if (toSet == null || toSet == Couleur.NEUTRE) {
            throw new IllegalArgumentException("Couleur invalide pour une troupe d'élite : " + toSet);
        }
        this.couleur = toSet;
    }

    /**
     * Fixe la valeur choisie par le joueur, en respectant les bornes du type.
     *
     * @param toSet valeur choisie (ignorée pour l'Espion, qui vaut toujours 7)
     * @throws IllegalArgumentException si la valeur est interdite pour ce type
     */
    public void setValeur(int toSet) {
        this.valeur = type.resoudreValeur(toSet);
    }

    /**
     * Délègue la vérification au type de troupe.
     *
     * @param cmd commande à vérifier
     * @return true si le coup est légal
     */
    @Override
    public Boolean estJouable(Commande cmd) {
        return type.estJouable(cmd);
    }

    /**
     * Une troupe d'élite compte dans la limite des Tactiques.
     *
     * @return true
     */
    @Override
    public Boolean estTactique() {
        return true;
    }

    /**
     * Pose la troupe comme une carte Clan, la marque comme résolue et note
     * qu'un Joker a été joué le cas échéant.
     *
     * @param vue    non utilisée
     * @param cmd    commande validée
     * @param partie partie en cours
     */
    @Override
    public void executer(Vue vue, Commande cmd, Partie partie) {
        super.executer(vue, cmd, partie);
        resolue = true;
        if (type == TypeTroupe.JOKER) {
            cmd.getJoueur().enregistrerJoker();
        }
    }

    /**
     * Délègue au type, qui connaît la limite du Joker.
     *
     * @param partie partie en cours
     * @param joueur joueur qui jouerait la carte
     * @return une cible par borne disponible, ou rien si le Joker est déjà joué
     */
    @Override
    public List<Cible> genererCibles(Partie partie, Joueur joueur) {
        return type.genererCibles(partie, joueur);
    }

    /**
     * Délègue au type la saisie de la borne, de la couleur et de la valeur.
     *
     * @param vue    interface de saisie
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return la cible choisie
     */
    @Override
    public Cible instructionsSupplementaires(Vue vue, Partie partie, Joueur joueur) {
        return type.instructionsSupplementaires(vue, partie, joueur, this);
    }

    /**
     * Rétablit une troupe déjà posée lors du chargement d'une sauvegarde.
     *
     * @param couleurSauvee couleur choisie à la pose
     * @param valeurSauvee  valeur choisie à la pose
     * @throws IllegalArgumentException si la couleur ou la valeur est invalide
     */
    public void restaurer(Couleur couleurSauvee, int valeurSauvee) {
        setCouleur(couleurSauvee);
        setValeur(valeurSauvee);
        resolue = true;
    }

    /**
     * Avant d'être posée : "Joker (couleur au choix, valeur 1 à 9)".
     * Après : "Joker (Rouge 5)".
     *
     * @return la description de la troupe
     */
    @Override
    public String toString() {
        return type + " (" + (resolue ? couleur + " " + valeur : type.getDescription()) + ")";
    }
}
