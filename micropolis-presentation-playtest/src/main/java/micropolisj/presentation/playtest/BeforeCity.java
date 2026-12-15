package micropolisj.presentation.playtest;

import java.io.IOException;
import java.lang.System.Logger.Level;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/**
 * The city as it was before the running command, which is kept when the command finds something.
 */
@RequiredArgsConstructor
final class BeforeCity {

  private static final System.Logger LOG = System.getLogger(BeforeCity.class.getName());

  private final ReportFolder report;
  private final PlayedCity played;
  private byte @Nullable [] bytes;
  private int commands;

  /** Remembers the city, before a command changes it. */
  void remember() throws CommandException {
    commands++;
    bytes = report.isKept() && played.isPlaying() ? played.current().storage().toBytes() : null;
  }

  /** Keeps the remembered city and returns the name of its file, null without one. */
  @Nullable String ofFinding(Finding finding) {
    if (bytes == null) {
      return null;
    }
    try {
      String name = "before-" + commands + ".cty";
      report.keep(name, bytes);
      return name;
    } catch (IOException e) {
      // no warning: the game did nothing wrong, and the finding stands without the city
      LOG.log(Level.INFO, "Cannot keep the city before finding " + finding.id(), e);
      return null;
    }
  }
}
