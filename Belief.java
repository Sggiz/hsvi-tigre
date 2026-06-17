
/**
 * Interface des belief, les distributions de probabilité sur un ensemble d'états
 */
public interface Belief extends Comparable<Belief> {

    /**
     * Calcule la probabilité associée à un état
     * @param s état
     * @return probabilité de s
     */
    double get(State s);

    /**
     * Renvoie l'ensemble des états associé au belief
     */
    State[] getS();

    @Override
    int compareTo(Belief b);

    @Override
    String toString();
}

