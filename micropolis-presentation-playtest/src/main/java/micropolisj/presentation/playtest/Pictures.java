package micropolisj.presentation.playtest;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.answer.FilmOutcome;
import micropolisj.presentation.playtest.answer.PictureOutcome;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.command.CityCamera;
import micropolisj.presentation.playtest.command.FilmCommand;
import micropolisj.presentation.playtest.command.ScreenshotCommand;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/** The pictures of a session, which go into its report folder. */
@RequiredArgsConstructor
final class Pictures implements CityCamera {

  private static final System.Logger LOG = System.getLogger(Pictures.class.getName());

  private final @Nullable CityPainter painter;
  private final ReportFolder report;
  private final PlayedCity played;
  private final Findings findings;
  private int count;

  private final Films films;

  @Override
  public FilmOutcome film(FilmCommand command) throws CommandException {
    return films.make(played.wholeCity(), command);
  }

  /** Takes the picture a command asks for. */
  @Override
  public PictureOutcome take(ScreenshotCommand command) throws CommandException {
    City city = played.wholeCity();
    if (!report.isKept()) {
      throw new CommandException("pictures need the option --report");
    }
    if (painter == null) {
      throw new CommandException("this program cannot draw, start it from the game JAR");
    }
    Finding finding = finding(command.finding());
    PictureRequest request =
        PictureFraming.request(city.getCityMap(), command, finding, played.getEvents().history());
    try {
      return new PictureOutcome(write(painter, city, request, finding).toString());
    } catch (IOException e) {
      throw new CommandException("cannot take the picture: " + e.getMessage(), e);
    }
  }

  /**
   * The evidence of a new finding: the map around its tile, or the whole map. Null if there is no
   * report folder, painter or city, or painting fails, because the finding counts without it.
   */
  @Nullable String ofFinding(Finding finding) {
    if (painter == null || !report.isKept() || !played.isPlaying()) {
      return null;
    }
    try {
      City city = played.wholeCity();
      ScreenshotCommand whole =
          new ScreenshotCommand(null, null, null, null, null, null, null, null, null);
      Path file =
          write(
              painter,
              city,
              PictureFraming.request(
                  city.getCityMap(), whole, finding, played.getEvents().history()),
              finding);
      return String.valueOf(file.getFileName());
    } catch (CommandException | IOException e) {
      // no warning: the game did nothing wrong, and the finding stands without a picture
      LOG.log(System.Logger.Level.INFO, "Cannot take the picture of a finding", e);
      return null;
    }
  }

  private Path write(CityPainter by, City city, PictureRequest request, @Nullable Finding finding)
      throws IOException {
    byte[] png = by.paint(city, request);
    count++;
    String name =
        "seed"
            + played.getSeed()
            + "-week"
            + city.getSimulation().time().getCityTime()
            + (finding == null ? "" : "-" + finding.id())
            + "-"
            + request.view().name().toLowerCase(Locale.ROOT)
            + "-"
            + count
            + ".png";
    return report.keep(name, png);
  }

  private @Nullable Finding finding(@Nullable String id) throws CommandException {
    if (id == null) {
      return null;
    }
    return findings.all().stream()
        .filter(known -> known.id().equals(id))
        .findFirst()
        .orElseThrow(() -> new CommandException("no finding " + id));
  }
}
