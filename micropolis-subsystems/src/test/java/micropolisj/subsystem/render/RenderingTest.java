package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.City;
import micropolisj.gameplay.ReferenceCity;
import micropolisj.testing.GoldenImage;
import org.junit.jupiter.api.Test;

/** Compares the stills of the reference city with stored images. */
class RenderingTest {

  private static BufferedImage paint(City city, TileImages images) {
    BufferedImage image =
        new BufferedImage(
            ReferenceCity.WIDTH * images.getTileWidth(),
            ReferenceCity.HEIGHT * images.getTileHeight(),
            BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, image.getWidth(), image.getHeight());
    MapPainter.paint(graphics, city.getMapSource(), images);
    graphics.dispose();
    return image;
  }

  private static City withSprites() {
    ReferenceCity reference = ReferenceCity.build();
    reference.addSprites();
    return reference.getCity();
  }

  @Test
  void drawsTiles() {
    BufferedImage image =
        paint(
            ReferenceCity.build().getCity(),
            TileImages.getInstance(16, InterpolationMode.BILINEAR));

    assertThat(new GoldenImage("tiles").mismatch(image)).isEmpty();
  }

  @Test
  void drawsSpritesOnTopOfTiles() {
    BufferedImage image =
        paint(withSprites(), TileImages.getInstance(16, InterpolationMode.BILINEAR));

    assertThat(new GoldenImage("sprites").mismatch(image)).isEmpty();
  }

  @Test
  void drawsZoomedPixelArt() {
    BufferedImage image =
        paint(withSprites(), TileImages.getInstance(8, InterpolationMode.NEAREST_NEIGHBOR));

    assertThat(new GoldenImage("zoomed").mismatch(image)).isEmpty();
  }
}
