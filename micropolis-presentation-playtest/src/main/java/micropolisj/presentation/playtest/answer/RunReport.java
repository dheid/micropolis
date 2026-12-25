package micropolisj.presentation.playtest.answer;

import java.util.List;

/**
 * The run of the city: how many years it has closed, the points of the last of them and the aids it
 * used.
 *
 * @param years the years closed so far, at most a century
 * @param points the points of the last closed year, 0 while no year has closed
 * @param aids the names of the aids the run used, in the order of their numbers
 */
public record RunReport(int years, long points, List<String> aids) {

  /** Copies the list, so that an answer does not change after it was made. */
  public RunReport {
    aids = List.copyOf(aids);
  }
}
