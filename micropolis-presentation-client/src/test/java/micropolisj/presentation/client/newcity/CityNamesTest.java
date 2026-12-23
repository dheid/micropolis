package micropolisj.presentation.client.newcity;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.generation.MapGenerator;
import org.junit.jupiter.api.Test;

class CityNamesTest {

  private static CityMap generated(int seed) {
    City city = new City(new Random(seed));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
    return city.getCityMap();
  }

  private static CityMap sea() {
    CityMap map = new City(new Random(1)).getCityMap();
    IntStream.range(0, map.getWidth() * map.getHeight())
        .forEach(i -> map.setTile(i % map.getWidth(), i / map.getWidth(), RIVER));
    return map;
  }

  @Test
  void theSameMapAlwaysHasTheSameName() {
    String name = CityNames.forMap(generated(1), Locale.GERMAN);

    assertThat(CityNames.forMap(generated(1), Locale.GERMAN)).isEqualTo(name);
  }

  @Test
  void otherMapsHaveOtherNames() {
    assertThat(
            IntStream.range(0, 50)
                .mapToObj(seed -> CityNames.forMap(generated(seed), Locale.GERMAN))
                .distinct())
        .hasSizeGreaterThan(40);
  }

  @Test
  void namesAGermanCityInOneWord() {
    assertThat(CityNames.forMap(generated(1), Locale.GERMAN)).matches("\\p{Lu}\\p{Ll}+");
  }

  @Test
  void namesASpanishCityAfterItsLand() {
    assertThat(CityNames.forMap(generated(1), Locale.forLanguageTag("es")))
        .matches("\\p{Lu}.* del? .*");
  }

  @Test
  void namesAJapaneseCityInItsScript() {
    assertThat(CityNames.forMap(generated(1), Locale.JAPANESE)).matches("\\p{IsHan}+");
  }

  @Test
  void namesAnIslandAfterTheSea() {
    assertThat(CityNames.forMap(sea(), Locale.GERMAN))
        .matches(".*(hafen|werder|holm|eiland|bucht|oog)");
  }
}
