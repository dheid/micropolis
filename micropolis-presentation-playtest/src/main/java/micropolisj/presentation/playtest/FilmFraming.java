package micropolisj.presentation.playtest;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.setting.EffectPresets;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.playtest.command.FilmCommand;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Turns a film command into what the studio is asked for. */
final class FilmFraming {

  private static final int DEFAULT_TILE = 16;
  private static final int DEFAULT_FPS = 30;
  private static final int MOST_FPS = 60;

  /** The whole map at 32 pixels per tile; every pixel takes four bytes in several buffers. */
  private static final long MOST_PIXELS = 3840L * 3200;

  /** The request for a film of a map of that size, with effects only in the modern mode. */
  static FilmRequest request(int columns, int rows, GameMode mode, FilmCommand command)
      throws CommandException {
    Speed speed = speed(command.speed());
    int zoom = zoom(command.zoom());
    Integer chosenFps = command.fps();
    int fps = chosenFps == null ? DEFAULT_FPS : Range.require(chosenFps, 1, MOST_FPS);
    LocalTime time = command.time();
    return new FilmRequest(
        requireFilmable(area(columns, rows, command), zoom),
        zoom,
        effects(mode, command.effects()),
        fps,
        time == null ? LocalTime.NOON : time,
        speed);
  }

  private static Speed speed(@Nullable Speed chosen) throws CommandException {
    if (chosen == Speed.PAUSED) {
      throw new CommandException("a paused game does not move, choose another speed");
    }
    return chosen == null ? Speed.NORMAL : chosen;
  }

  private static int zoom(@Nullable Integer chosen) throws CommandException {
    int zoom = chosen == null ? DEFAULT_TILE : chosen;
    if (Arrays.stream(ZoomLevels.all()).noneMatch(level -> level == zoom)) {
      throw new CommandException("zoom is one of " + Arrays.toString(ZoomLevels.all()));
    }
    return zoom;
  }

  private static TileArea requireFilmable(TileArea area, int zoom) throws CommandException {
    long width = (long) area.width() * zoom;
    long height = (long) area.height() * zoom;
    if (width * height > MOST_PIXELS) {
      throw new CommandException(
          "the film has "
              + width
              + "x"
              + height
              + " pixels, more than "
              + MOST_PIXELS
              + ": choose a smaller zoom or part of the map");
    }
    return area;
  }

  private static Set<EffectSwitch> effects(GameMode mode, @Nullable Set<EffectSwitch> wanted)
      throws CommandException {
    boolean modern = mode == GameMode.MODERN;
    if (wanted == null) {
      return modern ? onByDefault() : Set.of();
    }
    if (!modern && !wanted.isEmpty()) {
      throw new CommandException("effects need the modern mode: set MODERN_MODE first");
    }
    return wanted;
  }

  private static Set<EffectSwitch> onByDefault() {
    return EffectSwitch.all().stream()
        .filter(EffectPresets::isOnByDefault)
        .collect(Collectors.toUnmodifiableSet());
  }

  private static TileArea area(int mapColumns, int mapRows, FilmCommand command)
      throws CommandException {
    Integer x = command.x();
    Integer y = command.y();
    Integer columns = command.width();
    Integer rows = command.height();
    long given = Stream.of(x, y, columns, rows).filter(Objects::nonNull).count();
    if (given == 0) {
      return new TileArea(0, 0, mapColumns, mapRows);
    }
    if (x == null || y == null || columns == null || rows == null) {
      throw new CommandException("x, y, width and height go together");
    }
    int left = Range.require(x, 0, mapColumns - 1);
    int top = Range.require(y, 0, mapRows - 1);
    return new TileArea(
        left,
        top,
        Range.require(columns, 1, mapColumns - left),
        Range.require(rows, 1, mapRows - top));
  }

  private FilmFraming() {}
}
