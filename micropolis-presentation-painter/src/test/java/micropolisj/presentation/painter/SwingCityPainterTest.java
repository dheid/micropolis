package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.ServiceLoader;
import javax.imageio.ImageIO;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SwingCityPainterTest {

  private final CityPainter painter = new SwingCityPainter();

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

  private BufferedImage paint(City city, PictureRequest request) throws IOException {
    return ImageIO.read(new ByteArrayInputStream(painter.paint(city, request)));
  }

  @Test
  void paintsAMapSectionAtTheTileSize() throws IOException {
    BufferedImage image = paint(city(), request(PictureView.MAP, null));

    assertThat(new Dimension(image.getWidth(), image.getHeight()))
        .isEqualTo(new Dimension(30 * 8, 20 * 8));
  }

  @Test
  void framesTheMarkedTile() throws IOException {
    BufferedImage image = paint(city(), request(PictureView.MAP, new Tile(12, 13)));

    assertThat(image.getRGB(2 * 8, 3 * 8)).isEqualTo(0xffff00ff);
  }

  @ParameterizedTest
  @EnumSource(PictureView.class)
  void paintsEveryView(PictureView view) throws IOException {
    BufferedImage image = paint(city(), request(view, new Tile(12, 13)));

    assertThat(image.getWidth() * image.getHeight()).isGreaterThan(1000);
  }

  @ParameterizedTest
  @EnumSource(PictureView.class)
  void paintsTheSamePictureAgain(PictureView view) throws IOException {
    City city = city();
    PictureRequest request = request(view, new Tile(12, 13));

    assertThat(painter.paint(city, request)).isEqualTo(painter.paint(city, request));
  }

  // the playtest runs without the launcher of the game
  @Test
  void paintsWithTheLookOfTheGame() throws IOException, UnsupportedLookAndFeelException {
    UIManager.setLookAndFeel(new MetalLookAndFeel());

    painter.paint(city(), request(PictureView.BUDGET, null));

    assertThat(UIManager.getLookAndFeel()).isInstanceOf(FlatLightLaf.class);
  }

  @Test
  void isFoundByThePlaytest() {
    assertThat(ServiceLoader.load(CityPainter.class).findFirst())
        .containsInstanceOf(SwingCityPainter.class);
  }
}
