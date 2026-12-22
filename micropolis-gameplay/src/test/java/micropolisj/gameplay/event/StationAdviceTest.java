package micropolisj.gameplay.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** The advice about a city with rails and no station, with its many zones without rails (#400). */
class StationAdviceTest {

  private final City city = TownFixture.flatCity(11);
  private final Set<MicropolisMessage> received = EnumSet.noneOf(MicropolisMessage.class);

  StationAdviceTest() {
    city.getSettings().setMode(GameMode.MODERN);
    for (int y = 10; y < 40; y += 4) {
      for (int x = 10; x < 70; x += 4) {
        TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, x, y);
      }
    }
    TownFixture.buildOk(city, MicropolisTool.RAIL, 10, 60);
    city.getCityEvents()
        .subscribe(
            new CityListener() {
              @Override
              public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
                received.add(message);
              }

              @Override
              public void citySound(Sound sound, CityLocation loc) {
                // nothing to do
              }

              @Override
              public void fundsChanged() {
                // nothing to do
              }

              @Override
              public void optionsChanged() {
                // nothing to do
              }
            });
  }

  private Set<MicropolisMessage> advised() {
    TownFixture.tick(city, 3000);
    return received;
  }

  @Test
  void advisesStationsToACityWithRailsAndNone() {
    assertThat(advised()).contains(MicropolisMessage.NEED_STATIONS);
  }

  @Test
  void doesNotAskForMoreRailsMeanwhile() {
    assertThat(advised()).doesNotContain(MicropolisMessage.NEED_RAILS);
  }

  @Test
  void asksForRailsOnceAStationStands() {
    TownFixture.buildOk(city, MicropolisTool.TRAIN_STATION, 20, 70);

    assertThat(advised())
        .contains(MicropolisMessage.NEED_RAILS)
        .doesNotContain(MicropolisMessage.NEED_STATIONS);
  }

  @Test
  void givesNoStationAdviceInTheClassicMode() {
    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(advised()).doesNotContain(MicropolisMessage.NEED_STATIONS);
  }

  @Test
  void givesNoStationAdviceWithoutTheStationRule() {
    city.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);

    assertThat(advised()).doesNotContain(MicropolisMessage.NEED_STATIONS);
  }
}
