package micropolisj.presentation.client.report;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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
 * A report of a problem from the game: removes personal data, saves the report and, when the player
 * says so, sends it or opens the public bug report form of the repository.
 *
 * <p>The evidence is what the game itself knows about the problem; the city gives the bytes of a
 * city file of the current city; the browser opens an address and tells whether it started.
 */
@RequiredArgsConstructor
public final class ProblemReport {

  private static final Logger LOG = LoggerFactory.getLogger(ProblemReport.class);

  private final ReportEnvironment environment;
  private final Anonymizer anonymizer;
  private final ReportEvidence evidence;
  private final Supplier<byte[]> city;
  private final ReportStore store;
  private final ReportService service;
  private final Predicate<URI> browser;

  /**
   * A report of the running game for the player who is logged in.
   *
   * @param trace the stack trace of an unexpected error, empty if there was none
   */
  public static ProblemReport ofPlayer(
      String trace,
      SessionRecord session,
      GameState state,
      Supplier<byte[]> city,
      Predicate<URI> browser) {
    Properties system = System.getProperties();
    return new ProblemReport(
        ReportEnvironment.describe(BuildInfo.current(), RuntimeInfo.current(), Locale.getDefault()),
        new Anonymizer(system.getProperty("user.name", ""), system.getProperty("user.home", "")),
        ReportEvidence.gather(
            trace, session, state, SystemFacts.read(system, System::getenv, Runtime.getRuntime())),
        city,
        ReportStore.ofPlayer(system),
        HttpReportService.ofGame(system),
        browser);
  }

  /** What is sent if the player has written that; the first line of an error stands for nothing. */
  public IssueReport prepare(String happened) {
    String told = happened.isBlank() ? evidence.trace().lines().findFirst().orElse("") : happened;
    return new IssueReport(
        anonymizer.clean(told),
        anonymizer.clean(evidence.actions()),
        environment,
        anonymizer.clean(evidence.details()),
        anonymizer.clean(evidence.logs()));
  }

  /**
   * Packs a report; it reads the city, so it is called where the city may be read.
   *
   * @param picture the picture of the game window as PNG, empty if the player leaves it out
   */
  public ReportParcel pack(
      String happened, String replyTo, Optional<byte[]> picture, boolean withCity) {
    List<ReportFile> files = new ArrayList<>();
    picture.map(ReportFile::picture).ifPresent(files::add);
    if (withCity) {
      files.add(ReportFile.city(city.get()));
    }
    return new ReportParcel(prepare(happened), replyTo.strip(), files);
  }

  /** Saves the report on this computer and returns the folder, empty if that failed. */
  public Optional<Path> save(ReportParcel parcel) {
    String text = parcel.report().text() + "\n" + parcel.formAddress() + "\n";
    try {
      return Optional.of(store.save(text, parcel.files()));
    } catch (IOException e) {
      LOG.warn("Cannot save the report", e);
      return Optional.empty();
    }
  }

  /** Sends the report over the network, which takes a while, and tells whether it arrived. */
  public boolean deliver(ReportParcel parcel) {
    return service.deliver(parcel);
  }

  /** Opens the public form with the report filled in and tells whether a browser started. */
  public boolean openForm(ReportParcel parcel) {
    return browser.test(parcel.formAddress());
  }
}
