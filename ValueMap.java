
import java.util.Map;
import java.util.TreeMap;

/**
 * Implémentation de Value avec un simple mapping des beliefs aux valeurs.
 * L'attribut interne isInf permet de distinguer les estimations optimistes
 * et pessimistes.
 */
public class ValueMap implements Value {

    boolean isInf;
    Double defaultVal;
    Map<Belief, Double> map;

    public ValueMap(boolean isInf, double defaultVal) {
        this.isInf = isInf;
        this.defaultVal = defaultVal;
        this.map = new TreeMap<>();
    }

    public double eval(Belief b) {
        if (map.containsKey(b)) return map.get(b);
        return this.defaultVal;
    }

    public void add(Belief b, double v) {
        double oldValue = this.eval(b);
        if ((isInf && oldValue < v) || (!isInf && oldValue > v))
            map.put(b, v);
    }
}
