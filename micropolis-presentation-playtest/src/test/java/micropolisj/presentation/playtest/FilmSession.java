package micropolisj.presentation.playtest;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.input.CommandReader;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import micropolisj.presentation.playtest.report.ReportFolder;

/** A session that films with a fake studio and a fake ffmpeg. */
final class FilmSession {

  static final String NEW = "{'command':'new','seed':42}";

  private final CommandReader reader = new CommandReader();
  private final PlaytestSession session;

  FilmSession(Path folder, FakeStudio studio, FakeFfmpeg ffmpeg) throws IOException {
    ReportFolder report = ReportFolder.open(folder);
    session =
        new PlaytestSession(
            100,
            new Inspector(new Findings(), () -> 0),
            null,
            report,
            new RecordedCityFiles(report),
            studio,
            ffmpeg::start);
  }

  /** Runs the commands and returns the last answer. */
  String run(String... commands) throws CommandException {
    String answer = "";
    for (String command : commands) {
      for (Command<?> read : reader.read(command.replace('\'', '"'))) {
        answer = Protocol.JSON.writeValueAsString(session.execute(read));
      }
    }
    return answer;
  }

  int stepsTaken() {
    return session.stepsTaken();
  }
}
