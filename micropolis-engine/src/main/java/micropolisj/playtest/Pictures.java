package micropolisj.playtest;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.MapState;
import micropolisj.playtest.answer.PictureOutcome;
import micropolisj.playtest.check.Finding;
import micropolisj.playtest.check.Findings;
import micropolisj.playtest.command.CityCamera;
import micropolisj.playtest.command.ScreenshotCommand;
import micropolisj.playtest.picture.CityPainter;
import micropolisj.playtest.picture.PictureRequest;
import micropolisj.playtest.picture.PictureView;
import micropolisj.playtest.picture.Tile;
import micropolisj.playtest.picture.TileArea;
import micropolisj.playtest.protocol.CommandException;
import micropolisj.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/** The pictures of a session, which go into its report folder. */
@RequiredArgsConstructor
final class Pictures implements CityCamera {

  private static final System.Logger LOG = System.getLogger(Pictures.class.getName());

  /** The pixels per tile of the original graphics. */
  private static final int NATIVE_TILE = 16;

  private static final int SMALLEST_TILE = 2;

  /** The longer edge of a map picture without zoom stays within this, to save tokens. */
  private static final int SMALL_PIXELS = 640;

  /** The edge of the map section around the tile of a finding. */
  private static final int TILES_AROUND_FINDING = 20;

  private final @Nullable CityPainter painter;
  private final ReportFolder report;
  private final PlayedCity played;
  private final Findings findings;
  private int count;

  /** Takes the picture a command asks for. */
  @Override
  public PictureOutcome take(ScreenshotCommand command) throws CommandException {
    Micropolis city = played.current();
    if (!report.isKept()) {
      throw new CommandException("pictures need the option --report");
    }
    if (painter == null) {
      throw new CommandException("this program cannot draw, start it from the game JAR");
    }
    Finding finding = finding(command.finding());
    PictureRequest request = request(city, command, finding);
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
      Micropolis city = played.current();
      ScreenshotCommand whole =
          new ScreenshotCommand(null, null, null, null, null, null, null, null);
      Path file = write(painter, city, request(city, whole, finding), finding);
      return String.valueOf(file.getFileName());
    } catch (CommandException | IOException e) {
      // no warning: the game did nothing wrong, and the finding stands without a picture
      LOG.log(System.Logger.Level.INFO, "Cannot take the picture of a finding", e);
      return null;
    }
  }

  private Path write(
      CityPainter by, Micropolis city, PictureRequest request, @Nullable Finding finding)
      throws IOException {
    byte[] png = by.paint(city, request);
    count++;
    String name =
        "seed"
            + played.getSeed()
            + "-week"
            + city.getCityTime()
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

  private PictureRequest request(
      Micropolis city, ScreenshotCommand command, @Nullable Finding finding)
      throws CommandException {
    PictureView view = command.view() == null ? PictureView.MAP : command.view();
    Tile mark = mark(command, finding);
    if (view == PictureView.ZONE && mark == null) {
      throw new CommandException("ZONE needs x and y");
    }
    TileArea area = area(city, view, command, mark);
    Integer zoom = command.zoom();
    int tileSize =
        zoom == null ? smallTileSize(area) : Range.require(zoom, SMALLEST_TILE, NATIVE_TILE);
    MapState overlay = command.overlay() == null ? MapState.ALL : command.overlay();
    return new PictureRequest(view, area, tileSize, overlay, mark, played.getEvents().history());
  }

  private static @Nullable Tile mark(ScreenshotCommand command, @Nullable Finding finding) {
    // x and y of a map section are its corner, not a tile to frame
    if (finding == null && command.width() != null) {
      return null;
    }
    Integer x = finding == null ? command.x() : finding.x();
    Integer y = finding == null ? command.y() : finding.y();
    return x == null || y == null ? null : new Tile(x, y);
  }

  private static TileArea area(
      Micropolis city, PictureView view, ScreenshotCommand command, @Nullable Tile mark)
      throws CommandException {
    TileArea whole = new TileArea(0, 0, city.getWidth(), city.getHeight());
    if (view != PictureView.MAP) {
      if (mark != null) {
        Range.require(mark.x(), 0, city.getWidth() - 1);
        Range.require(mark.y(), 0, city.getHeight() - 1);
      }
      return whole;
    }
    if (command.x() == null
        && command.y() == null
        && command.width() == null
        && command.height() == null) {
      return mark == null ? whole : around(whole, mark);
    }
    return section(city, command);
  }

  private static TileArea section(Micropolis city, ScreenshotCommand command)
      throws CommandException {
    Integer x = command.x();
    Integer y = command.y();
    Integer width = command.width();
    Integer height = command.height();
    if (x == null || y == null || width == null || height == null) {
      throw new CommandException("x, y, width and height go together");
    }
    int left = Range.require(x, 0, city.getWidth() - 1);
    int top = Range.require(y, 0, city.getHeight() - 1);
    return new TileArea(
        left,
        top,
        Range.require(width, 1, city.getWidth() - left),
        Range.require(height, 1, city.getHeight() - top));
  }

  private static TileArea around(TileArea map, Tile tile) {
    int half = TILES_AROUND_FINDING / 2;
    int left = Math.clamp(tile.x() - half, 0, map.width() - TILES_AROUND_FINDING);
    int top = Math.clamp(tile.y() - half, 0, map.height() - TILES_AROUND_FINDING);
    return new TileArea(left, top, TILES_AROUND_FINDING, TILES_AROUND_FINDING);
  }

  private static int smallTileSize(TileArea area) {
    int longer = Math.max(area.width(), area.height());
    return Math.clamp(SMALL_PIXELS / longer, SMALLEST_TILE, NATIVE_TILE);
  }
}
