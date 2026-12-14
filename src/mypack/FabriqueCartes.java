package mypack;

/**
 * Fabrique de cartes à partir d'un identifiant.
 */
public interface FabriqueCartes {

    /**
     * @param id identifiant de la carte
     * @return la carte correspondante
     */
    Carte creerCarte(int id);
}
