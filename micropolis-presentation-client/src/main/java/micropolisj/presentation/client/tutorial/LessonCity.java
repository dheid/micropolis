package micropolisj.presentation.client.tutorial;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.gameplay.view.ZoneQuery;

/** The parts of a city that a lesson watches. */
public record LessonCity(
    TileView tiles,
    ZoneQuery zones,
    IntSupplier population,
    IntSupplier funds,
    IntSupplier cityTime,
    Supplier<CityOptions> options,
    CityEventSource events,
    CityOverlays overlays,
    LessonAccounts accounts) {

  /** Whether the city plays the modern mode with all its rules, which the lessons are about. */
  boolean hasAllModernRules() {
    CityOptions now = options.get();
    return now.mode() == GameMode.MODERN
        && now.rules().containsAll(GameMode.MODERN.startingRules());
  }
}
