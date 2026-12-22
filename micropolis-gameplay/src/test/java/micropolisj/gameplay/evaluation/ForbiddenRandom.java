package micropolisj.gameplay.evaluation;

import java.util.Random;

/** A generator that fails the test when it is asked. */
final class ForbiddenRandom extends Random {
  @Override
  public int nextInt(int bound) {
    throw new AssertionError("a draw was not expected");
  }
}
