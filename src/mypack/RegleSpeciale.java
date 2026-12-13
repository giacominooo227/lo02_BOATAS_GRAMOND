package mypack;

public enum RegleSpeciale {
    COLIN_MAILLARD,COMBAT_DE_BOUE;

    private RegleSpeciale() {
    }

    public String toString() {
        switch (this) {
            case COLIN_MAILLARD:
                return "Colin Maillard";
            case COMBAT_DE_BOUE:
                return "Combat de boue";
            default:
                return "";
        }
    }

    public String getRegleToString() {
        switch (this) {
            case COLIN_MAILLARD:
                return "Le gagnant de la borne est celui avec la somme la plus élevée";
            case COMBAT_DE_BOUE:
                return "La borne peut accueillir 4 cartes par côté au lieu de 3";
            default:
                return "";
        }
    }

    public boolean estJouable(Joueur joueur) {
        boolean result = false;
        switch (this) {
            default: result = true;
            break;
        }
        return result;
    }
}
