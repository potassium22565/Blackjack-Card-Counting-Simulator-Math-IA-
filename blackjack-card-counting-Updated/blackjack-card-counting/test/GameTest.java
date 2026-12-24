import java.util.*;

/** Stacked-deck tests. Deal order: player, dealer up, player, dealer hole, then draws. */
public class GameTest {
    static int passed = 0;

    /** Cards, padded with 8s (count 0) to a full 312-card shoe. */
    static Game game(boolean deviations, int... cards) {
        List<Integer> shoe = new ArrayList<>();
        for (int c : cards) shoe.add(c);
        while (shoe.size() < 312) shoe.add(8);
        return new Game(shoe, new Strategy(deviations));
    }

    static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        passed++;
    }

    static void result(String name, double expected, int... cards) {
        Game.Round r = game(false, cards).playRound();
        check(name + " got " + r.result + " " + r.hands + " " + r.dealer + " " + r.actions,
                r.result == expected);
    }

    static Strategy.Action play(boolean dev, double tc, int up, Integer... hand) {
        List<Integer> h = List.of(hand);
        boolean two = h.size() == 2;
        return new Strategy(dev).decide(h, up, tc, two && h.get(0).equals(h.get(1)), two, two);
    }

    public static void main(String[] args) {
        result("natural pays 3:2", 1.5, 11, 9, 10, 7);
        result("dealer natural beats 21 draw", -1, 5, 10, 6, 11);
        result("two naturals push", 0, 11, 11, 10, 10);
        result("surrender", -0.5, 10, 10, 6, 7);
        result("double win", 2, 6, 6, 5, 10, 10, 10);
        result("dealer hits soft 17", -1, 10, 11, 8, 6, 3);       // A,6,3 = 20 beats 18
        // split aces: each gets one card and is scored as 11 + card
        result("split aces", 2, 11, 7, 11, 10, 9, 8);             // 20 and 19 v 17
        result("split aces to 21 pays 1:1", 2, 11, 7, 11, 10, 10, 10);
        result("split aces drawing an ace", 0, 11, 7, 11, 10, 11, 10);  // 12 loses, 21 wins
        // 8,8 v 10: first hand 8+10, second 8+9
        result("split both hands settle", 1, 8, 10, 8, 7, 10, 9);   // 18 wins, 17 pushes
        // 4,4 v 6 splits; 4+10 and 4+9 stand, dealer 6+10 draws 10 and busts
        result("pair of fours v 6", 2, 4, 6, 4, 10, 10, 9, 10);
        // double after split: 8,3 doubles
        result("double after split", 3, 8, 6, 8, 10, 3, 10, 10, 10);

        Game bust = game(false, 10, 7, 2, 10, 10);
        Game.Round r = bust.playRound();
        check("dealer does not draw when player busts", r.dealer.size() == 2 && r.result == -1);

        Game natural = game(false, 11, 5, 10, 6);
        natural.playRound();
        check("hole card counted after a natural", natural.runningCount() == -1 - 1 + 1 + 1);

        Game g = game(false, 2, 3, 4, 5);
        g.playRound();
        check("true count uses cards left",
                Math.abs(g.trueCount() - g.runningCount() * 52.0 / g.cardsLeft()) < 1e-9);

        Game.Round before = game(false, 10, 9, 10, 8).playRound();
        check("betting count is taken before the deal", before.trueBefore == 0);

        check("soft hand after several aces", Game.total(List.of(11, 11, 9)) == 21
                && Game.isSoft(List.of(11, 11, 9)) && !Game.isSoft(List.of(11, 10, 5)));

        check("A8 v 6 doubles", play(false, 0, 6, 11, 8) == Strategy.Action.DOUBLE);
        check("A8 v 6 stands below 0", play(true, -1, 6, 11, 8) == Strategy.Action.STAND);
        check("A8 v 4 doubles at 3", play(true, 3, 4, 11, 8) == Strategy.Action.DOUBLE);
        check("3-card soft 19 stands", play(true, 5, 4, 11, 5, 3) == Strategy.Action.STAND);
        check("8,8 v A surrenders", play(false, 0, 11, 8, 8) == Strategy.Action.SURRENDER);
        check("15 v A surrenders", play(false, 0, 11, 10, 5) == Strategy.Action.SURRENDER);
        check("15 v A hits below -1", play(true, -2, 11, 10, 5) == Strategy.Action.HIT);
        check("16 v 10 3 cards basic hits", play(false, 4, 10, 10, 4, 2) == Strategy.Action.HIT);
        check("16 v 10 3 cards stands at 0", play(true, 0, 10, 10, 4, 2) == Strategy.Action.STAND);
        check("12 v 6 hits below -3", play(true, -3.5, 6, 10, 2) == Strategy.Action.HIT);
        check("9,9 v 7 stands", play(false, 0, 7, 9, 9) == Strategy.Action.STAND);
        check("insurance", new Strategy(true).takeInsurance(3)
                && !new Strategy(true).takeInsurance(2.9) && !new Strategy(false).takeInsurance(9));

        // Four-card shoe so the count is high: -1 on the hand, +1 on insurance
        Game.Round ins = new Game(List.of(5, 11, 5, 10), new Strategy(true)).playRound();
        check("insurance pays 2:1", ins.insured && ins.result == 0);

        System.out.println("All " + passed + " checks passed");
    }
}
