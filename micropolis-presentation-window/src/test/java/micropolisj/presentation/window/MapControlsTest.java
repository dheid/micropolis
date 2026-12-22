package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.map.CityMapState;
import org.junit.jupiter.api.Test;

class MapControlsTest {
  private static final CityLocation FAR_AWAY = new CityLocation(100, 80);
  private static final int TILE = 16;

  private final CityMapState map =
      new CityMapState(new City(new Random(1)).getMapSource(), TILE, new FakeScheduler());
  private final UserSettings settings = InMemorySettings.create();
  private boolean autoGo = true;
  private final MapControls controls =
      new MapControls(
          map,
          new ToolFixture().getTools(),
          settings,
          () -> autoGo,
          new FakeScheduler(),
          tool -> true,
          tool -> {});

  private void showTenTiles() {
    map.getView().resize(10 * TILE, 10 * TILE);
  }

  @Test
  void followsAnEventWhenTheCityWantsIt() {
    showTenTiles();

    controls.follow(FAR_AWAY);

    assertThat(controls.isOnScreen(FAR_AWAY)).isTrue();
  }

  @Test
  void staysWhereItIsWhenTheCityDoesNotWantToFollow() {
    showTenTiles();
    autoGo = false;

    controls.follow(FAR_AWAY);

    assertThat(controls.isOnScreen(FAR_AWAY)).isFalse();
  }

  @Test
  void drawsWithTheStoredSmoothing() {
    settings.setOptions(
        settings.getOptions().withInterpolation(InterpolationMode.NEAREST_NEIGHBOR));

    controls.showOptions();

    assertThat(map.getInterpolationMode()).isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  void zoomsTheMap() {
    controls.getZoom().step(1);

    assertThat(map.getView().getTileSize()).isGreaterThan(TILE);
  }

  @Test
  void givesTheMapItsInput() {
    controls.connect(() -> false, Runnable::run);

    assertThat(map.getInput()).isNotNull();
  }
}
