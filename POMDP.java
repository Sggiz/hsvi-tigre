
/**
 * Interface des POMDP (Partially Observable Markov Decision Process)
 */
public interface POMDP {

    /**
     * Renvoie l'ensemble des états du POMDP
     */
    State[] getS();

    /**
     * Renvoie l'ensemble des actions du POMDP
     */
    Action[] getA();

    /**
     * Renvoie l'ensemble des observations du POMDP
     */
    Observation[] getZ();

    /**
     * Renvoie une borne inférieure de la fonction de récompense
     */
    double getRMin();

    /**
     * Renvoie une borne supérieure de la fonction de récompense
     */
    double getRMax();


    /**
     * Fonction de transition
     * @param s0 état de départ
     * @param a action
     * @param s1 état d'arrivée
     * @return probabilité de transition
     */
    double evalT(State s0, Action a, State s1);

    /**
     * Fonction de récompense.
     * On suppose les récompenses indépendantes de l'état d'arrivée
     * @param s état
     * @param a action
     * @return récompense
     */
    double evalR(State s, Action a);


    /**
     * Fonction d'observation
     * @param a action
     * @param s état de départ
     * @param z observation
     * @return probabilité d'observation
     */
    double evalO(Action a, State s, Observation z);


    /**
     * Calcul d'une belief à partir d'un autre, "un pas en avant".
     * @param b belief initiale
     * @param a action
     * @param z observation reçue
     * @return nouvelle belief
     */
    Belief tau(Belief b, Action a, Observation z);

}

