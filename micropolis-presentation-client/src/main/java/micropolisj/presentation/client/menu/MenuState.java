package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.CityOptions;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.layout.ShownViews;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.minimap.MapGroup;
import micropolisj.presentation.client.setting.AudioChannel;
import micropolisj.presentation.client.setting.DisplaySwitch;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * What the menus show of the game: the ticked options, the recent cities and which items are on
 * offer. Listeners learn of each change.
 */
@Getter(AccessLevel.PACKAGE)
public final class MenuState {
  private final List<Runnable> listeners = new ArrayList<>();
  private CityOptions options;
  private Set<AudioChannel> audioOn = Set.of();
  private boolean announcesScenario;
  private boolean smoothScaling;
  private boolean pieMenu;
  private boolean toolPreview;
  private Set<DisplaySwitch> switchedOff = Set.of();
  private boolean undoOffered;
  private boolean secretsOffered;
  private Set<String> finishedLessons = Set.of();
  private boolean autosavesAvailable;
  private boolean timeTravelAvailable;
  private List<String> recentCities = List.of();
  private boolean chalkShown;
  private ShownViews shownViews;
  private final Map<String, Runnable> viewActions;
  private final Runnable flipChalk;

  /** A state that shows the options of the city that is played first and the chalk overlay. */
  public MenuState(CityOptions initialOptions, ChalkBoard chalk, WindowViews views) {
    shownViews = views.shown();
    viewActions = actionsOn(views);
    views.subscribe(() -> {
      if (!shownViews.equals(views.shown())) {
        shownViews = views.shown();
        changed();
      }
    });
    options = initialOptions;
    chalkShown = chalk.isShown();
    flipChalk = () -> chalk.showOverlay(!chalk.isShown());
    // drawing on a hidden overlay shows it again; a stroke itself changes nothing in the menus
    chalk.subscribe(() -> {
      if (chalkShown != chalk.isShown()) {
        chalkShown = chalk.isShown();
        changed();
      }
    });
  }

  /** Takes over the state of the city and the settings. */
  public void showOptions(
      CityOptions cityOptions, GameOptions stored, InterpolationMode interpolation) {
    options = cityOptions;
    audioOn = AudioChannel.switchedOnIn(stored);
    announcesScenario = stored.announceScenario();
    smoothScaling = interpolation == InterpolationMode.BILINEAR;
    undoOffered = stored.undo();
    pieMenu = stored.pieMenu();
    toolPreview = stored.toolPreview();
    switchedOff = stored.switchedOff();
    changed();
  }

  public void showRecentCities(List<String> paths) {
    recentCities = List.copyOf(paths);
    changed();
  }

  /** Offers the list of secrets only once there is one to show. */
  public void showSecrets(boolean anyFound) {
    secretsOffered = anyFound;
    changed();
  }

  /** Marks the lessons of the tutorial the player went through. */
  public void showFinishedLessons(Set<String> keys) {
    finishedLessons = Set.copyOf(keys);
    changed();
  }

  /** Offers to restore an autosave only if there is one. */
  public void showAutosaves(boolean available) {
    autosavesAvailable = available;
    changed();
  }

  /** Offers time travel only while the game keeps earlier moments. */
  public void showTimeTravel(boolean available) {
    timeTravelAvailable = available;
    changed();
  }

  /** Calls {@code listener} on each change; the result stops that. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  // only the actions are kept, so that the menu depends on nothing it need not change
  private static Map<String, Runnable> actionsOn(WindowViews views) {
    Map<String, Runnable> actions = new HashMap<>();
    for (MapGroup group : MapGroup.values()) {
      for (MapState map : group.getStates()) {
        actions.put(group.keyOf(map), () -> views.showMap(map));
      }
    }
    actions.put("menu.view.evaluation", views::toggleEvaluation);
    actions.put("menu.view.graphs", views.getGraphs()::toggle);
    actions.put("menu.view.tools", views.getTools()::toggle);
    actions.put("menu.view.side_panel", views.getSide()::toggle);
    actions.put("menu.view.photo_mode", views.getPhoto()::enter);
    return Map.copyOf(actions);
  }

  private void changed() {
    List.copyOf(listeners).forEach(Runnable::run);
  }
}
