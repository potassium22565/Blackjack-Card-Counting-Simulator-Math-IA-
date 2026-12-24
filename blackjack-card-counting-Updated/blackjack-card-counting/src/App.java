import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.GZIPOutputStream;

/**
 * Usage: java -cp out App basic|deviations [shoes] [seed] [output.csv or output.csv.gz]
 *
 * The same seed gives the same shuffles for both strategies.
 */
public class App {
    static final int DECKS = 6;
    static final int RESHUFFLE_BELOW = 62;   // cards left, about 80% penetration

    public static void main(String[] args) throws IOException {
        if (args.length == 0 || !(args[0].equals("basic") || args[0].equals("deviations"))) {
            System.err.println("Usage: java -cp out App basic|deviations [shoes] [seed] [output.csv[.gz]]");
            System.exit(1);
        }
        Strategy strategy = new Strategy(args[0].equals("deviations"));
        int shoes = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        long seed = args.length > 2 ? Long.parseLong(args[2]) : 1;

        PrintWriter out = null;
        if (args.length > 3) {
            OutputStream file = Files.newOutputStream(Paths.get(args[3]));
            if (args[3].endsWith(".gz")) file = new GZIPOutputStream(file);
            out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(file)));
            out.println("shoe,running_count_before,true_count_before,player_hands,dealer_cards,actions,insurance,result");
        }

        List<Integer> ordered = new ArrayList<>();
        for (int i = 0; i < DECKS * 4; i++) {
            ordered.addAll(List.of(2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 11));
        }

        Random random = new Random(seed);
        Stats all = new Stats();
        Stats[] byCount = new Stats[11];   // true count -5..+5
        for (int i = 0; i < byCount.length; i++) byCount[i] = new Stats();

        for (int shoe = 1; shoe <= shoes; shoe++) {
            List<Integer> cards = new ArrayList<>(ordered);
            Collections.shuffle(cards, random);
            Game game = new Game(cards, strategy);
            while (game.cardsLeft() >= RESHUFFLE_BELOW) {
                Game.Round r = game.playRound();
                all.add(r.result);
                int bucket = (int) Math.max(-5, Math.min(5, Math.floor(r.trueBefore)));
                byCount[bucket + 5].add(r.result);
                if (out != null) write(out, shoe, r);
            }
        }
        if (out != null) {
            out.close();
            if (out.checkError()) throw new IOException("Could not write " + args[3]);
        }

        System.out.printf("strategy %s, %d shoes, seed %d%n", args[0], shoes, seed);
        System.out.println("true_count,hands,ev_percent,margin_95_percent");
        for (int i = 0; i < byCount.length; i++) {
            if (byCount[i].n > 0) byCount[i].print(Integer.toString(i - 5));
        }
        all.print("all");
    }

    private static void write(PrintWriter out, int shoe, Game.Round r) {
        out.printf(Locale.ROOT, "%d,%d,%.4f,%s,%s,%s,%b,%s%n",
                shoe, (int) r.runningBefore, r.trueBefore,
                r.hands.stream().map(App::cards).collect(Collectors.joining("|")),
                cards(r.dealer), String.join("|", r.actions), r.insured, r.result);
    }

    private static String cards(List<Integer> cards) {
        return cards.stream().map(String::valueOf).collect(Collectors.joining(" "));
    }

    private static final class Stats {
        long n;
        double sum, squares;

        void add(double x) {
            n++;
            sum += x;
            squares += x * x;
        }

        void print(String label) {
            double mean = sum / n;
            double margin = 1.96 * Math.sqrt(Math.max(squares / n - mean * mean, 0) / n);
            System.out.printf(Locale.ROOT, "%s,%d,%.3f,%.3f%n", label, n, 100 * mean, 100 * margin);
        }
    }
}
