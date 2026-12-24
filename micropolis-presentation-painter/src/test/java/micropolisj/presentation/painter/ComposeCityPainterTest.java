package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.ServiceLoader;
import javax.imageio.ImageIO;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;
import micropolisj.testing.OtherThread;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ComposeCityPainterTest {

  private final CityPainter painter = new ComposeCityPainter();

  private static City city() {
    City city = new City(new Random(42));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity(42);
    return city;
  }

  private static PictureRequest request(PictureView view, @Nullable Tile mark) {
    return new PictureRequest(
        view,
        new TileArea(10, 10, 30, 20),
        8,
        MapState.ALL,
        mark,
        List.of(MicropolisMessage.MONSTER_REPORT),
        Locale.US);
  }

  private byte[] paint(City city, PictureRequest request) {
    try {
      return painter.paint(city, request);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private BufferedImage image(City city, PictureRequest request) throws IOException {
    return ImageIO.read(new ByteArrayInputStream(painter.paint(city, request)));
  }

  @Test
  void paintsAMapSectionAtTheTileSize() throws IOException {
    BufferedImage image = image(city(), request(PictureView.MAP, null));

    assertThat(new Dimension(image.getWidth(), image.getHeight()))
        .isEqualTo(new Dimension(30 * 8, 20 * 8));
  }

  @Test
  void framesTheMarkedTile() throws IOException {
    BufferedImage image = image(city(), request(PictureView.MAP, new Tile(12, 13)));

    assertThat(image.getRGB(2 * 8, 3 * 8)).isEqualTo(0xffff00ff);
  }

  @Test
  void drawsAQueryAsTheCardBesideTheMapTile() throws IOException {
    BufferedImage image = image(city(), request(PictureView.ZONE, new Tile(12, 13)));

    assertThat(new Dimension(image.getWidth(), image.getHeight()))
        .isEqualTo(new Dimension(72 * 16, 36 * 16));
  }

  @ParameterizedTest
  @EnumSource(PictureView.class)
  void paintsEveryView(PictureView view) throws IOException {
    BufferedImage image = image(city(), request(view, new Tile(12, 13)));

    assertThat(image.getWidth() * image.getHeight()).isGreaterThan(1000);
  }

  @ParameterizedTest
  @EnumSource(PictureView.class)
  void paintsTheSamePictureAgain(PictureView view) throws IOException {
    City city = city();
    PictureRequest request = request(view, new Tile(12, 13));

    assertThat(painter.paint(city, request)).isEqualTo(painter.paint(city, request));
  }

  // Compose observers belong to one thread, and the tests of a JVM run on several
  @ParameterizedTest
  @EnumSource(PictureView.class)
  void paintsOnWhicheverThreadAsks(PictureView view) throws IOException {
    City city = city();
    PictureRequest request = request(view, new Tile(12, 13));
    painter.paint(city, request);

    byte[] picture = OtherThread.call(() -> paint(city, request));

    assertThat(picture).isEqualTo(painter.paint(city, request));
  }

  @Test
  void isFoundByThePlaytest() {
    assertThat(ServiceLoader.load(CityPainter.class).findFirst())
        .containsInstanceOf(ComposeCityPainter.class);
  }
}
