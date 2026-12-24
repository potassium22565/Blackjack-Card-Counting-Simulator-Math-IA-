import java.util.List;

/**
 * Playing decisions for 6 decks, dealer hits soft 17, double after split,
 * late surrender. Card values are 2-11, with aces as 11.
 *
 * With deviations off this is basic strategy. With deviations on, the Hi-Lo
 * true count changes certain plays. "tc >= n" means the play applies at a true
 * count of n or higher.
 */
public final class Strategy {
    public enum Action { HIT, STAND, DOUBLE, SPLIT, SURRENDER }

    private final boolean deviations;

    public Strategy(boolean deviations) {
        this.deviations = deviations;
    }

    public boolean takeInsurance(double tc) {
        return deviations && tc >= 3;
    }

    /** True if the count has reached the index. Always basicPlay when deviations are off. */
    private boolean atLeast(double tc, double index, boolean basicPlay) {
        return deviations ? tc >= index : basicPlay;
    }

    /**
     * @param hand      the cards in the hand being played
     * @param up        dealer's up card (2-11)
     * @param tc        true count from the cards seen so far
     * @param canSplit  first two cards, a pair, and not already split
     * @param canDouble two-card hand
     * @param canGiveUp surrender allowed (first two cards, not split)
     */
    public Action decide(List<Integer> hand, int up, double tc,
                         boolean canSplit, boolean canDouble, boolean canGiveUp) {
        int total = Game.total(hand);
        boolean soft = Game.isSoft(hand);

        if (canGiveUp && !soft && surrender(total, isPair(hand), up, tc)) return Action.SURRENDER;
        if (canSplit && split(hand.get(0), up, tc)) return Action.SPLIT;
        return soft ? soft(total, up, tc, canDouble) : hard(total, up, tc, canDouble);
    }

    private static boolean isPair(List<Integer> hand) {
        return hand.size() == 2 && hand.get(0).equals(hand.get(1));
    }

    private boolean surrender(int total, boolean pair, int up, double tc) {
        if (pair && total == 16) return up == 11;              // 8,8 v A
        switch (total) {
            case 17: return up == 11;
            case 16:
                if (up == 10 || up == 11) return true;
                if (up == 9) return atLeast(tc, -1, true);
                return up == 8 && atLeast(tc, 4, false);
            case 15:
                if (up == 9) return atLeast(tc, 2, false);
                if (up == 10) return atLeast(tc, 0, true);
                return up == 11 && atLeast(tc, -1, true);
            case 14: return up == 10 && atLeast(tc, 3, false);
            default: return false;
        }
    }

    private boolean split(int card, int up, double tc) {
        switch (card) {
            case 11:
            case 8: return true;
            case 10:
                if (up == 4) return atLeast(tc, 6, false);
                if (up == 5) return atLeast(tc, 5, false);
                return up == 6 && atLeast(tc, 4, false);
            case 9: return up != 7 && up != 10 && up != 11;
            case 7:
            case 3:
            case 2: return up <= 7;
            case 6: return up <= 6;
            case 4: return up == 5 || up == 6;
            default: return false;                             // never split 5s
        }
    }

    private Action soft(int total, int up, double tc, boolean canDouble) {
        boolean dbl = false;
        switch (total) {
            case 19:
                if (up == 4) dbl = atLeast(tc, 3, false);
                if (up == 5) dbl = atLeast(tc, 1, false);
                if (up == 6) dbl = atLeast(tc, 0, true);
                break;
            case 18: dbl = up <= 6; break;
            case 17: dbl = (up >= 3 && up <= 6) || (up == 2 && atLeast(tc, 1, false)); break;
            case 16:
            case 15: dbl = up >= 4 && up <= 6; break;
            case 14:
            case 13: dbl = up == 5 || up == 6; break;
            default: break;
        }
        if (dbl && canDouble) return Action.DOUBLE;
        if (total >= 19) return Action.STAND;
        if (total == 18) return up >= 9 ? Action.HIT : Action.STAND;
        return Action.HIT;
    }

    private Action hard(int total, int up, double tc, boolean canDouble) {
        if (canDouble && doubleHard(total, up, tc)) return Action.DOUBLE;
        if (total >= 17) return Action.STAND;
        if (total <= 11) return Action.HIT;

        boolean stand;
        switch (total) {
            case 16:
                if (up == 9) stand = atLeast(tc, 5, false);
                else if (up == 10) stand = atLeast(tc, 0, false);
                else if (up == 11) stand = atLeast(tc, 3, false);
                else stand = up <= 6;
                break;
            case 15:
                if (up == 10) stand = atLeast(tc, 4, false);
                else if (up == 11) stand = atLeast(tc, 5, false);
                else stand = up <= 6;
                break;
            case 14: stand = up <= 6; break;
            case 13:
                if (up == 2) stand = atLeast(tc, -1, true);
                else if (up == 3) stand = atLeast(tc, -2, true);
                else stand = up <= 6;
                break;
            default: // 12
                if (up == 2) stand = atLeast(tc, 3, false);
                else if (up == 3) stand = atLeast(tc, 2, false);
                else if (up == 4) stand = atLeast(tc, 0, true);
                else if (up == 5) stand = atLeast(tc, -2, true);
                else if (up == 6) stand = atLeast(tc, -3, true);
                else stand = false;
        }
        return stand ? Action.STAND : Action.HIT;
    }

    private boolean doubleHard(int total, int up, double tc) {
        switch (total) {
            case 11: return true;
            case 10:
                if (up <= 9) return true;
                return atLeast(tc, up == 10 ? 4 : 3, false);
            case 9:
                if (up >= 3 && up <= 6) return true;
                if (up == 2) return atLeast(tc, 1, false);
                return up == 7 && atLeast(tc, 3, false);
            case 8: return up == 6 && atLeast(tc, 2, false);
            default: return false;
        }
    }
}
