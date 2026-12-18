package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.picture.TileArea;
import org.junit.jupiter.api.Test;

/** The language of the texts in pictures of panels. */
class LocalizedPictureTest {

  private final CityPainter painter = new ComposeCityPainter();

  private static City city() {
    City city = new City(new Random(42));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(42);
    return city;
  }

  private static PictureRequest budgetIn(Locale locale) {
    return new PictureRequest(
        PictureView.BUDGET, new TileArea(0, 0, 1, 1), 8, MapState.ALL, null, List.of(), locale);
  }

  @Test
  void writesThePanelsInTheWantedLocale() throws IOException {
    City city = city();

    assertThat(painter.paint(city, budgetIn(Locale.GERMANY)))
        .isNotEqualTo(painter.paint(city, budgetIn(Locale.US)));
  }

  @Test
  void leavesTheDefaultLocaleAsItWas() throws IOException {
    Locale before = Locale.getDefault();

    painter.paint(city(), budgetIn(Locale.GERMANY.equals(before) ? Locale.FRANCE : Locale.GERMANY));

    assertThat(Locale.getDefault()).isEqualTo(before);
  }
}
