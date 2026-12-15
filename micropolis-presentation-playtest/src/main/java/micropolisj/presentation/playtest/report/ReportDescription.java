package micropolisj.presentation.playtest.report;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import micropolisj.presentation.playtest.check.Finding;
import org.jspecify.annotations.Nullable;

/** The short description of a report folder, for a developer to read. */
final class ReportDescription {

  private ReportDescription() {}

  static String render(
      SessionRecord session, String folder, List<Finding> findings, Map<String, Verdict> verdicts) {
    String head =
        "# Playtest report\n\nFound with Micropolis "
            + session.version()
            + " (build "
            + session.build()
            + "), playtest protocol "
            + session.protocol()
            + ".\n\nReplay it, without any AI, from the folder that holds this one:\n\n"
            + "    java -cp micropolis-"
            + session.version()
            + ".jar micropolisj.presentation.playtest.Playtest --replay \""
            + folder
            + "\"\n\n";
    if (findings.isEmpty()) {
      return head + "No findings.\n";
    }
    return head
        + findings.stream()
            .map(finding -> describe(finding, verdicts.get(finding.fingerprint())))
            .collect(Collectors.joining("\n"));
  }

  private static String describe(Finding finding, @Nullable Verdict verdict) {
    StringBuilder text =
        new StringBuilder(256)
            .append("## ")
            .append(finding.id())
            .append(": ")
            .append(finding.check())
            .append(' ')
            .append(finding.kind())
            .append("\n\n- Verdict: ")
            .append(verdict == null ? "not replayed yet" : verdict)
            .append("\n- Severity: ")
            .append(finding.severity())
            .append(", week ")
            .append(finding.week())
            .append("\n- Fingerprint: ")
            .append(finding.fingerprint())
            .append("\n- Detail: ")
            .append(finding.detail().replaceAll("\\R", " "))
            .append('\n');
    if (finding.city() != null) {
      text.append("- City before: ").append(finding.city()).append('\n');
    }
    if (finding.picture() != null) {
      text.append("- Picture: ").append(finding.picture()).append('\n');
    }
    return text.toString();
  }
}
