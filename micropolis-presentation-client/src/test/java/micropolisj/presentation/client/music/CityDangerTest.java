package micropolisj.presentation.client.music;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What tells the end of a disaster in a real city. */
class CityDangerTest {
  private final City city = new City(new Random(1));
  private final CityDanger danger =
      new CityDanger(city.getMapSource(), city.getDisasters()::getFloodCnt);

  @ParameterizedTest
  @EnumSource(Disaster.class)
  void findsNoDangerInAQuietCity(Disaster disaster) {
    assertThat(danger.lasts(disaster)).isFalse();
  }

  @ParameterizedTest
  @EnumSource(names = {"FIRE", "MELTDOWN", "EARTHQUAKE"})
  void lastsWhileATileBurns(Disaster disaster) {
    city.getCityMap()
        .setTile(city.getCityMap().getWidth() - 1, city.getCityMap().getHeight() - 1, FIRE);

    assertThat(danger.lasts(disaster)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(names = {"FLOOD", "TORNADO", "MONSTER"})
  void doesNotTakeAFireForAnotherDisaster(Disaster disaster) {
    city.getCityMap().setTile(0, 0, FIRE);

    assertThat(danger.lasts(disaster)).isFalse();
  }

  @Test
  void lastsWhileTheFloodRises() {
    city.getDisasters().setFloodCnt(1);

    assertThat(danger.lasts(Disaster.FLOOD)).isTrue();
  }

  @Test
  void isOverWhenTheFloodRecedes() {
    city.getDisasters().setFloodCnt(1);
    city.getDisasters().recede();

    assertThat(danger.lasts(Disaster.FLOOD)).isFalse();
  }

  @Test
  void lastsWhileATornadoIsOnTheMap() {
    city.getDisasters().tornado();

    assertThat(danger.lasts(Disaster.TORNADO)).isTrue();
  }

  @Test
  void lastsWhileAMonsterIsOnTheMap() {
    city.getDisasters().monster();

    assertThat(danger.lasts(Disaster.MONSTER)).isTrue();
  }
}
