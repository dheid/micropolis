package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** What a built stroke sounds like. */
class BuildSoundsTest {
  private static final CityLocation TILE = new CityLocation(20, 15);

  private final BuildSoundsFixture fixture = new BuildSoundsFixture();

  private void build(MicropolisTool tool) {
    fixture.getBuilding().built(tool, TILE);
  }

  @ParameterizedTest
  @CsvSource({
    "ROADS, build-road",
    "WIDE_ROADS, build-road",
    "RAIL, build-rail",
    "WIRE, build-wire",
    "RESIDENTIAL, build-zone",
    "COMMERCIAL, build-zone",
    "INDUSTRIAL, build-zone",
    "FIRE, build-building",
    "POLICE, build-building",
    "STADIUM, build-building",
    "SEAPORT, build-building",
    "POWERPLANT, build-building",
    "NUCLEAR, build-building",
    "WIND, build-building",
    "SOLAR, build-building",
    "MUSEUM, build-building",
    "STAGE, build-building",
    "TRAIN_STATION, build-building",
    "CITY_HALL, build-building",
    "LANDMARK, build-building",
    "AIRPORT, build-building",
    "PARK, build-park",
    "LARGE_PARK, build-park",
    "BULLDOZER, bulldoze",
  })
  void eachGroupOfToolsHasASoundOfItsOwn(MicropolisTool tool, String sound) {
    build(tool);

    assertThat(fixture.played()).containsExactly("modern/" + sound);
  }

  @ParameterizedTest
  @EnumSource(
      mode = EnumSource.Mode.EXCLUDE,
      names = {"QUERY", "CHALK", "ERASER"})
  void noToolThatBuildsIsForgotten(MicropolisTool tool) {
    build(tool);

    assertThat(fixture.played()).singleElement().isNotEqualTo("modern/layzone");
  }

  @Test
  void playsTodaysSoundWhileItsOwnIsMissing() {
    fixture.getFiles().remove("modern/build-road");

    build(MicropolisTool.ROADS);

    assertThat(fixture.played()).containsExactly("modern/layzone");
  }

  @Test
  void theBulldozerIsSilentWhileItsSoundIsMissing() {
    fixture.getFiles().remove("modern/bulldoze");

    build(MicropolisTool.BULLDOZER);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void theClassicSetPlaysTheSoundOfTheOriginal() {
    fixture.getSet().set(SoundSet.classic());

    build(MicropolisTool.ROADS);

    assertThat(fixture.played()).containsExactly("layzone");
  }

  @Test
  void theClassicBulldozerStaysSilent() {
    fixture.getSet().set(SoundSet.classic());

    build(MicropolisTool.BULLDOZER);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void isHeardFromWhereItWasBuilt() {
    fixture.getBuilding().built(MicropolisTool.ROADS, new CityLocation(39, 15));

    assertThat(fixture.getCues()).singleElement().matches(cue -> cue.placement().pan() > 0);
  }

  @Test
  void isSilentWhileTheSoundsAreOff() {
    fixture.getEnabled().set(false);

    build(MicropolisTool.ROADS);

    assertThat(fixture.played()).isEmpty();
  }
}
