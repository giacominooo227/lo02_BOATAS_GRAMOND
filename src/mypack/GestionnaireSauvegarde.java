package mypack;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Écriture et lecture des sauvegardes de Schotten Totten.
 * <p>
 * Une sauvegarde est un fichier {@code .ser} qui contient un seul objet :
 * un {@link EtatPartie}. Les fichiers sont rangés dans un dossier
 * ("sauvegardes" par défaut).
 */
public class GestionnaireSauvegarde {

    public static final String DOSSIER_PAR_DEFAUT = "sauvegardes";
    public static final String EXTENSION = ".ser";
    private static final int PROFONDEUR_MAX = 50;
    private static final int TAILLE_TABLEAU_MAX = 100000;

    private final Path dossier;

    /**
     * Gestionnaire qui range les sauvegardes dans le dossier "sauvegardes".
     */
    public GestionnaireSauvegarde() {
        this(Paths.get(DOSSIER_PAR_DEFAUT));
    }

    /**
     * Gestionnaire qui range les sauvegardes dans un dossier choisi.
     *
     * @param dossier dossier des sauvegardes (créé à la première sauvegarde)
     * @throws NullPointerException si le dossier est null
     */
    public GestionnaireSauvegarde(Path dossier) {
        this.dossier = Objects.requireNonNull(dossier, "Dossier de sauvegarde absent");
    }

    /**
     * Chemin complet d'une sauvegarde. Le nom ne doit contenir que des lettres,
     * des chiffres, des espaces, des tirets et des tirets bas (pas de chemin) ;
     * l'extension .ser est ajoutée si besoin.
     *
     * @param nom nom saisi par le joueur
     * @return le chemin du fichier
     * @throws IllegalArgumentException si le nom est vide ou contient d'autres caractères
     */
    public Path cheminDe(String nom) {
        String propre = Objects.requireNonNull(nom, "Nom de sauvegarde absent").trim();
        if (propre.endsWith(EXTENSION)) {
            propre = propre.substring(0, propre.length() - EXTENSION.length());
        }
        if (!propre.matches("[\\p{L}\\p{N}_ -]+")) {
            throw new IllegalArgumentException("Nom de sauvegarde invalide (lettres, chiffres, espaces, - et _ "
                    + "seulement) : \"" + nom + "\"");
        }
        return dossier.resolve(propre + EXTENSION);
    }

    /**
     * Relit un fichier de sauvegarde. Le contenu est filtré : seules les classes
     * de mypack, java.util et java.lang sont acceptées, pour qu'un fichier
     * piégé ne puisse pas faire créer d'autres objets.
     *
     * @param nom nom de la sauvegarde
     * @return l'état de partie lu
     * @throws IOException            si le fichier est absent, illisible, incompatible ou refusé
     * @throws ClassNotFoundException si le fichier cite une classe inconnue
     * @throws IllegalArgumentException si le nom est invalide
     */
    public EtatPartie charger(String nom) throws IOException, ClassNotFoundException {
        Path chemin = cheminDe(nom);
        try (ObjectInputStream entree = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(chemin)))) {
            entree.setObjectInputFilter(GestionnaireSauvegarde::filtrer);
            Object lu = entree.readObject();
            if (!(lu instanceof EtatPartie)) {
                throw new InvalidObjectException("Le fichier ne contient pas une partie sauvegardée");
            }
            return (EtatPartie) lu;
        }
    }

    /**
     * @param nom nom de la sauvegarde
     * @return true si le fichier existe déjà
     * @throws IllegalArgumentException si le nom est invalide
     */
    public boolean existe(String nom) {
        return Files.exists(cheminDe(nom));
    }

    /**
     * Filtre de désérialisation : refuse toute classe hors de mypack, java.util
     * et java.lang, ainsi que les structures trop profondes ou trop grandes.
     *
     * @param info information sur l'objet en cours de lecture
     * @return ALLOWED, REJECTED ou UNDECIDED
     */
    private static ObjectInputFilter.Status filtrer(ObjectInputFilter.FilterInfo info) {
        if (info.depth() > PROFONDEUR_MAX || info.arrayLength() > TAILLE_TABLEAU_MAX) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> classe = info.serialClass();
        if (classe == null) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        while (classe.isArray()) {
            classe = classe.getComponentType();
        }
        if (classe.isPrimitive()) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        String nom = classe.getName();
        if (nom.startsWith("mypack.") || nom.startsWith("java.util.") || nom.startsWith("java.lang.")) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }

    /**
     * Noms des sauvegardes existantes, triés, sans l'extension.
     *
     * @return la liste des noms (vide si le dossier n'existe pas encore)
     * @throws IOException si le dossier est illisible
     */
    public List<String> listerSauvegardes() throws IOException {
        if (!Files.isDirectory(dossier)) {
            return Collections.emptyList();
        }
        List<String> noms = new ArrayList<>();
        try (Stream<Path> fichiers = Files.list(dossier)) {
            fichiers.forEach(fichier -> {
                String nom = fichier.getFileName().toString();
                if (nom.endsWith(EXTENSION)) {
                    noms.add(nom.substring(0, nom.length() - EXTENSION.length()));
                }
            });
        }
        Collections.sort(noms);
        return noms;
    }

    /**
     * Enregistre un état de partie dans un fichier .ser. L'écriture se fait
     * d'abord dans un fichier temporaire, puis le fichier final est remplacé :
     * une sauvegarde existante n'est jamais laissée à moitié écrite.
     *
     * @param etat état de partie à enregistrer
     * @param nom  nom de la sauvegarde
     * @throws IOException              si l'écriture échoue
     * @throws IllegalArgumentException si le nom est invalide
     */
    public void sauvegarder(EtatPartie etat, String nom) throws IOException {
        Objects.requireNonNull(etat, "Etat de partie absent");
        Path chemin = cheminDe(nom);
        Files.createDirectories(dossier);
        Path temporaire = chemin.resolveSibling(chemin.getFileName() + ".tmp");
        try (ObjectOutputStream sortie = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temporaire)))) {
            sortie.writeObject(etat);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(temporaire);
            throw e;
        }
        Files.move(temporaire, chemin, StandardCopyOption.REPLACE_EXISTING);
    }
}
