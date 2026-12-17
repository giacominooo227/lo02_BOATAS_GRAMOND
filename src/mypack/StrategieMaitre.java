package mypack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Algorithme du mode {@link TypeAI#MAITRE}.
 * <p>
 * <b>À TITRE D'EXPÉRIENCE</b> : cette heuristique est un essai, sans garantie
 * de force. Elle ne triche pas : elle ne lit que sa propre main, le plateau et
 * la défausse. Les cartes inconnues sont celles qu'elle n'a pas vues (pioches
 * et main de l'adversaire).
 * <p>
 * Principe :
 * <ol>
 * <li>Énumérer tous les coups légaux (y compris chaque couleur et valeur
 * possibles d'une troupe d'élite).</li>
 * <li>Simuler chaque coup sur une copie légère de la ou des bornes touchées.</li>
 * <li>Pour chaque borne libre, estimer la "force espérée" de chaque côté : le
 * score exact si le côté est complet, sinon la moyenne des scores obtenus en
 * complétant avec des cartes inconnues tirées au hasard.</li>
 * <li>En déduire une probabilité de gagner la borne (fonction logistique de la
 * différence de forces) et pondérer par l'importance de la borne (lignes de
 * trois bornes, proximité de la victoire).</li>
 * <li>Jouer le coup qui augmente le plus cette valeur, moins un petit coût pour
 * les cartes Tactiques.</li>
 * </ol>
 */
final class StrategieMaitre {

    private static final double COUT_ELITE = 0.08;
    private static final double COUT_TACTIQUE = 0.05;
    private static final double ECHELLE = 80.0;
    private static final double EPSILON = 1e-9;
    private static final double GAIN_CHASSEUR = 0.10;
    private static final int MAX_TACTIQUES_EN_MAIN = 2;
    private static final int NB_ECHANTILLONS = 60;

    /**
     * Classe utilitaire : pas d'instance.
     */
    private StrategieMaitre() {
    }

    /**
     * Choisit la carte à garder avec le Chasseur de primes : celle dont le
     * meilleur coup est le plus intéressant.
     *
     * @param partie   partie en cours
     * @param joueur   joueur qui choisit
     * @param piochees les cartes piochées
     * @return le numéro de la carte gardée, à partir de 1
     */
    static int choisirCarteAGarder(Partie partie, Joueur joueur, List<Carte> piochees) {
        Analyse analyse = new Analyse(partie, joueur);
        int meilleurIndex = 0;
        double meilleur = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < piochees.size(); i++) {
            double score = analyse.meilleurScoreDe(piochees.get(i), partie, joueur);
            if (score > meilleur) {
                meilleur = score;
                meilleurIndex = i;
            }
        }
        return meilleurIndex + 1;
    }

    /**
     * Choisit la pioche : Tactique tant que la main contient moins de deux
     * cartes Tactiques, Clan sinon. Cela évite de remplir la main de cartes
     * qu'on ne peut plus jouer (risque de blocage).
     *
     * @param partie  partie en cours
     * @param joueur  joueur qui pioche
     * @param options pioches non vides (1 = Clan, 2 = Tactique)
     * @return la pioche choisie
     */
    static int choisirPioche(Partie partie, Joueur joueur, List<Integer> options) {
        int tactiques = 0;
        for (int i = 1; i <= joueur.getTaille(); i++) {
            if (joueur.getCarte(i).estTactique()) {
                tactiques++;
            }
        }
        if (options.contains(2) && tactiques < MAX_TACTIQUES_EN_MAIN) {
            return 2;
        }
        if (options.contains(1)) {
            return 1;
        }
        return options.get(0);
    }

    /**
     * Choisit le meilleur coup légal. En cas d'égalité, tire au hasard.
     *
     * @param partie partie en cours
     * @param joueur joueur qui joue
     * @return la commande choisie, vérifiée mais pas exécutée
     * @throws IllegalStateException si le joueur ne peut rien jouer
     */
    static Commande genererCommande(Partie partie, Joueur joueur) {
        Analyse analyse = new Analyse(partie, joueur);
        List<Coup> meilleurs = new ArrayList<>();
        double meilleur = Double.NEGATIVE_INFINITY;

        for (Carte carte : partie.getCartesJouables(joueur)) {
            for (Cible cible : carte.genererCibles(partie, joueur)) {
                for (Carte variante : analyse.variantes(carte)) {
                    double score = analyse.scoreCoup(carte, cible, variante);
                    if (score > meilleur + EPSILON) {
                        meilleur = score;
                        meilleurs.clear();
                    }
                    if (score >= meilleur - EPSILON) {
                        meilleurs.add(new Coup(carte, cible, variante));
                    }
                }
            }
        }
        if (meilleurs.isEmpty()) {
            throw new IllegalStateException("L'IA Maître du " + joueur + " ne peut rien jouer");
        }

        Coup choix = meilleurs.get(TypeAI.getAlea().nextInt(meilleurs.size()));
        if (choix.carte instanceof TroupeElite) {
            TroupeElite troupe = (TroupeElite) choix.carte;
            troupe.setCouleur(choix.variante.getCouleur());
            troupe.setValeur(choix.variante.getValeur());
        }
        Commande commande = new CommandeJouerCarte(joueur, choix.carte, choix.cible);
        if (!commande.estValide(partie)) {
            throw new IllegalStateException("L'IA Maître a généré une commande invalide : "
                    + commande.getDescription());
        }
        return commande;
    }

    /**
     * Un coup envisagé : la carte, sa cible, et la carte qui représente la
     * troupe d'élite avec la couleur et la valeur essayées (la carte elle-même
     * pour les autres cartes).
     */
    private static final class Coup {
        private final Carte carte;
        private final Cible cible;
        private final Carte variante;

        /**
         * @param carte    carte jouée
         * @param cible    cible choisie
         * @param variante carte représentant la couleur et la valeur essayées
         */
        private Coup(Carte carte, Cible cible, Carte variante) {
            this.carte = carte;
            this.cible = cible;
            this.variante = variante;
        }
    }

    /**
     * Copie légère d'une borne pour simuler un coup : les cartes de chaque
     * côté, la capacité et la règle. Les opérations renvoient une nouvelle copie.
     */
    private static final class Sim {
        private final List<Carte> adv;
        private final int capacite;
        private final List<Carte> moi;
        private final RegleSpeciale regle;

        /**
         * @param moi      cartes du joueur qui simule
         * @param adv      cartes de l'adversaire
         * @param capacite 3 ou 4
         * @param regle    règle spéciale, ou null
         */
        private Sim(List<Carte> moi, List<Carte> adv, int capacite, RegleSpeciale regle) {
            this.moi = moi;
            this.adv = adv;
            this.capacite = capacite;
            this.regle = regle;
        }

        /**
         * @param borne     borne réelle
         * @param numeroMoi numéro du joueur qui simule
         * @return la copie légère de la borne
         */
        private static Sim depuis(Borne borne, int numeroMoi) {
            RegleSpeciale regle = borne.getRegleSpeciale() == null
                    ? null : ((CarteCDB) borne.getRegleSpeciale()).getRegleSpeciale();
            return new Sim(new ArrayList<>(borne.getCartes(numeroMoi)),
                    new ArrayList<>(borne.getCartes(3 - numeroMoi)), borne.getMaxSideCapacity(), regle);
        }

        /**
         * @param cote  true pour mon côté, false pour l'adversaire
         * @param carte carte à ajouter
         * @return la copie avec la carte ajoutée
         */
        private Sim ajouter(boolean cote, Carte carte) {
            List<Carte> mesCartes = new ArrayList<>(moi);
            List<Carte> sesCartes = new ArrayList<>(adv);
            (cote ? mesCartes : sesCartes).add(carte);
            return new Sim(mesCartes, sesCartes, capacite, regle);
        }

        /**
         * @param nouvelle nouvelle règle spéciale (remplace l'ancienne)
         * @return la copie avec la nouvelle règle et sa capacité
         */
        private Sim avecRegle(RegleSpeciale nouvelle) {
            return new Sim(new ArrayList<>(moi), new ArrayList<>(adv), nouvelle.getCapacite(), nouvelle);
        }

        /**
         * @param cote  true pour mon côté, false pour l'adversaire
         * @param carte carte à retirer
         * @return la copie sans la carte
         */
        private Sim retirer(boolean cote, Carte carte) {
            List<Carte> mesCartes = new ArrayList<>(moi);
            List<Carte> sesCartes = new ArrayList<>(adv);
            (cote ? mesCartes : sesCartes).remove(carte);
            return new Sim(mesCartes, sesCartes, capacite, regle);
        }
    }

    /**
     * Les données calculées une fois par décision : cartes inconnues, tirages
     * de complétion, poids des bornes et probabilités de départ.
     */
    private static final class Analyse {
        private final int adversaire;
        private final List<List<List<Carte>>> echantillons = new ArrayList<>();
        private final int moi;
        private final double[] pAvant = new double[Partie.NB_BORNES + 1];
        private final Partie partie;
        private final double[] poids = new double[Partie.NB_BORNES + 1];

        /**
         * Prépare l'analyse du plateau du point de vue d'un joueur.
         *
         * @param partie partie en cours
         * @param joueur joueur qui décide
         */
        private Analyse(Partie partie, Joueur joueur) {
            this.partie = partie;
            this.moi = joueur.getNumero();
            this.adversaire = joueur.getNumeroAdversaire();

            List<Carte> inconnues = listerInconnues(joueur);
            echantillons.add(new ArrayList<>());
            for (int k = 1; k <= Borne.CAPACITE_BOUE; k++) {
                echantillons.add(tirer(inconnues, k));
            }
            for (Borne borne : partie.getBornes()) {
                if (!borne.isOwned()) {
                    poids[borne.getIdBorne()] = calculerPoids(borne.getIdBorne());
                    pAvant[borne.getIdBorne()] = probaVictoire(Sim.depuis(borne, moi));
                }
            }
        }

        /**
         * Importance d'une borne : 1, plus un bonus si elle prolonge une ligne
         * de trois de mes bornes, ou bloque une ligne adverse, ou rapproche de
         * la victoire à 5 bornes.
         *
         * @param id numéro de la borne
         * @return le poids de la borne
         */
        private double calculerPoids(int id) {
            double poidsBorne = 1.0;
            int totalMiennes = 0;
            int totalAdverses = 0;
            for (Borne borne : partie.getBornes()) {
                int proprietaire = borne.getNumeroProprietaire();
                if (proprietaire == moi) {
                    totalMiennes++;
                } else if (proprietaire == adversaire) {
                    totalAdverses++;
                }
            }
            for (int debut = Math.max(1, id - 2); debut <= Math.min(id, Partie.NB_BORNES - 2); debut++) {
                int miennes = 0;
                int adverses = 0;
                for (int k = debut; k < debut + 3; k++) {
                    int proprietaire = partie.getBorneByID(k).getNumeroProprietaire();
                    if (proprietaire == moi) {
                        miennes++;
                    } else if (proprietaire == adversaire) {
                        adverses++;
                    }
                }
                if (adverses == 0) {
                    poidsBorne += 0.25 * miennes;
                }
                if (miennes == 0) {
                    poidsBorne += 0.15 * adverses;
                }
            }
            if (totalMiennes >= 4) {
                poidsBorne += 2.0;
            }
            if (totalAdverses >= 4) {
                poidsBorne += 1.0;
            }
            return poidsBorne;
        }

        /**
         * Force d'un côté : score exact s'il est complet, sinon moyenne des
         * scores sur les complétions échantillonnées.
         *
         * @param cote cartes du côté
         * @param sim  borne simulée (capacité et règle)
         * @return la force espérée
         */
        private double force(List<Carte> cote, Sim sim) {
            if (cote.size() >= sim.capacite) {
                return Borne.scoreCartes(cote, sim.regle);
            }
            List<List<Carte>> tirages = echantillons.get(sim.capacite - cote.size());
            if (tirages.isEmpty()) {
                return cote.size() >= 3 ? Borne.scoreCartes(cote, sim.regle) : 0.0;
            }
            double somme = 0.0;
            List<Carte> complet = new ArrayList<>();
            for (List<Carte> tirage : tirages) {
                complet.clear();
                complet.addAll(cote);
                complet.addAll(tirage);
                somme += Borne.scoreCartes(complet, sim.regle);
            }
            return somme / tirages.size();
        }

        /**
         * Gain pondéré sur une borne si on lui applique une transformation.
         *
         * @param borne          borne réelle
         * @param transformation simulation du coup sur la borne
         * @return poids fois variation de probabilité de victoire
         */
        private double gain(Borne borne, UnaryOperator<Sim> transformation) {
            int id = borne.getIdBorne();
            Sim apres = transformation.apply(Sim.depuis(borne, moi));
            return poids[id] * (probaVictoire(apres) - pAvant[id]);
        }

        /**
         * Cartes que l'IA n'a pas vues : les cartes Clan qui ne sont ni dans sa
         * main, ni sur le plateau, ni dans la défausse.
         *
         * @param joueur joueur qui décide
         * @return les cartes Clan inconnues
         */
        private List<Carte> listerInconnues(Joueur joueur) {
            Set<Integer> vues = new HashSet<>();
            for (Carte carte : joueur.getCartes()) {
                vues.add(carte.getId());
            }
            for (Carte carte : partie.getDefausse().getCartes()) {
                vues.add(carte.getId());
            }
            for (Borne borne : partie.getBornes()) {
                for (int cote = 1; cote <= 2; cote++) {
                    for (Carte carte : borne.getCartes(cote)) {
                        vues.add(carte.getId());
                    }
                }
            }
            FabriqueCartes fabrique = new FabriqueCartesStandard();
            List<Carte> inconnues = new ArrayList<>();
            for (int id = 1; id <= 54; id++) {
                if (!vues.contains(id)) {
                    inconnues.add(fabrique.creerCarte(id));
                }
            }
            return inconnues;
        }

        /**
         * Meilleur score possible pour une carte, tous coups confondus.
         *
         * @param carte  carte étudiée
         * @param partie partie en cours
         * @param joueur joueur qui la jouerait
         * @return le meilleur score, ou -10 si la carte est injouable
         */
        private double meilleurScoreDe(Carte carte, Partie partie, Joueur joueur) {
            double meilleur = -10.0;
            for (Cible cible : carte.genererCibles(partie, joueur)) {
                for (Carte variante : variantes(carte)) {
                    meilleur = Math.max(meilleur, scoreCoup(carte, cible, variante));
                }
            }
            return meilleur;
        }

        /**
         * Probabilité estimée de gagner une borne.
         *
         * @param sim borne simulée
         * @return un nombre entre 0 et 1
         */
        private double probaVictoire(Sim sim) {
            boolean moiComplet = sim.moi.size() >= sim.capacite;
            boolean advComplet = sim.adv.size() >= sim.capacite;
            if (moiComplet && advComplet) {
                int scoreMoi = Borne.scoreCartes(sim.moi, sim.regle);
                int scoreAdv = Borne.scoreCartes(sim.adv, sim.regle);
                return scoreMoi > scoreAdv ? 1.0 : (scoreMoi < scoreAdv ? 0.0 : 0.5);
            }
            double ecart = force(sim.moi, sim) - force(sim.adv, sim);
            return 1.0 / (1.0 + Math.exp(-ecart / ECHELLE));
        }

        /**
         * Valeur d'un coup : variation de la valeur du plateau, moins le coût
         * de la carte.
         *
         * @param carte    carte jouée
         * @param cible    cible choisie
         * @param variante carte qui représente la troupe d'élite choisie
         * @return le score du coup
         */
        private double scoreCoup(Carte carte, Cible cible, Carte variante) {
            if (carte instanceof CarteClan) {
                double cout = carte instanceof TroupeElite ? COUT_ELITE : 0.0;
                return gain(cible.getBorneDest(), sim -> sim.ajouter(true, variante)) - cout;
            }
            if (carte instanceof CarteCDB) {
                RegleSpeciale regle = ((CarteCDB) carte).getRegleSpeciale();
                return gain(cible.getBorneDest(), sim -> sim.avecRegle(regle)) - COUT_TACTIQUE;
            }
            if (!(carte instanceof CarteTactique)) {
                throw new IllegalStateException("Type de carte inconnu : " + carte);
            }

            Carte visee = cible.getCarteVisee();
            Borne depart = cible.getBorneActuelle();
            Borne arrivee = cible.getBorneDest();
            switch (((CarteTactique) carte).getEffet()) {
                case CHASSEUR_DE_PRIMES:
                    return GAIN_CHASSEUR;
                case STRATEGE:
                    return gain(depart, sim -> sim.retirer(true, visee))
                            + gain(arrivee, sim -> sim.ajouter(true, visee)) - COUT_TACTIQUE;
                case BANSHEE:
                    return gain(depart, sim -> sim.retirer(false, visee)) - COUT_TACTIQUE;
                case TRAITRE:
                    if (depart == arrivee) {
                        return gain(depart, sim -> sim.retirer(false, visee).ajouter(true, visee)) - COUT_TACTIQUE;
                    }
                    return gain(depart, sim -> sim.retirer(false, visee))
                            + gain(arrivee, sim -> sim.ajouter(true, visee)) - COUT_TACTIQUE;
                default:
                    throw new IllegalStateException("Effet inconnu : " + carte);
            }
        }

        /**
         * Tire au hasard des groupes de cartes inconnues pour simuler la
         * complétion d'un côté. Pour une seule carte, on les prend toutes.
         *
         * @param inconnues cartes inconnues
         * @param k         nombre de cartes à tirer
         * @return les tirages (vide s'il n'y a pas assez de cartes inconnues)
         */
        private List<List<Carte>> tirer(List<Carte> inconnues, int k) {
            List<List<Carte>> tirages = new ArrayList<>();
            if (inconnues.size() < k) {
                return tirages;
            }
            if (k == 1) {
                for (Carte carte : inconnues) {
                    tirages.add(Collections.singletonList(carte));
                }
                return tirages;
            }
            Random alea = TypeAI.getAlea();
            for (int i = 0; i < NB_ECHANTILLONS; i++) {
                List<Carte> melange = new ArrayList<>(inconnues);
                Collections.shuffle(melange, alea);
                tirages.add(new ArrayList<>(melange.subList(0, k)));
            }
            return tirages;
        }

        /**
         * Les versions d'une carte à essayer : pour une troupe d'élite, une par
         * couleur et par valeur autorisée ; sinon la carte elle-même.
         *
         * @param carte carte étudiée
         * @return les cartes représentant chaque choix possible
         */
        private List<Carte> variantes(Carte carte) {
            List<Carte> variantes = new ArrayList<>();
            if (!(carte instanceof TroupeElite)) {
                variantes.add(carte);
                return variantes;
            }
            TroupeElite troupe = (TroupeElite) carte;
            for (int c = 0; c < 6; c++) {
                for (int v = troupe.getType().getMinValue(); v <= troupe.getType().getMaxValue(); v++) {
                    variantes.add(new CarteClan(carte.getId(), Couleur.values()[c], v));
                }
            }
            return variantes;
        }
    }
}