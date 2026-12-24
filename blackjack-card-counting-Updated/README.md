# Blackjack card counting simulation (Hi-Lo)

A Java simulation for a Math IA, asking how the Hi-Lo true count of a blackjack shoe affects the player's expected value (EV). First written in 2025; the game engine was rebuilt with AI assistance (Claude) in December 2026 to fix errors in the original.

## Results

2,000,000 shoes per strategy (about 93 million rounds each, seed 2026), flat betting. EV is the average result per round, in units of the initial bet. "True count" is the count before the round is dealt.

| True count | Basic strategy EV | With deviations EV |
|---|---|---|
| below -4 | -4.29% | -3.92% |
| -4 to -3 | -2.67% | -2.52% |
| -3 to -2 | -2.00% | -1.88% |
| -2 to -1 | -1.33% | -1.33% |
| -1 to 0 | -0.86% | -0.86% |
| 0 to 1 | -0.27% | -0.25% |
| 1 to 2 | +0.32% | +0.36% |
| 2 to 3 | +0.92% | +0.98% |
| 3 to 4 | +1.44% | +1.57% |
| 4 to 5 | +1.77% | +2.08% |
| 5 and up | +3.01% | +4.01% |
| **All rounds** | **-0.59%** | **-0.48%** |

Each range includes its lower value. 95% margins are about ±0.15% or less per row and ±0.02% overall.

EV rises with the true count under both strategies, and turns positive at a true count of about 1. Deviations help most at very high and very low counts.

## Rules

- 6 decks, reshuffled when fewer than 62 cards remain (about 80% dealt)
- Dealer hits soft 17 and checks for blackjack with an ace or ten showing
- Blackjack pays 3:2, insurance pays 2:1
- Late surrender
- Double on any two cards, including after a split
- One split per round; split aces get one card each

## Counting

Cards 2-6 count +1, 7-9 count 0, tens and aces -1.

True count = running count / decks not yet seen (cards unseen / 52, not rounded). The dealer's hole card is counted when it is revealed.

## Strategies

- `basic`: basic strategy for the rules above. Never takes insurance.
- `deviations`: the same, with count-based changes, including insurance at +3. The index numbers are mostly the published Illustrious 18 and Fab 4, adjusted for a dealer who hits soft 17, plus a few extra plays from the original project (soft 19, soft 17 against a 2, 16 against 8, 8 against 6). They are in `src/Strategy.java`.

References: [bj21 index list](https://bj21.com/articles/blackjack/blackjack-deviations-chart-and-index-plays), [H17 and S17 differences](https://www.blackjacktrainer.fyi/charts/deviations/s17).

## Running it

Requires JDK 17 or newer. From the repository root:

```sh
javac -d out src/*.java test/*.java
java -cp out GameTest                                  # tests
java -cp out App basic 5000 1 results.csv              # strategy, shoes, seed, output file
java -cp out App deviations 2000000 2026               # summary table only
```

The same seed reproduces the same run. Both strategies get the same shuffles for a given seed.

## Data

`data/basic.csv.gz` and `data/deviations.csv.gz` log every round of 25,000 shoes each (seed 1). Columns:

| Column | Meaning |
|---|---|
| `shoe` | shoe number |
| `running_count_before`, `true_count_before` | counts when the bet is placed |
| `player_hands` | cards in each hand, `\|` between split hands, aces as 11 |
| `dealer_cards` | up card first, then hole card and draws |
| `actions` | decisions for each hand (empty when a blackjack ends the round) |
| `insurance` | whether insurance was taken |
| `result` | net units for the round, including insurance |

## Original version

`data/original/` holds the output of the 2025 code. Do not compare it directly with the results above. That code:

- divided the running count by 6 instead of by the decks remaining
- logged the count after each hand, not before it
- never counted the hole card when a hand ended on a blackjack
- scored the first hand of split aces 10 points low
- hit a pair of 4s against a 6 until it busted
- hit some soft 19s where the deviation is to double
- shared the soft-ace counter between split hands
