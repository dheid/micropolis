package micropolisj.presentation.playtest.report;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;

/** What a report folder says about its session. It comes from anyone, so all of it is checked. */
record RecordedReport(SessionRecord session, List<Finding> findings) {

  static RecordedReport read(Path folder) throws IOException, CommandException {
    SessionRecord session = readJson(folder, ReportFolder.SESSION_FILE, new TypeReference<>() {});
    if (session == null
        || Stream.of(session.version(), session.build()).anyMatch(Objects::isNull)
        || session.maxSteps() <= 0
        || session.maxCommands() <= 0) {
      throw new CommandException("not a report: no session in " + ReportFolder.SESSION_FILE);
    }
    List<Finding> findings = readJson(folder, ReportFolder.FINDINGS_FILE, new TypeReference<>() {});
    if (findings == null || !findings.stream().allMatch(RecordedReport::isComplete)) {
      throw new CommandException("not a report: no findings in " + ReportFolder.FINDINGS_FILE);
    }
    return new RecordedReport(session, findings);
  }

  private static boolean isComplete(Finding finding) {
    return finding != null
        && Stream.of(
                finding.id(),
                finding.check(),
                finding.kind(),
                finding.severity(),
                finding.fingerprint(),
                finding.detail())
            .allMatch(Objects::nonNull);
  }

  private static <T> T readJson(Path folder, String file, TypeReference<T> type)
      throws IOException, CommandException {
    try {
      return Protocol.JSON.readValue(Files.readString(folder.resolve(file), UTF_8), type);
    } catch (JacksonException e) {
      throw new CommandException("not a report: " + file + ": " + e.getOriginalMessage(), e);
    }
  }
}
