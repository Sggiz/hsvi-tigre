
/**
 * Implémentation de belief pour le cas particulier des MDP à deux états.
 */
public class Belief2D implements Belief {
        final State s1;
        final State s2;
        double p;
        // Distance de confiance des flottants
        double DELTA = 0.00001;

        /**
         * Construit une belief sur deux états, avec la probabilité p sur le
         * premier état.
         */
        public Belief2D(State s1, State s2, double p) {
            this.s1 = s1;
            this.s2 = s2;
            this.p = p;
        }

        public double get(State s) {
            if (s.equals(s1)) return p;
            if (s.equals(s2)) return 1. - p;
            return Double.NaN;
        }

        public State[] getS() {
            State[] states = { this.s1, this.s2 };
            return states;
        }

        @Override
        public int compareTo(Belief b0) {
            // Cas d'une implémentation différente
            if (!(b0 instanceof Belief2D)) return -1;

            Belief2D b = (Belief2D)b0;
            if (Math.abs(this.p - b.p) < DELTA) return 0;
            if (this.p < b.p) return -1;
            return 1;
        }

        @Override
        public boolean equals(Object b0) {
            // Cas d'une implémentation différente
            if (!(b0 instanceof Belief2D)) return false;

            Belief2D b = (Belief2D)b0;
            return (this.compareTo(b) == 0);
        }

        @Override
        public String toString() {
            return "B2D." + p;
        }
}
