package micropolisj.gameplay.building;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * A generator that answers with the given numbers one after the other, then with 1, and notes every
 * bound.
 */
final class ScriptedDraws extends Random {

  private static final long serialVersionUID = 1L;
  private static final int AFTER_THE_SCRIPT = 1;

  private final transient Deque<Integer> script = new ArrayDeque<>();
  private final transient List<Integer> noted = new ArrayList<>();

  ScriptedDraws(int... answers) {
    for (int answer : answers) {
      script.addLast(answer);
    }
  }

  /** The bounds of all draws so far, in order. */
  List<Integer> bounds() {
    return List.copyOf(noted);
  }

  @Override
  public int nextInt(int bound) {
    noted.add(bound);
    return script.isEmpty() ? AFTER_THE_SCRIPT : script.removeFirst();
  }
}
