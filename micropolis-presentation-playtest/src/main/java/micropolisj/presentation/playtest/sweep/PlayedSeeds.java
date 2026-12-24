package micropolisj.presentation.playtest.sweep;

import java.util.List;

/** The printed lines of a sweep and the worst exit code of its runs. */
public record PlayedSeeds(List<SweepLine> lines, int exitCode) {

  /** Keeps a copy of the lines. */
  public PlayedSeeds {
    lines = List.copyOf(lines);
  }
}
