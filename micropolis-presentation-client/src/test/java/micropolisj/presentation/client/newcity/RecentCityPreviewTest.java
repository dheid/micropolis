package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.GraphicsSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class RecentCityPreviewTest {
  @TempDir private Path folder;

  private Path savedCity() throws IOException {
    return savedCity(GameMode.CLASSIC);
  }

  private Path savedCity(GameMode mode) throws IOException {
    Path file = folder.resolve("Kobe.cty");
    City city = new City(new Random(0));
    city.getSettings().setMode(mode);
    try (OutputStream out = Files.newOutputStream(file)) {
      city.getStorage().save(out);
    }
    return file;
  }

  @Test
  void readsTheMapOfTheCity() throws IOException {
    Path file = savedCity();

    assertThat(RecentCityPreview.read(file))
        .hasValueSatisfying(preview -> assertThat(preview.tiles().getWidth()).isEqualTo(120));
  }

  @Test
  void readsTheTimeOfTheCity() throws IOException {
    Path file = savedCity();

    assertThat(RecentCityPreview.read(file))
        .hasValueSatisfying(preview -> assertThat(preview.cityTime()).isZero());
  }

  @Test
  void showsAClassicCityWithTheClassicSet() throws IOException {
    Path file = savedCity();

    assertThat(RecentCityPreview.read(file))
        .hasValueSatisfying(
            preview -> assertThat(preview.graphics()).isEqualTo(GraphicsSet.classic()));
  }

  @Test
  void showsAModernCityWithTheModernSet() throws IOException {
    Path file = savedCity(GameMode.MODERN);

    assertThat(RecentCityPreview.read(file))
        .hasValueSatisfying(
            preview -> assertThat(preview.graphics()).isEqualTo(GraphicsSet.modern()));
  }

  @Test
  void hasNoPreviewOfAFileThatIsNoCity() throws IOException {
    Path file = Files.writeString(folder.resolve("broken.cty"), "no city");

    assertThat(RecentCityPreview.read(file)).isEmpty();
  }
}
