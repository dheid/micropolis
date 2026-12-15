package micropolisj.presentation.playtest.report;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.jspecify.annotations.Nullable;

/** The files of a report folder that tell what a session was and what it found. */
@RequiredArgsConstructor
public final class ReportSummary {

  private static final String VERDICTS_FILE = "verdicts.json";
  private static final String DESCRIPTION_FILE = "report.md";

  private final ReportFolder folder;
  private @Nullable SessionRecord session;

  /** Keeps what a replay needs to know about the session. */
  public void begin(SessionRecord started) throws IOException {
    session = started;
    folder.write(ReportFolder.SESSION_FILE, line(started));
    describe(List.of(), Map.of());
  }

  /** Replaces the list of all findings, so that it is there even if the session dies. */
  public void findings(List<Finding> findings) throws IOException {
    folder.write(ReportFolder.FINDINGS_FILE, line(findings));
    describe(findings, Map.of());
  }

  /** Adds the verdicts of a replay to a finished session. */
  void judged(SessionRecord recorded, List<Finding> findings, List<ReplayedFinding> judged)
      throws IOException {
    session = recorded;
    folder.write(VERDICTS_FILE, line(judged));
    describe(
        findings,
        judged.stream()
            .collect(
                Collectors.toMap(
                    ReplayedFinding::fingerprint,
                    ReplayedFinding::verdict,
                    (first, second) -> first)));
  }

  private static String line(Object value) {
    return Protocol.JSON.writeValueAsString(value) + "\n";
  }

  private void describe(List<Finding> findings, Map<String, Verdict> verdicts) throws IOException {
    String name = folder.name();
    if (session != null && name != null) {
      folder.write(DESCRIPTION_FILE, ReportDescription.render(session, name, findings, verdicts));
    }
  }
}
