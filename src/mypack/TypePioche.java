package mypack;
public enum TypePioche {
    CLAN,
    TACTIQUE;
    public String toString() {
        switch (this) {
            case CLAN:
                return "Pioche de cartes clan";
            case TACTIQUE:
                return "Pioche de cartes tactiques";
            default:
                return "";
        }
    }
}
