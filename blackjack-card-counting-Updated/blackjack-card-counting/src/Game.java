import java.util.ArrayList;
import java.util.List;

/**
 * One shoe of blackjack. Cards are dealt from the front of the list given to
 * the constructor. Card values are 2-11, with aces as 11.
 *
 * Rules: dealer hits soft 17 and checks for blackjack with an ace or ten up,
 * blackjack pays 3:2, late surrender, insurance pays 2:1, double on any two
 * cards including after a split, one split per round, split aces get one card.
 */
public final class Game {
    /** What happened in one round. result is in units of the initial bet. */
    public static final class Round {
        public double runningBefore, trueBefore, result;
        public boolean insured;
        public final List<List<Integer>> hands = new ArrayList<>();
        public final List<String> actions = new ArrayList<>();
        public final List<Integer> dealer = new ArrayList<>();
    }

    private static final class Hand {
        final List<Integer> cards = new ArrayList<>();
        final StringBuilder actions = new StringBuilder();
        int bet = 1;
        boolean surrendered;

        void note(String action) {
            if (actions.length() > 0) actions.append(' ');
            actions.append(action);
        }
    }

    private final List<Integer> shoe;
    private final Strategy strategy;
    private int next = 0;
    private int running = 0;
    private boolean holeHidden = false;

    public Game(List<Integer> shoe, Strategy strategy) {
        this.shoe = shoe;
        this.strategy = strategy;
    }

    public int cardsLeft() { return shoe.size() - next; }

    public int runningCount() { return running; }

    /** Running count per deck of cards the player has not seen yet. */
    public double trueCount() {
        int unseen = cardsLeft() + (holeHidden ? 1 : 0);
        return unseen == 0 ? 0 : running * 52.0 / unseen;
    }

    public static int hiLo(int card) {
        if (card >= 10) return -1;
        return card <= 6 ? 1 : 0;
    }

    /** Best total: aces count 11 unless that would bust the hand. */
    public static int total(List<Integer> cards) {
        int sum = 0, aces = 0;
        for (int c : cards) {
            sum += c;
            if (c == 11) aces++;
        }
        while (sum > 21 && aces > 0) {
            sum -= 10;
            aces--;
        }
        return sum;
    }

    /** True if an ace in the hand is currently counted as 11. */
    public static boolean isSoft(List<Integer> cards) {
        int low = 0;
        boolean ace = false;
        for (int c : cards) {
            low += c == 11 ? 1 : c;
            ace |= c == 11;
        }
        return ace && low + 10 <= 21;
    }

    private int draw() {
        int card = shoe.get(next++);
        running += hiLo(card);
        return card;
    }

    public Round playRound() {
        Round round = new Round();
        round.runningBefore = running;
        round.trueBefore = trueCount();

        Hand first = new Hand();
        first.cards.add(draw());
        int up = draw();
        first.cards.add(draw());
        int hole = shoe.get(next++);   // face down: not counted until revealed
        holeHidden = true;
        round.dealer.add(up);
        round.dealer.add(hole);

        List<Hand> hands = new ArrayList<>();
        hands.add(first);

        if (up == 11) round.insured = strategy.takeInsurance(trueCount());
        boolean dealerNatural = total(round.dealer) == 21;
        boolean playerNatural = total(first.cards) == 21;

        if (!dealerNatural && !playerNatural) play(hands, up);
        reveal(hole);

        // The dealer only draws if a player hand is still waiting for a result.
        boolean live = false;
        for (Hand h : hands) live |= !h.surrendered && total(h.cards) <= 21;
        if (!dealerNatural && !playerNatural && live) {
            while (total(round.dealer) < 17
                    || (total(round.dealer) == 17 && isSoft(round.dealer))) {
                round.dealer.add(draw());
            }
        }

        if (round.insured) round.result += dealerNatural ? 1.0 : -0.5;
        if (dealerNatural) {
            round.result += playerNatural ? 0 : -1;
        } else if (playerNatural) {
            round.result += 1.5;
        } else {
            int dealerTotal = total(round.dealer);
            for (Hand h : hands) round.result += settle(h, dealerTotal);
        }

        for (Hand h : hands) {
            round.hands.add(h.cards);
            round.actions.add(h.actions.toString());
        }
        return round;
    }

    private void reveal(int hole) {
        holeHidden = false;
        running += hiLo(hole);
    }

    private static double settle(Hand h, int dealer) {
        if (h.surrendered) return -0.5;
        int player = total(h.cards);
        if (player > 21) return -h.bet;
        if (dealer > 21 || player > dealer) return h.bet;
        return player < dealer ? -h.bet : 0;
    }

    private void play(List<Hand> hands, int up) {
        Hand first = hands.get(0);
        boolean pair = first.cards.get(0).equals(first.cards.get(1));
        Strategy.Action action = strategy.decide(first.cards, up, trueCount(), pair, true, true);

        if (action == Strategy.Action.SURRENDER) {
            first.surrendered = true;
            first.note("surrender");
            return;
        }
        if (action != Strategy.Action.SPLIT) {
            finish(first, up);
            return;
        }

        Hand second = new Hand();
        second.cards.add(first.cards.remove(1));
        hands.add(second);
        boolean aces = first.cards.get(0) == 11;
        for (Hand h : hands) {
            h.note("split");
            h.cards.add(draw());
            if (!aces) finish(h, up);
        }
    }

    /** Plays a hand out: hit, stand or double. */
    private void finish(Hand h, int up) {
        while (total(h.cards) < 21) {
            boolean two = h.cards.size() == 2;
            Strategy.Action a = strategy.decide(h.cards, up, trueCount(), false, two, false);
            if (a == Strategy.Action.STAND) {
                h.note("stand");
                return;
            }
            if (a == Strategy.Action.DOUBLE) {
                h.note("double");
                h.bet = 2;
                h.cards.add(draw());
                return;
            }
            h.note("hit");
            h.cards.add(draw());
        }
    }
}
