#!/usr/bin/env python3
"""EV by true count, using the count BEFORE each hand was dealt.

Each line logs the count after its hand, so the count a player would bet on is
the one logged on the previous line of the same shoe (0 for a new shoe).

Usage: python3 analysis/ev_by_true_count.py data/bs*.txt.gz
"""
import collections
import gzip
import math
import sys


def hands(path):
    opener = gzip.open if path.endswith(".gz") else open
    shoe, previous = None, 0.0
    with opener(path, "rt") as f:
        next(f)  # totals line
        next(f)  # blank line
        for line in f:
            parts = line.strip().split(": ")
            if len(parts) < 8:
                continue
            if parts[0] != shoe:
                shoe, previous = parts[0], 0.0
            # last field is like "false-1", or "false1 -1" after a split
            results = parts[-1].replace("false", "").replace("true", "").split()
            yield previous, sum(map(float, results))
            previous = float(parts[-2])


def main(paths):
    if not paths:
        sys.exit(__doc__)
    buckets = collections.defaultdict(lambda: [0, 0.0, 0.0])
    for path in paths:
        for count, result in hands(path):
            key = max(-5, min(5, math.floor(count + 1e-6)))
            b = buckets[key]
            b[0] += 1
            b[1] += result
            b[2] += result * result

    print("true count     hands       EV   95% margin")
    for key in sorted(buckets):
        n, total, squares = buckets[key]
        ev = total / n
        margin = 1.96 * math.sqrt(max(squares / n - ev * ev, 0) / n)
        label = f"{key:+d}" + (" or less" if key == -5 else " or more" if key == 5 else "")
        print(f"{label:<11}{n:>9}  {ev:>7.2%}      ±{margin:.2%}")


if __name__ == "__main__":
    main(sys.argv[1:])
