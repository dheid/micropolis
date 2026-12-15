package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class MicropolisDrawingAreaTest {

  private static final char RESIDENTIAL_CENTER = 244;

  @Test
  void defaultsToBilinearInterpolation() {
    MicropolisDrawingArea drawingArea = CityMaps.drawingArea(new City(new Random(1)));

    assertThat(drawingArea.getInterpolationMode()).isEqualTo(InterpolationMode.BILINEAR);
  }

  @Test
  void switchingToNearestNeighbourUpdatesMode() {
    MicropolisDrawingArea drawingArea = CityMaps.drawingArea(new City(new Random(1)));
    drawingArea.setInterpolationMode(InterpolationMode.NEAREST_NEIGHBOR);

    assertThat(drawingArea.getInterpolationMode()).isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  @SuppressWarnings("NullAway") // passes the null that must be rejected
  void rejectsNullInterpolationMode() {
    MicropolisDrawingArea drawingArea = CityMaps.drawingArea(new City(new Random(1)));

    assertThatThrownBy(() -> drawingArea.setInterpolationMode(null))
        .isInstanceOf(NullPointerException.class);
  }

  private static City cityWith(char tile) {
    City city = new City(new Random(1));
    city.getCityMap().setTile(1, 1, tile);
    return city;
  }

  private static int[] pixels(MicropolisDrawingArea drawingArea) {
    drawingArea.setSize(64, 64);
    BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, 64, 64);
    drawingArea.paint(graphics);
    graphics.dispose();
    return image.getRGB(0, 0, 64, 64, null, 0, 64);
  }

  @Test
  void showsTheBoltPermanentlyWithReducedMotion() {
    MicropolisDrawingArea unpowered = CityMaps.drawingArea(cityWith(RESIDENTIAL_CENTER));

    unpowered.setReducedMotion(true);

    assertThat(pixels(unpowered))
        .isEqualTo(pixels(CityMaps.drawingArea(cityWith(TileConstants.LIGHTNINGBOLT))));
  }

  @Test
  void doesNotShakeWithReducedMotion() {
    City city = cityWith(TileConstants.LIGHTNINGBOLT);
    MicropolisDrawingArea shaken = CityMaps.drawingArea(city);
    shaken.setReducedMotion(true);

    shaken.shake(5);

    assertThat(pixels(shaken)).isEqualTo(pixels(CityMaps.drawingArea(city)));
  }
}
