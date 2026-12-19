package micropolisj.presentation.client.report;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.client.text.RuntimeInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A report of a problem from the game: removes personal data, saves the report and opens the bug
 * report form of the repository. Nothing is sent by the game itself.
 *
 * <p>The logs are the stack trace of an unexpected error, empty if there was none; the city gives
 * the bytes of a city file of the current city; the browser opens an address and tells whether it
 * started.
 */
@RequiredArgsConstructor
public final class ProblemReport {

  private static final Logger LOG = LoggerFactory.getLogger(ProblemReport.class);

  private final ReportEnvironment environment;
  private final Anonymizer anonymizer;
  private final String logs;
  private final Supplier<byte[]> city;
  private final ReportStore store;
  private final Predicate<URI> browser;

  /** A report of the running game for the player who is logged in. */
  public static ProblemReport ofPlayer(String logs, Supplier<byte[]> city, Predicate<URI> browser) {
    Properties system = System.getProperties();
    return new ProblemReport(
        ReportEnvironment.describe(BuildInfo.current(), RuntimeInfo.current(), Locale.getDefault()),
        new Anonymizer(system.getProperty("user.name", ""), system.getProperty("user.home", "")),
        logs,
        city,
        ReportStore.ofPlayer(system),
        browser);
  }

  /** What is sent if the player sends the draft now. */
  public IssueReport prepare(ProblemDraft draft) {
    ProblemDraft cleaned =
        new ProblemDraft(
            anonymizer.clean(draft.happened()),
            anonymizer.clean(draft.expected()),
            anonymizer.clean(draft.steps()));
    return IssueAddress.fitting(new IssueReport(cleaned, environment, anonymizer.clean(logs)));
  }

  /**
   * Saves the report and opens the form in the browser.
   *
   * @param picture the picture of the game window as PNG, empty if the player leaves it out
   */
  public SentReport send(ProblemDraft draft, Optional<byte[]> picture, boolean withCity) {
    IssueReport report = prepare(draft);
    URI address = IssueAddress.uriFor(report);
    Optional<Path> folder = save(report.text() + "\n" + address + "\n", picture, withCity);
    return new SentReport(address, folder, browser.test(address));
  }

  private Optional<Path> save(String text, Optional<byte[]> picture, boolean withCity) {
    try {
      Optional<byte[]> saved = withCity ? Optional.of(city.get()) : Optional.empty();
      return Optional.of(store.save(text, picture, saved));
    } catch (IOException e) {
      LOG.warn("Cannot save the report", e);
      return Optional.empty();
    }
  }
}
