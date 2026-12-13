package mypack;

public enum EffetTactique {
    CHASSEUR_DE_PRIMES,STRATEGE,BANSHEE,TRAITRE;

    private EffetTactique() {
    }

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
            default:
                return "";
        }
    }

    public String getEffetToString() {
        switch (this) {
            case CHASSEUR_DE_PRIMES:
                return "Piochez 3 cartes, prenez 1 carte, reposez les 2 autres.";
            case STRATEGE:
                return "Prenez une de vos cartes et changez la de borne.";
            case BANSHEE:
                return "Défaussez une carte de l'adversaire.";
            case TRAITRE:
                return "Prenez une carte de l'adversaire et placez la sur une de vos bornes.";
            default:
                return "";
        }
    }
}

