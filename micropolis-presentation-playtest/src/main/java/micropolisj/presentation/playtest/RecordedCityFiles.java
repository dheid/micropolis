package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.report.ReportFolder;

/**
 * The files as the commands name them. A city that was loaded and not written by the session is
 * copied into the report folder, so that the folder alone replays it.
 */
@RequiredArgsConstructor
final class RecordedCityFiles implements CityFiles {

  private final ReportFolder report;
  private final Set<String> written = new HashSet<>();

  @Override
  public InputStream read(String file) throws IOException {
    return Files.newInputStream(Path.of(file));
  }

  @Override
  public Path toWrite(String file) {
    written.add(file);
    return Path.of(file);
  }

  @Override
  public void loaded(String file) throws IOException {
    if (!written.contains(file)) {
      report.copy(file);
    }
  }
}
