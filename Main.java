
import java.util.logging.*;
import java.io.IOException;

public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    static Belief constructInitBelief2D(POMDP pomdp, double p) {
        State[] states = pomdp.getS();
        return new Belief2D(states[0], states[1], p);
    }

    public static void main(String[] args) {
        // Logging setup
        FileHandler fh = null;
        try {
            fh = new FileHandler("loggerTigre.log", false);
        } catch (SecurityException | IOException e) { return; }
        fh.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(fh);
        LOGGER.setLevel(Level.ALL);

        // Object init
        POMDP tigrePOMDP = new TigreSymPOMDP();
        Belief b0 = constructInitBelief2D(tigrePOMDP, 0.5);

        HSVI hsvi = new HSVI(tigrePOMDP, 0.9);

        // HSVI run
        hsvi.run(b0, 0.0001);

        // result
        double finalWidth = hsvi.evalWidth(b0);
        LOGGER.info("FINAL WIDTH," + finalWidth);
    }
}


