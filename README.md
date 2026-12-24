# Blackjack card counting simulation (Hi-Lo)

A Java simulation written in 2025 for a Math IA, asking how the Hi-Lo true count of a blackjack shoe affects the player's expected value (EV).

## Method

Each simulated shoe is played until it needs reshuffling, and every hand is logged. Results are in units of one initial bet:

| Outcome | Score |
|---|---|
| Win / loss | +1 / -1 |
| Push | 0 |
| Natural blackjack | +1.5 |
| Surrender | -0.5 |
| Doubled hand | +2 / -2 |
| Split | each hand scored separately |

EV is the total score divided by the number of hands.

### Rules simulated

- 6 decks, reshuffled when fewer than 62 cards remain
- Dealer hits soft 17
- Blackjack pays 3:2
- Surrender, double (including after a split), one split with no resplitting
- Split aces get one card each

### Hi-Lo count

Cards 2-6 count +1, cards 7-9 count 0, tens and aces count -1. The "true count" here is the running count divided by 6 (the starting number of decks).

## Running it

Requires JDK 17 or newer. From the repository root:

```sh
javac -d out src/*.java
java -cp out App results.txt 5000    # output file, number of shoes
```

Shuffles are unseeded, so every run gives different numbers.

To tabulate EV by true count (Python 3, no packages needed):

```sh
python3 analysis/ev_by_true_count.py data/bs*.txt.gz
python3 analysis/ev_by_true_count.py data/dv*.txt.gz
```

## Data

`data/` holds ten runs of 5,000 shoes each, gzipped.

| Files | Strategy | Hands | Overall EV (95% margin) |
|---|---|---|---|
| `bs1`-`bs5` | Basic strategy | 1,159,104 | -0.85% ± 0.21% |
| `dv1`-`dv5` | With count-based deviations | 1,164,426 | -0.70% ± 0.21% |

The difference between the two is smaller than the margins, so these runs do not show that deviations helped.

The current `game.java` includes the deviations. The exact code used for the `bs` runs was not kept; 18 of those hands still used the split-tens deviation.

`tc_frequencies_bs1.txt` lists how often each logged true count appears in `bs1`.

### File format

The first line holds the run totals: `net result: wins: naturals: doubles won: doubles lost: losses: pushes: surrenders: splits: shoes: hands`. A blank line follows, then one line per hand:

```
shoe: player total: dealer total: player cards: dealer cards: running count: true count: deviation flag + result
```

Split hands have two player totals, two sets of cards and two results. Aces are recorded as 11.

**The counts on each line are taken after that hand.** The count available when betting is the one on the previous line of the same shoe, or 0 at the start of a shoe.

## EV by true count

Count before the hand, pooled over the five `bs` runs. Each row covers from that value up to the next (+1 means 1 ≤ count < 2).

| True count | Hands | EV | 95% margin |
|---|---|---|---|
| -3 | 24,003 | -4.13% | ±1.48% |
| -2 | 117,008 | -2.79% | ±0.67% |
| -1 | 335,858 | -1.75% | ±0.39% |
| 0 | 416,984 | -0.49% | ±0.35% |
| +1 | 195,388 | +0.61% | ±0.50% |
| +2 | 56,489 | +1.71% | ±0.92% |
| +3 | 9,595 | +2.89% | ±2.24% |

Grouping by the count logged on the same line instead reverses the trend, because the cards dealt during a hand affect both its result and the count after it.

## Known limitations

These are left in the code so that it matches the data.

- **True count:** divides by 6 rather than by the decks remaining, which understates the count late in a shoe.
- **Naturals:** when a hand ends on a blackjack, the dealer's hole card is never added to the count.
- **Split aces:** the first ace's hand is scored 10 points low.
- **Pair of 4s against a dealer 6:** a typo (`"SPlIT"`) makes the player hit until bust.
- **Aces after a split:** the soft-ace counter is shared between the two hands.
