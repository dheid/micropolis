package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportStoreTest {

  private static final InstantSource CLOCK =
      InstantSource.fixed(Instant.parse("2026-12-19T10:15:30Z"));

  @TempDir private Path home;

  private Path save(ReportFile... files) throws IOException {
    return new ReportStore(home, CLOCK).save("the report", List.of(files));
  }

  @Test
  void namesTheFolderOfAReportAfterTheTime() throws IOException {
    assertThat(save()).isEqualTo(home.resolve("2026-12-19T10-15-30Z"));
  }

  @Test
  void keepsAnEarlierReportOfTheSameSecond() throws IOException {
    save();

    assertThat(save()).isEqualTo(home.resolve("2026-12-19T10-15-30Z-2"));
  }

  @Test
  void savesTheText() throws IOException {
    assertThat(save().resolve("report.md")).hasContent("the report");
  }

  @Test
  void savesThePictureAndTheCity() throws IOException {
    Path folder = save(ReportFile.picture(new byte[] {1}), ReportFile.city(new byte[] {2}));

    assertThat(folder)
        .isDirectoryContaining(file -> file.endsWith("screenshot.png"))
        .isDirectoryContaining(file -> file.endsWith("city.cty"));
  }

  @Test
  void savesNoFilesThePlayerLeftOut() throws IOException {
    assertThat(save()).isDirectoryNotContaining(file -> !file.endsWith("report.md"));
  }
}
