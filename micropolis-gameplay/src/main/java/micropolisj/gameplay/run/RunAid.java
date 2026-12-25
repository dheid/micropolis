package micropolisj.gameplay.run;

import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Something the player used that makes the points of a run easier to get, so that such runs are
 * ranked apart. Undo, auto-bulldoze, auto-budget, forecasts, hints, weak points, districts, goals,
 * pausing, any speed and switching disasters are no aids, because they are the same for everybody.
 */
@RequiredArgsConstructor
public enum RunAid {
  /** The key word of the original paid out money. */
  FUNDS_KEYWORD(0),

  /** The city was brought back to an earlier moment. */
  WENT_BACK(1),

  /** The difficulty fell below the one of the start. */
  EASIER_LEVEL(2),

  /** The mode, a rule that changes the simulation or a balancing value differed from the start. */
  CHANGED_RULES(3),

  /** The city uses mods that change the simulation. */
  MODS(4);

  /** The number that files keep; never renumber an aid or use the number of a removed one. */
  @Getter private final int number;

  /** The bit of the aid in a file, the one its number names. */
  public long bit() {
    return 1L << number;
  }

  /** The bits of all these aids. */
  public static long bitsOf(Set<RunAid> aids) {
    return aids.stream().mapToLong(RunAid::bit).reduce(0, (bits, bit) -> bits | bit);
  }
}
