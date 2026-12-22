package micropolisj.presentation.window;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.compose.map.CityMapState;
import org.jspecify.annotations.NullMarked;

/** Builds the views of a city without a window. */
@NullMarked
final class CityViewsFixture {
  private CityViewsFixture() {}

  /** The views of a window, showing {@code city}. */
  static CityViews viewsOf(City city) {
    CityMapState map = new CityMapState(city.getMapSource(), 16, new FakeScheduler());
    WindowViews shown = MiniMaps.forMap(city.getMapSource(), map);
    NotificationBoard board =
        new NotificationBoard(city.getMapSource(), rule -> false, () -> GameMode.CLASSIC);
    CityViews views =
        new CityViews(
            map,
            shown.getMiniMap(),
            SidePanels.create(shown, board),
            (demand, events) -> {},
            new GraphBoard(
                city.getHistory(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings())),
            board,
            new MessageLog(),
            new StatusBarModel(),
            new TileAnimation());
    views.show(city);
    return views;
  }
}
