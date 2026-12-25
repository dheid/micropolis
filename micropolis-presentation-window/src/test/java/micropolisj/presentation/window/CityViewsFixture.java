package micropolisj.presentation.window;

import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.hint.Hints;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.ScoreKeeper;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.compose.demand.DemandGaugePanel;
import micropolisj.presentation.compose.map.CityMapState;
import org.jspecify.annotations.NullMarked;

/** Builds the views of a city without a window. */
@NullMarked
final class CityViewsFixture {
  private CityViewsFixture() {}

  /** The views of a window, showing {@code city}. */
  static CityViews viewsOf(City city) {
    return viewsOf(city, new UserSettings(new FakePreferenceStore()));
  }

  /** The views of a window of a player with the settings, showing {@code city}. */
  static CityViews viewsOf(City city, UserSettings settings) {
    // a supplier of the city would keep it in memory, and nothing asks for a preview here
    return viewsOf(
        city,
        settings,
        () -> {
          throw new IllegalStateException("no preview expected");
        },
        Runnable::run);
  }

  /** The same views, which forecast in the {@code played} city on {@code background}. */
  static CityViews viewsOf(
      City city, UserSettings settings, Supplier<City> played, Executor background) {
    // nothing enters the list without a run, so the folder stays untouched
    return viewsOf(city, settings, played, background, keptScores(Path.of("build", "test-home")));
  }

  /** The same views, which enter results into {@code scores}. */
  static CityViews viewsOf(
      City city,
      UserSettings settings,
      Supplier<City> played,
      Executor background,
      KeptScores scores) {
    CityMapState map = new CityMapState(city.getMapSource(), 16, new FakeScheduler());
    WindowViews shown = MiniMaps.forMap(city.getMapSource(), map);
    NotificationBoard board =
        new NotificationBoard(city.getMapSource(), rule -> false, () -> GameMode.CLASSIC);
    MessageLog messages = new MessageLog();
    Tutorial tutorial = new Tutorial();
    CityViews views =
        new CityViews(
            map,
            shown.getMiniMap(),
            SidePanels.create(shown, board),
            new DemandGaugePanel(InterfaceTheme.LIGHT, 1),
            new GraphBoard(
                city.getHistory(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings())),
            board,
            messages,
            new StatusBarModel(),
            new TileAnimation(),
            tutorial,
            Hints.watching(settings, board, messages, tutorial, CityViews.watched(city)),
            CityViews.previews(played, settings, map, background, Runnable::run),
            new ScoreKeeper(scores, Clock.systemUTC(), result -> {}));
    views.show(city);
    return views;
  }

  /** A list in {@code folder}, written at once. */
  static KeptScores keptScores(Path folder) {
    return new KeptScores(folder, Clock.systemUTC(), Runnable::run);
  }
}
