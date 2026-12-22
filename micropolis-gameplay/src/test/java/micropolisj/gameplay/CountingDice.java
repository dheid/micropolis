package micropolisj.gameplay;

import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Lets a disaster strike at every chance, always with the same outcome, and counts its draws. */
@RequiredArgsConstructor
final class CountingDice implements RandomGenerator {

  /** The number of outcomes of a strike, which tells the draw of the outcome from the others. */
  private static final int OUTCOMES = 9;

  private final int outcome;

  @Getter private int draws;

  @Override
  public long nextLong() {
    throw new UnsupportedOperationException("only bounded draws are expected");
  }

  @Override
  public int nextInt(int bound) {
    draws++;
    return bound == OUTCOMES ? outcome : 0;
  }
}
