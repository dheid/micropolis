package micropolisj.presentation.window;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.AutoFollow;
import micropolisj.presentation.client.map.DragPan;
import micropolisj.presentation.client.map.MapCursor;
import micropolisj.presentation.client.map.MapInput;
import micropolisj.presentation.client.map.MapPointer;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.map.MapWheel;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.pie.PieMenu;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tool.PointerTools;
import micropolisj.presentation.compose.map.CityMapState;
import org.jspecify.annotations.Nullable;

/** The controls of the large map: zoom, keyboard cursor, pointer, wheel and following events. */
final class MapControls {
  private final CityMapState map;
  private final PointerTools tools;
  private final UserSettings settings;
  private final AutoFollow autoFollow;
  private final PieMenu pie;

  @Getter(AccessLevel.PACKAGE)
  private final MapZoom zoom;

  @Getter(AccessLevel.PACKAGE)
  private final MapCursor cursor;

  /**
   * @param autoGo whether the city wants the view to follow its events
   */
  MapControls(
      CityMapState map,
      PointerTools tools,
      UserSettings settings,
      BooleanSupplier autoGo,
      Scheduler timers,
      Predicate<MicropolisTool> offers,
      Consumer<MicropolisTool> choose) {
    this.map = map;
    this.tools = tools;
    this.settings = settings;
    zoom = new MapZoom(map.getView(), settings, map.getGlide());
    cursor = new MapCursor(map.getView(), tools);
    pie = new PieMenu(map.getView(), timers, () -> settings.getOptions().pieMenu(), offers, choose);
    autoFollow = new AutoFollow(autoGo, tools::isDrawing, map.getView());
  }

  /**
   * Lets the map react to pointer, wheel and focus.
   *
   * @param spaceHeld whether the space bar is held, which turns a drag into panning
   * @param guard runs a reaction and reports its errors
   */
  void connect(BooleanSupplier spaceHeld, Consumer<Runnable> guard) {
    MapView view = map.getView();
    MapPointer pointer =
        new MapPointer(
            view, tools, cursor, new DragPan(view, spaceHeld), map.getTools()::hideCursor, pie);
    MapWheel wheel = new MapWheel(() -> settings.getOptions().wheel(), zoom::step, view);
    map.setInput(new MapInput(pointer, wheel, cursor, pie, cursor::show, guard));
  }

  /** Draws the map with the motion and the smoothing that the stored options ask for. */
  void showOptions() {
    map.setReducedMotion(settings.getOptions().reducedMotion());
    map.setInterpolationMode(settings.getOptions().interpolation());
  }

  /** Moves the view to the place of an event, if the city wants that. */
  void follow(@Nullable CityLocation location) {
    autoFollow.follow(location);
  }

  /** Whether the player sees the whole tile, so that its sound belongs to the view. */
  boolean isOnScreen(CityLocation location) {
    return map.getView().showsWhole(location);
  }
}
