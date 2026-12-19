package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.CityOptions;

/**
 * What the menus show of the game: the ticked options, the recent cities and which items are on
 * offer. Listeners learn of each change.
 */
@Getter(AccessLevel.PACKAGE)
public final class MenuState {
  private final List<Runnable> listeners = new ArrayList<>();
  private CityOptions options;
  private boolean soundOn;
  private boolean announcesScenario;
  private boolean smoothScaling;
  private boolean pieMenu;
  private boolean undoOffered;
  private boolean secretsOffered;
  private boolean autosavesAvailable;
  private List<String> recentCities = List.of();

  /** A state that shows the options of the city that is played first. */
  public MenuState(CityOptions initialOptions) {
    options = initialOptions;
  }

  /** Takes over the state of the city and the settings. */
  public void showOptions(
      CityOptions cityOptions,
      boolean sound,
      boolean announceScenario,
      InterpolationMode interpolation,
      boolean undo,
      boolean pieMenuOn) {
    options = cityOptions;
    soundOn = sound;
    announcesScenario = announceScenario;
    smoothScaling = interpolation == InterpolationMode.BILINEAR;
    undoOffered = undo;
    pieMenu = pieMenuOn;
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

  /** Offers to restore an autosave only if there is one. */
  public void showAutosaves(boolean available) {
    autosavesAvailable = available;
    changed();
  }

  /** Calls {@code listener} on each change; the result stops that. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void changed() {
    List.copyOf(listeners).forEach(Runnable::run);
  }
}
