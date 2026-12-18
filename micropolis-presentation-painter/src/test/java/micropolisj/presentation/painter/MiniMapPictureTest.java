package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.util.Random;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class MiniMapPictureTest {
  private static final char RESIDENTIAL_CENTER = 244;
  private static final int POWERED_RED = 0xffff0000;
  private static final int TILE = 3;

  private final City city = new City(new Random(1));

  @Test
  void drawsThreePixelsForEachTile() {
    BufferedImage picture = MiniMapPicture.create(city.getMapSource(), MapState.ALL);

    assertThat(picture.getWidth()).isEqualTo(city.getMapSource().tiles().getWidth() * TILE);
  }

  @Test
  void drawsAPoweredZoneOnThePowerMapRed() {
    city.getCityMap().setTile(2, 2, RESIDENTIAL_CENTER);
    city.getCityMap().setTilePower(2, 2, /* power= */ true);

    BufferedImage picture = MiniMapPicture.create(city.getMapSource(), MapState.POWER_OVERLAY);

    assertThat(picture.getRGB(2 * TILE + 1, 2 * TILE + 1)).isEqualTo(POWERED_RED);
  }

  @Test
  void shadesTheSectionsOfAnOverlayOverTheTiles() {
    MapSource plain = city.getMapSource();
    MapSource highCrime = withCrime(plain, new HighCrime());

    assertThat(MiniMapPicture.create(highCrime, MapState.CRIME_OVERLAY).getRGB(1, 1))
        .isNotEqualTo(MiniMapPicture.create(plain, MapState.CRIME_OVERLAY).getRGB(1, 1));
  }

  private static MapSource withCrime(MapSource source, OverlayView crime) {
    CityOverlays o = source.overlays();
    CityOverlays changed =
        new CityOverlays(
            o.pollution(),
            crime,
            o.populationDensity(),
            o.growthRate(),
            o.fireCoverage(),
            o.policeCoverage(),
            o.landValue(),
            o.trafficDensity(),
            o.center());
    return new MapSource(source.tiles(), changed, source.sprites(), source.events());
  }
}
