package micropolisj.presentation.playtest.report;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.Playtest;
import micropolisj.presentation.playtest.PlaytestRunner;
import micropolisj.presentation.playtest.ReplayedCityFiles;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;

/** Plays the commands of a report folder again and judges its findings. */
@RequiredArgsConstructor
public final class Replay {

  /** The folder within the report that holds what the replay itself writes. */
  private static final String OUTPUT = "replay";

  private final Path folder;

  public int run(PrintStream out) throws IOException, CommandException {
    RecordedReport original = RecordedReport.read(folder);
    SessionRecord recorded = original.session();
    List<Finding> findings = original.findings();
    Path output = folder.resolve(OUTPUT);
    SessionRecord replayed = SessionRecord.current(recorded.maxSteps(), recorded.maxCommands());
    ReportFolder report = ReportFolder.open(output);
    report.getSummary().begin(replayed);
    Findings seen = new Findings();
    try (BufferedReader commands =
        Files.newBufferedReader(folder.resolve(ReportFolder.COMMANDS_FILE), UTF_8)) {
      int exitCode =
          Playtest.play(
              replayed,
              new Inspector(seen, System::nanoTime),
              report,
              new ReplayedCityFiles(folder, output),
              commands,
              new PrintWriter(Writer.nullWriter()));
      if (exitCode == PlaytestRunner.INTERNAL_ERROR) {
        return exitCode;
      }
    }
    return judge(recorded, replayed, findings, seen, out);
  }

  private int judge(
      SessionRecord recorded,
      SessionRecord replayed,
      List<Finding> findings,
      Findings seen,
      PrintStream out)
      throws IOException {
    Set<String> again = seen.all().stream().map(Finding::fingerprint).collect(Collectors.toSet());
    List<ReplayedFinding> judged =
        findings.stream()
            .map(finding -> ReplayedFinding.judge(finding, again.contains(finding.fingerprint())))
            .toList();
    ReportFolder.existing(folder).getSummary().judged(recorded, findings, judged);
    out.println(
        Protocol.JSON.writeValueAsString(
            new ReplayAnswer(Protocol.VERSION, recorded, replayed, judged)));
    out.flush();
    return judged.stream().anyMatch(ReplayedFinding::isDefect)
        ? PlaytestRunner.FINDINGS
        : PlaytestRunner.NO_FINDINGS;
  }
}
