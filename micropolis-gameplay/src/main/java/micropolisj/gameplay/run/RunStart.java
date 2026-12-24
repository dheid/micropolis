package micropolisj.gameplay.run;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** How a run started, because only runs with the same kind of start compare fairly. */
@RequiredArgsConstructor
public enum RunStart {
  /** The player founded a city on a generated map. */
  NEW_MAP(0),

  /** The player started a scenario. */
  SCENARIO(1),

  /** The player founded a city on the map of the week. */
  WEEKLY(2),

  /** The player took up the challenge of another player. */
  CHALLENGE(3);

  /** The number that files keep; never renumber a start or use the number of a removed one. */
  @Getter private final int number;
}
