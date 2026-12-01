/**
 * @file Simulator.java
 * @brief Entry point for the Prowl simulation.
 *        Parses CLI arguments, initializes the city, and runs the
 *        simulation loop — printing each round for the Plotter
 *        and optionally pausing each round in DEBUG mode.
 *
 * Usage:
 *   java -cp work prowl.Simulator <numMice> <numCats> <rounds> [randSeed] [--DEBUG]
 */
package prowl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class Simulator {

    // default random seed
    private static final int DEFAULT_SEED = 100;

    // usage string
    private static final String USAGE =
        "java -cp work prowl.Simulator <numMice> <numCats> <rounds> [randSeed] [--DEBUG]";

    public static void main(String[] args) {
        // validate arguments
        if (args.length < 3) {
            System.out.println("ERROR: missing arguments");
            System.out.println(USAGE);
            System.exit(1);
        }

        // parse required arguments
        int numMice      = Integer.parseInt(args[0]);
        int numCats      = Integer.parseInt(args[1]);
        int rounds       = Integer.parseInt(args[2]);

        // parse optional arguments
        Random  rand  = new Random(args.length > 3 ? Integer.parseInt(args[3]) : DEFAULT_SEED);
        boolean debug = args.length > 4 && args[4].equals("--DEBUG");

        // initialize city
        City city  = new City(numMice, numCats, rand);
        int  count = 0;

        // simulation loop
        while (count < rounds) {
            count++;

            // print current state for Plotter
            for (Creature creature : city.playRound()) {
                GridPoint position = creature.getPosition();
                System.out.println(position.column() + " " + position.row() + " " + colorLetter(creature.getDisplayKind()));
            }
            System.out.println("done " + count);
            System.out.flush();

            // pause each round in debug mode
            if (debug) {
                System.err.print("Enter anything to continue: ");
                try {
                    new BufferedReader(new InputStreamReader(System.in)).readLine();
                } catch (Exception e) {
                    System.exit(1);
                }
            }
        }
    }

    // the Plotter's color letter for each kind of creature
    private static char colorLetter(CreatureKind kind) {
        return switch (kind) {
            case MOUSE       -> 'b';
            case CAT         -> 'y';
            case CHASING_CAT -> 'c';
        };
    }
}