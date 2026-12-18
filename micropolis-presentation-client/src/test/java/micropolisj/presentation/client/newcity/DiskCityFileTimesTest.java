package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class DiskCityFileTimesTest {
  private static final Instant SAVED = Instant.parse("2026-12-14T10:00:00Z");

  @TempDir private Path folder;

  @Test
  void readsWhenAFileWasWritten() throws IOException {
    Path city = Files.writeString(folder.resolve("Kobe.cty"), "city");
    Files.setLastModifiedTime(city, FileTime.from(SAVED));

    assertThat(new DiskCityFileTimes().saved(city)).contains(SAVED);
  }

  @Test
  void knowsNoTimeForAMissingFile() {
    assertThat(new DiskCityFileTimes().saved(folder.resolve("gone.cty"))).isEmpty();
  }
}
