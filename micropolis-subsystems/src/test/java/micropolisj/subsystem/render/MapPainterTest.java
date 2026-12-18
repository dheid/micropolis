package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.SpriteView;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class MapPainterTest {

  @Test
  void marksASpriteWithoutPictureInRed() {
    MapSource city = new City(new Random(1)).getMapSource();
    MapSource withSprite =
        new MapSource(
            city.tiles(),
            city.overlays(),
            () -> new SpriteView[] {new MissingSprite()},
            city.events());
    BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, 32, 32);

    MapPainter.paint(
        graphics, withSprite, TileImages.getInstance(16, InterpolationMode.NEAREST_NEIGHBOR));
    graphics.dispose();

    assertThat(image.getRGB(8, 8)).isEqualTo(Color.RED.getRGB());
  }
}
