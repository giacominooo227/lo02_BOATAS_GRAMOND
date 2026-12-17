package mypack;

/**
 * Les deux pioches du jeu.
 */
public enum TypePioche {
    CLAN, TACTIQUE;

    /**
     * @return le nom affiché de la pioche
     */
    @Override
    public String toString() {
        switch (this) {
            case CLAN:
                return "pioche de cartes Clan";
            case TACTIQUE:
                return "pioche de cartes Tactiques";
            default:
                return name();
        }
    }
}

