package mypack;

public enum TypeTroupe {
    JOKER(1, 9), PORTE_BOUCLIER(1, 3), ESPION(7, 7);

    private final int minValue;
    private final int maxValue;

    private TypeTroupe(int min, int max) {
        this.minValue = min;
        this.maxValue = max;
    }

    public Couleur resoudreCouleur() {
        switch (this) {
            case JOKER:
                return Couleur.NEUTRE;
            case PORTE_BOUCLIER:
                return Couleur.ROUGE;
            case ESPION:
                return Couleur.BLEU;
            default:
                throw new IllegalStateException("Type de troupe inconnu : " + this);
        }
    }

    public int resoudreValeur(int valeurChoisie) {
        switch (this) {
            case JOKER:
            case PORTE_BOUCLIER:
                if (valeurChoisie < minValue || valeurChoisie > maxValue) {
                    throw new IllegalArgumentException(
                        this + " accepte une valeur entre " + minValue + " et " + maxValue);
                }
                return valeurChoisie;
            case ESPION:
                // Valeur fixe, car min == max
                return minValue;
            default:
                throw new IllegalStateException("Type de troupe inconnu : " + this);
        }
    }
    public int getMinValue() {
        return minValue;
    }

    public int getMaxValue() {
        return maxValue;
    }

    public boolean estJouable(Joueur joueur) {
        boolean result = false;
        switch (this) {
            case JOKER: if (!joueur.playedJoker()) {result = true;}
            default: result = true;
            break;
        }
        return result;
    }
}