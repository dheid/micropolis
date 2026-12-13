package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class TileImagesTest {

  @Test
  void noTileHasHolesThatShowTheWindowBackground() {
    TileImages tileImages = nativeTiles();

    IntStream tilesWithHoles =
        IntStream.range(0, 1024)
            .filter(tile ->
                Arrays.stream(pixels(tileImages.getTileImage(tile)))
                    .anyMatch(argb -> argb >>> 24 != 0xFF));

    assertThat(tilesWithHoles.boxed()).isEmpty();
  }

  @Test
  void drawsTilesWithoutImageAsDirt() {
    TileImages tileImages = nativeTiles();

    BufferedImage withoutImage = tileImages.getTileImage(111);

    assertThat(pixels(withoutImage)).isEqualTo(pixels(tileImages.getTileImage(0)));
  }

  @Test
  void bilinearAndNearestNeighbourYieldDifferentInstancesAtSameSize() {
    assertThat(TileImages.getInstance(24, InterpolationMode.BILINEAR))
        .isNotSameAs(TileImages.getInstance(24, InterpolationMode.NEAREST_NEIGHBOR));
  }

  @Test
  void bilinearTileAtNonIntegerSizeHasExactSize() {
    assertThat(TileImages.getInstance(24, InterpolationMode.BILINEAR).getTileImage(0).getWidth())
        .isEqualTo(24);
  }

  @Test
  void bilinearScalingDiffersFromNearestNeighbourAtNonIntegerSize() {
    TileImages bilinear = TileImages.getInstance(24, InterpolationMode.BILINEAR);
    TileImages nearest = TileImages.getInstance(24, InterpolationMode.NEAREST_NEIGHBOR);

    boolean foundDifferentPixel = false;
    for (int tile = 0; tile < 1024 && !foundDifferentPixel; tile++) {
      BufferedImage smooth = bilinear.getTileImage(tile);
      BufferedImage blocky = nearest.getTileImage(tile);
      for (int y = 0; y < smooth.getHeight() && !foundDifferentPixel; y++) {
        for (int x = 0; x < smooth.getWidth(); x++) {
          if (smooth.getRGB(x, y) != blocky.getRGB(x, y)) {
            foundDifferentPixel = true;
            break;
          }
        }
      }
    }

    assertThat(foundDifferentPixel)
        .as("bilinear scaling produces intermediate pixels at 1.5x size")
        .isTrue();
  }

  @Test
  void drawsPowerPlantSmokeOnTopOfTheBuilding() throws IOException {
    BufferedImage expected = layered(layer("coal", 32, 0), layer("coal_smoke_frames", 32, 0));

    BufferedImage smokingChimney = nativeTiles().getTileImage(916);

    assertThat(pixels(smokingChimney)).isEqualTo(pixels(expected));
  }

  @Test
  void drawsPowerLineOnTopOfTheRoad() throws IOException {
    BufferedImage expected = layered(layer("roads", 0, 32), layer("roadwire", 0, 0));

    BufferedImage wiredRoad = nativeTiles().getTileImage(77);

    assertThat(pixels(wiredRoad)).isEqualTo(pixels(expected));
  }

  private static TileImages nativeTiles() {
    return TileImages.getInstance(16, InterpolationMode.NEAREST_NEIGHBOR);
  }

  private static BufferedImage layer(String graphic, int x, int y) throws IOException {
    return ImageIO.read(TileImagesTest.class.getResource("/graphics/" + graphic + ".png"))
        .getSubimage(x, y, 16, 16);
  }

  private static BufferedImage layered(BufferedImage bottom, BufferedImage top) {
    BufferedImage result = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = result.createGraphics();
    graphics.drawImage(bottom, 0, 0, null);
    graphics.drawImage(top, 0, 0, null);
    graphics.dispose();
    return result;
  }

  private static int[] pixels(BufferedImage image) {
    return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
  }

  @Test
  void reusesTheImagesOfTheSameSizeAndInterpolation() {
    assertThat(TileImages.getInstance(24, InterpolationMode.BILINEAR))
        .isSameAs(TileImages.getInstance(24, InterpolationMode.BILINEAR));
  }
}
