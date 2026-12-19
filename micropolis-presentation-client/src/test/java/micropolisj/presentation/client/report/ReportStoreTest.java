package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportStoreTest {

  private static final InstantSource CLOCK =
      InstantSource.fixed(Instant.parse("2026-12-19T10:15:30Z"));

  @TempDir private Path home;

  private Path save(Optional<byte[]> picture, Optional<byte[]> city) throws IOException {
    return new ReportStore(home, CLOCK).save("the report", picture, city);
  }

  @Test
  void namesTheFolderOfAReportAfterTheTime() throws IOException {
    assertThat(save(Optional.empty(), Optional.empty()))
        .isEqualTo(home.resolve("2026-12-19T10-15-30Z"));
  }

  @Test
  void keepsAnEarlierReportOfTheSameSecond() throws IOException {
    save(Optional.empty(), Optional.empty());

    assertThat(save(Optional.empty(), Optional.empty()))
        .isEqualTo(home.resolve("2026-12-19T10-15-30Z-2"));
  }

  @Test
  void savesTheText() throws IOException {
    assertThat(save(Optional.empty(), Optional.empty()).resolve("report.md"))
        .hasContent("the report");
  }

  @Test
  void savesThePictureAndTheCity() throws IOException {
    Path folder = save(Optional.of(new byte[] {1}), Optional.of(new byte[] {2}));

    assertThat(folder)
        .isDirectoryContaining(file -> file.endsWith("screenshot.png"))
        .isDirectoryContaining(file -> file.endsWith("city.cty"));
  }

  @Test
  void savesNoFilesThePlayerLeftOut() throws IOException {
    assertThat(save(Optional.empty(), Optional.empty()))
        .isDirectoryNotContaining(file -> !file.endsWith("report.md"));
  }
}
