package mypack;

/**
 * Les six couleurs de clan, plus NEUTRE pour les troupes d'élite non résolues.
 * L'ordre des six premières est utilisé par la fabrique de cartes.
 */
public enum Couleur {
    ROUGE, ORANGE, JAUNE, VERT, BLEU, VIOLET, NEUTRE;

    /**
     * Nom affiché, avec seulement la première lettre en majuscule.
     *
     * @return par exemple "Rouge"
     */
    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}

