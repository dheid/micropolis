package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ModePictureTest {

  @ParameterizedTest
  @EnumSource(names = {"MAP", "MINIMAP", "ZONE"})
  void drawsAModernCityWithOtherPicturesThanAClassicOne(PictureView view) throws IOException {
    City city = new City(new Random(42));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(42);
    PictureRequest request =
        new PictureRequest(
            view,
            new TileArea(10, 10, 30, 20),
            8,
            MapState.ALL,
            new Tile(12, 13),
            List.of(),
            Locale.US);
    city.getSettings().setMode(GameMode.CLASSIC);
    byte[] classic = new ComposeCityPainter().paint(city, request);
    city.getSettings().setMode(GameMode.MODERN);

    assertThat(new ComposeCityPainter().paint(city, request)).isNotEqualTo(classic);
  }
}
