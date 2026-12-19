package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class RecentCityPreviewTest {
  @TempDir private Path folder;

  private Path savedCity() throws IOException {
    Path file = folder.resolve("Kobe.cty");
    try (OutputStream out = Files.newOutputStream(file)) {
      new City(new Random(0)).getStorage().save(out);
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
  void hasNoPreviewOfAFileThatIsNoCity() throws IOException {
    Path file = Files.writeString(folder.resolve("broken.cty"), "no city");

    assertThat(RecentCityPreview.read(file)).isEmpty();
  }
}
