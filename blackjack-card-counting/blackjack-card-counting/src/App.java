import java.io.*;
import java.nio.file.*;

/**
 * Runs the simulation and writes one result file: a totals line, a blank line,
 * then one line per hand.
 *
 * Usage: java -cp out App [outputFile] [numberOfShoes]
 */
public class App {
    public static void main(String[] args) throws IOException {
        Path output = Paths.get(args.length > 0 ? args[0] : "results.txt");
        int shoes = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        if (shoes < 1) throw new IllegalArgumentException("numberOfShoes must be at least 1");

        // Hands go to a temporary file first, because the totals line at the top
        // is only known once every shoe has been played.
        Path hands = Files.createTempFile("hands", ".txt");
        String totals = "";
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(hands))) {
            for (int i = 1; i <= shoes; i++) {
                game g = new game(i);
                g.shuffle();
                g.play(out);
                totals = g.statTracker();
            }
        }

        try (OutputStream result = Files.newOutputStream(output)) {
            result.write((totals + "\n\n").getBytes());
            Files.copy(hands, result);
        }
        Files.delete(hands);
        System.out.println(totals);
    }
}
