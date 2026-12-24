package micropolisj.presentation.client.newcity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;
import lombok.Getter;
import micropolisj.gameplay.setting.GameLevel;

/**
 * What the "new city" window decides: the map shown, the maps before and after it, the difficulty
 * and what leaving the window means. Free of any UI toolkit; the thread that shows it calls all
 * methods except {@link #generateMap()}, which may run on another thread.
 */
public final class NewCityChooser {
  private final Supplier<NewMap> maps;
  private final boolean showCancelOption;
  private final Runnable onLeave;
  private final Deque<NewMap> previousMaps = new ArrayDeque<>();
  private final Deque<NewMap> nextMaps = new ArrayDeque<>();

  private Runnable onMapMade = () -> {};

  /** The map currently shown. */
  @Getter private NewMap shownMap;

  /** The selected difficulty. */
  @Getter private int level;

  /**
   * @param maps generates the maps to choose from; the first one is shown at once
   * @param initialLevel the preselected difficulty
   * @param showCancelOption whether the window was opened from a running game, so that leaving
   *     cancels instead of founding a city
   * @param onLeave cancels the window
   */
  public NewCityChooser(
      Supplier<NewMap> maps, int initialLevel, boolean showCancelOption, Runnable onLeave) {
    this.maps = maps;
    this.showCancelOption = showCancelOption;
    this.onLeave = onLeave;
    shownMap = maps.get();
    selectLevel(initialLevel);
  }

  /**
   * Runs {@code made} for the map shown now and for each newly generated one as it is shown, on the
   * thread that shows the window.
   */
  public void announceMaps(Runnable made) {
    onMapMade = made;
    made.run();
  }

  /** Selects the given difficulty, for example after the player changed it in the settings. */
  public void selectLevel(int newLevel) {
    level = Math.clamp(newLevel, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
  }

  /** The number of the shown map, counted from 1 for the first one of this chooser. */
  public int getMapNumber() {
    return previousMaps.size() + 1;
  }

  public boolean hasPrevious() {
    return !previousMaps.isEmpty();
  }

  /** Whether a map after the shown one was generated before, so that no new one is needed. */
  public boolean hasNextReady() {
    return !nextMaps.isEmpty();
  }

  /** Generates another map without changing the state, so it may run off the UI thread. */
  public NewMap generateMap() {
    return maps.get();
  }

  public void showPrevious() {
    if (previousMaps.isEmpty()) {
      return;
    }
    nextMaps.push(shownMap);
    shownMap = previousMaps.pop();
  }

  /** Shows the map after the shown one that was generated before; nothing if there is none. */
  public void showReadyNext() {
    if (nextMaps.isEmpty()) {
      return;
    }
    previousMaps.push(shownMap);
    shownMap = nextMaps.pop();
  }

  /** Shows a map from {@link #generateMap()} after the shown one. */
  public void showGenerated(NewMap map) {
    previousMaps.push(shownMap);
    shownMap = map;
    onMapMade.run();
  }

  /** Founds the city on the shown map with the selected difficulty. */
  public void found() {
    shownMap.play().accept(level);
  }

  /**
   * The safe way out of a stray key press or the close button: cancels, or at the first start,
   * where there is no city to return to, founds the city on the shown map.
   */
  public void dismiss() {
    if (showCancelOption) {
      onLeave.run();
    } else {
      found();
    }
  }
}
