package micropolisj.presentation.playtest;

import java.util.function.LongSupplier;
import micropolisj.presentation.playtest.answer.StatusReport;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.Playing;
import micropolisj.presentation.playtest.forecast.Outlook;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/** A game played by commands. */
final class PlaytestSession implements Game<StatusReport> {

  private final PlayedCity played = new PlayedCity();
  private final Findings collected;
  private final Inspector inspector;
  private final SessionCommands session;
  private final Playing playing;
  private final BeforeCity before;
  private final CityHistory history;

  PlaytestSession(int maxSteps) {
    this(maxSteps, new Findings(), System::nanoTime);
  }

  /** A session that keeps and paints nothing. */
  PlaytestSession(int maxSteps, Findings findings, LongSupplier nanos) {
    this(maxSteps, findings, nanos, null, ReportFolder.none());
  }

  PlaytestSession(
      int maxSteps,
      Findings findings,
      LongSupplier nanos,
      @Nullable CityPainter painter,
      ReportFolder report) {
    this(maxSteps, new Inspector(findings, nanos), painter, report, new RecordedCityFiles(report));
  }

  PlaytestSession(
      int maxSteps,
      Inspector inspector,
      @Nullable CityPainter painter,
      ReportFolder report,
      CityFiles files) {
    Findings findings = inspector.getFindings();
    this.collected = findings;
    this.inspector = inspector;
    session = new SessionCommands(played, maxSteps, inspector, files);
    Pictures pictures = new Pictures(painter, report, played, findings);
    findings.setCamera(pictures::ofFinding);
    history = new CityHistory(files);
    before = new BeforeCity(report, played);
    findings.setEvidence(before::ofFinding);
    playing =
        new CommandHandlers(
            session,
            new PlayCommands(played),
            new OptionCommands(played),
            new ViewCommands(played, new Forecasts(history)),
            pictures);
  }

  @Override
  public Record execute(Command<?> command) throws CommandException {
    before.remember();
    Record result = command.execute(playing);
    history.record(command, result);
    played.inspect(inspector);
    return result;
  }

  /** The values a forecast compares, as they are now. */
  Outlook outlook() throws CommandException {
    return Outlook.from(played.current().reported());
  }

  @Override
  public boolean isStepLimitReached() {
    return session.isStepLimitReached();
  }

  @Override
  public int stepsTaken() {
    return session.stepsTaken();
  }

  @Override
  public Findings findings() {
    return collected;
  }

  @Override
  public int week() {
    return played.week();
  }

  @Override
  public @Nullable StatusReport summary() {
    return played.summary();
  }
}
