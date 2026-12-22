package micropolisj.gameplay;

import static micropolisj.gameplay.CutTown.cut;
import static micropolisj.gameplay.CutTown.weeks;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The message about lost power in a city that runs, is switched, saved and restored. */
class PowerLossTownTest {

  private final PlacedMessages messages = new PlacedMessages();

  private City town(GameMode mode) {
    City city = CutTown.build(mode);
    city.getCityEvents().subscribe(messages);
    return city;
  }

  @Test
  void showsOneOfTheCutOffZonesWithinTwoWeeks() {
    City city = town(GameMode.MODERN);
    weeks(city, 4);

    cut(city);
    weeks(city, 3);

    assertThat(messages.getPlaces()).hasSize(1).isSubsetOf(CutTown.cutOffZones());
  }

  @Test
  void saysItOnceInAYear() {
    City city = town(GameMode.MODERN);
    weeks(city, 4);

    cut(city);
    weeks(city, 48);

    assertThat(messages.getPlaces()).hasSize(1);
  }

  @Test
  void isSilentInTheClassicMode() {
    City city = town(GameMode.CLASSIC);
    weeks(city, 4);

    cut(city);
    weeks(city, 4);

    assertThat(messages.getPlaces()).isEmpty();
  }

  @Test
  void switchingTheModeDoesNotReportAnEarlierOutage() {
    City city = town(GameMode.CLASSIC);
    weeks(city, 4);
    cut(city);
    weeks(city, 4);

    city.getSettings().setMode(GameMode.MODERN);
    weeks(city, 4);

    assertThat(messages.getPlaces()).isEmpty();
  }

  @Test
  void aLoadedCityDoesNotReportItsDarkZones() throws IOException {
    City city = CutTown.build(GameMode.MODERN);
    cut(city);
    weeks(city, 4);
    City loaded = TownFixture.flatCity(1);
    loaded.getCityEvents().subscribe(messages);

    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    weeks(loaded, 4);

    assertThat(messages.getPlaces()).isEmpty();
  }

  @Test
  void aCheckpointRestoresTheCounts() {
    City city = CutTown.build(GameMode.MODERN);
    weeks(city, 4);
    CityCheckpoint whole = city.getStorage().getCheckpoints().capture();
    City restored = TownFixture.flatCity(1);
    restored.getStorage().getCheckpoints().restore(whole);
    restored.getCityEvents().subscribe(messages);

    cut(restored);
    weeks(restored, 2);

    assertThat(messages.getPlaces()).hasSize(1);
  }
}
