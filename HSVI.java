
import java.util.logging.*;

/**
 * Implémentation de l'algorithme HSVI (Heuristic Search Value Iteration).
 * Calcule la fonction de Valeur optimale pour un POMDP donné, à epsilon près.
 */
public class HSVI {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private static final double DELTA = 0.00001;

    POMDP pomdp;
    double gamma;
    Value vInf;
    Value vSup;

    /**
     * Construit une instance de HSVI.
     * L'implémentation des estimateurs de V* est injectée ici.
     * @param pomdp POMDP dont on cherche à calculer la fonction de valeur
     * @param gamma facteur d'atténuation de la fonction valeur
     */
    public HSVI(POMDP pomdp, double gamma) {
        this.pomdp = pomdp;
        this.gamma = gamma;
        this.vInf = new ValueMap(true, pomdp.getRMin() / (1. - gamma));
        this.vSup = new ValueMap(false, pomdp.getRMax() / (1. - gamma));
    }

    public double evalWidth(Belief b) {
        return this.vSup.eval(b) - this.vInf.eval(b);
    }


    /**
     * Fonction d'observation sur les beliefs.
     * Correspond à pomdp.o, mais s est remplacé par la distribution b.
     * @param b belief de départ
     * @param a action
     * @param z observation
     * @return probabilité de voir z en effectuant l'action a depuis b
     */
    public double observationBelief(Belief b, Action a, Observation z) {
        double result = 0.;
        for (State s : this.pomdp.getS()) {
            result += b.get(s) * this.pomdp.evalO(a, s, z);
        }
        return result;
    }


    /**
     * Calcul de la fonction de Bellman
     * @param val fonction de valeur utilisée
     * @param b belief
     * @param a action
     * @return valeur de la fonction Bellman
     */
    public double bellmanFunction(Value val, Belief b, Action a) {
        double sumS = 0.;
        for (State s : this.pomdp.getS()) {
            sumS += b.get(s) * this.pomdp.evalR(s, a);
        }

        double sumZ = 0.;
        for (Observation z : this.pomdp.getZ()) {
            Belief baz = this.pomdp.tau(b, a, z);
            sumZ += observationBelief(b, a, z) * val.eval(baz);
        }

        return sumS + this.gamma * sumZ;
    }


    /**
     * Choix de l'action utilisée  dans l'exploration.
     * C'est l'action qui maximise la fonction de Bellman d'après
     * l'estimateur supérieur.
     * @param b belief
     * @return l'action aStar à explorer
     */
    public Action forwardAction(Belief b) {
        double maxVal = -Double.MAX_VALUE;
        Action[] setA = this.pomdp.getA();
        Action maxA = setA[0];
        for (Action a : setA) {
            double val = bellmanFunction(this.vSup, b, a);
            if (val > maxVal) {
                maxVal = val;
                maxA = a;
            }
        }
        return maxA;
    }


    /**
     * Fonction d'excès, qui représente le surplus d'incertitude pour un
     * noeud, par rapport à l'objectif (local) epsilon dans l'exploration
     * @param b belief
     * @param epsilon objectif local d'incertitude
     * @return valeur de la fonction excès
     */
    public double excess(Belief b, double epsilon) {
        return evalWidth(b) - epsilon;
    }


    /**
     * Choix de l'observation utilisée dans l'exploration,
     * c'est l'observation qui maximise l'excès au pas suivant
     * @param b belief
     * @param aStar l'action à explorer
     * @param eps objectif local d'incertitude
     * @return l'observation zStar à explorer
     */
    public Observation forwardObservation(Belief b, Action aStar, double eps) {
        double maxVal = -Double.MAX_VALUE;
        Observation[] setZ = this.pomdp.getZ();
        Observation maxZ = setZ[0];
        for (Observation z : setZ) {
            double oB = observationBelief(b, aStar, z);
            if (Math.abs(oB) < DELTA) continue;
            // L'excès est calculé un pas en avant
            Belief baz = this.pomdp.tau(b, aStar, z);
            double val = oB * excess(baz, eps/this.gamma);
            if (val > maxVal) {
                maxVal = val;
                maxZ = z;
            }
        }
        return maxZ;
    }


    /**
     * Fonction backup.
     * Présenté comme une généralisation de l'opérateur Bellman.
     * Dans cette version simple de HSVI, on met à part les manipulations
     * d'hyperplans, et on maximise simplement la fonction Bellman.
     * @param b belief
     * @return valeur de la fonction backup
     */
    public double backup(Belief b) {
        double maxVal = -Double.MAX_VALUE;
        for (Action a : this.pomdp.getA()) {
            double val = bellmanFunction(this.vInf, b, a);
            if (val > maxVal) {
                maxVal = val;
            }
        }
        return maxVal;
    }



    /**
     * Exploration d'une trajectoire selon l'heuristique.
     * Si l'objectif de précision n'est pas atteint, décide d'une action et
     * d'une observation et explore récursivement.
     * Au retour, met à jour les estimateurs.
     * @param b belief
     * @param epsilon critère de précision local
     */
    public void explore(Belief b, double epsilon) {
        double initWidth = evalWidth(b);
        if (initWidth <= epsilon) return;

        // Choisir aStar et zStar selon l'heuristiaue d'exploration en avant
        Action aStar = forwardAction(b);
        Observation zStar = forwardObservation(b, aStar, epsilon);

        // Exploration récursive
        Belief baz = this.pomdp.tau(b, aStar, zStar);
        explore(baz, epsilon/this.gamma);

        // Retour de l'exploration, mise à jour des estimateurs
        double newValSup = bellmanFunction(this.vSup, b, forwardAction(b));
        double newValInf = backup(b);
        this.vSup.add(b, newValSup);
        this.vInf.add(b, newValInf);
    }

    /**
     * Applique l'algorithme HSVI.
     * Affine l'estimation de V* par vInf et vSup.
     * @param b0 belief initial
     * @param epsilon objectif de précision pour l'estimation de V*(b0)
     */
    public void run(Belief b0, double epsilon) {
        LOGGER.fine("HSVI-START," + epsilon);
        int i = 0;
        double width = evalWidth(b0);
        LOGGER.fine("HSVI-EXPLORATION," + i +","+ width);
        while (width > epsilon) {
            explore(b0, 0.9*width);
            width = evalWidth(b0);
            i++;

            LOGGER.fine("HSVI-EXPLORATION," + i +","+ width);
        }
        LOGGER.fine("HSVI-END");
    }
}
