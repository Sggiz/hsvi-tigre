
/**
 * Implémentation de POMDP pour le problème du Tigre symétrique.
 *
 * Un agent fait face à deux portes, derrière l'une d'entre elles se
 * trouve un tigre, derrère l'autre un trésor. Trois actions lui sont
 * possible : ouvrir la porte de gauche, ouvrir la porte de droite, et
 * ne rien ouvrir mais écouter, entendant alors un bruit d'un côté ou de
 * l'autre. L'agent a une chance de se tromper en écoutant, avec les mêmes
 * probabilités de chaque côté, et une fois qu'une porte est ouverte, les
 * pièces sont mélangées et le problème recommence.
 */
public class TigreSymPOMDP implements POMDP {
    // Classe internes pour les états, actions et observations
    public class StringImp implements State, Action, Observation {
        String name;
        public StringImp(String name) { this.name = name; }
        @Override
        public String toString() { return name; }
    }

    // Paramètres du problème
    final State GAUCHE = new StringImp("gauche");
    final State DROITE = new StringImp("droite");
    final State[] states = { GAUCHE, DROITE };

    final Action OG = new StringImp("ouvrir gauche");
    final Action OD = new StringImp("ouvrir droite");
    final Action E = new StringImp("ecouter");
    final Action[] actions = { OG, OD, E };

    final Observation R = new StringImp("rien");
    final Observation TG = new StringImp("bruit gauche");
    final Observation TD = new StringImp("bruit droite");
    final Observation[] observations = { R, TG, TD };

    double theta; // chance (symétriaue) de se tromper à l'écoute

    // Coûts pour la fonction de récompense
    double coutEcoute;
    double coutTresor;
    double coutTigre;

    double rMin;
    double rMax;

    /**
     * Construit un POMDP du problème avec des valeurs usuelles
     */
    public TigreSymPOMDP() {
        this.theta = 0.3;
        this.coutEcoute = -1.;
        this.coutTresor = +10.;
        this.coutTigre = -100.;
        this.rMin = -100.;
        this.rMax = +10.;
    }


    /**
     * Construit un POMDP du problème avec des paramètres donnés
     * @param theta probabilité symétrique d'erreur d'écoute
     * @param coutEcoute coût d'une écoute
     * @param coutTresor coût de découvrir le trésor
     * @param coutTigre coût de découvrir le tigre
     */
    public TigreSymPOMDP(double theta,
                         double coutEcoute,
                         double coutTresor,
                         double coutTigre) {
        this.theta = theta;
        this.coutEcoute = coutEcoute;
        this.coutTresor = coutTresor;
        this.coutTigre = coutTigre;
        this.rMin = Math.min(coutEcoute, Math.min(coutTresor, coutTigre));
        this.rMax = Math.max(coutEcoute, Math.max(coutTresor, coutTigre));
    }

    public State[] getS() { return this.states; }
    public Action[] getA() { return this.actions; }
    public Observation[] getZ() { return this.observations; }

    public double getRMin() { return this.rMin; }
    public double getRMax() { return this.rMax; }

    public double evalT(State s0, Action a, State s1) {
        if (a == this.E) return (s0 == s1) ? 1. : 0.;
        return 0.5;
    }

    public double evalR(State s, Action a) {
        if (a == this.E) {
            return this.coutEcoute;
        } else if (a == this.OG) {
            return (s == this.GAUCHE) ? this.coutTigre : this.coutTresor;
        } else {
            return (s == this.DROITE) ? this.coutTigre : this.coutTresor;
        }
    }

    public double evalO(Action a, State s, Observation z) {
        if (a == this.E) {
            if (z == this.R) return 0.;
            if ((s == this.GAUCHE && z == this.TG) ||
                (s == this.DROITE && z == this.TD)   )
                return 1. - this.theta;
            return theta;
        } else return (z == this.R) ? 1. : 0.;
    }

    public Belief tau(Belief b, Action a, Observation z) {
        // ba est le belief aprés l'action a (expectation)
        double p = evalT(this.GAUCHE, a, this.GAUCHE) * b.get(this.GAUCHE)
                 + evalT(this.DROITE, a, this.GAUCHE) * b.get(this.DROITE);
        Belief ba = new Belief2D(this.GAUCHE, this.DROITE, p);

        // On construit le belief baz après l'observation z (correction)
        double bazG = evalO(a, this.GAUCHE, z) * ba.get(this.GAUCHE);
        double bazD = evalO(a, this.DROITE, z) * ba.get(this.DROITE);
        double nu = bazG + bazD;

        return new Belief2D(this.GAUCHE, this.DROITE, bazG / nu);
    }
}
