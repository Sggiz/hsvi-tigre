
/**
 * Interface pour les fonctions de valeur sur les espace des beliefs (POMDP).
 *
 * L'interface n'est adapté que pour les modèles simples avec des mise-à-jours
 * par couple belief-valeur (e.g. mapping belief-valeur, estimation supérieur
 * en dents de scie, enveloppe convexe) mais pourrait être étendu pour
 * considérer les mise-à-jours par hyperplan.
 */
public interface Value {

    /**
     * Évalue la fonction valeur
     * @param b belief
     * @return valeur V(b)
     */
    double eval(Belief b);

    /**
     * Affine la fonction valeur avec un couple belief-valeur
     * @param b belief
     * @param v nouvelle valeur V(b)
     */
    void add(Belief b, double v);

}
