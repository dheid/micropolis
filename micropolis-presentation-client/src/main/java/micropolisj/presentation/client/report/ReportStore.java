package micropolisj.presentation.client.report;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.InstantSource;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Properties;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.persistence.PlayerFolder;

/** Keeps each report in a folder of its own, so that the player can send it later. */
@RequiredArgsConstructor
public final class ReportStore {

  private final Path directory;
  private final InstantSource clock;

  public static ReportStore ofPlayer(Properties system) {
    return new ReportStore(PlayerFolder.find(system).resolve("reports"), InstantSource.system());
  }

  /** Writes the report and the files the player chose, and returns the folder they are in. */
  public Path save(String text, Optional<byte[]> picture, Optional<byte[]> city)
      throws IOException {
    Path folder = newFolder();
    write(folder.resolve("report.md"), text.getBytes(UTF_8));
    if (picture.isPresent()) {
      write(folder.resolve("screenshot.png"), picture.get());
    }
    if (city.isPresent()) {
      write(folder.resolve("city.cty"), city.get());
    }
    return folder;
  }

  private Path newFolder() throws IOException {
    Files.createDirectories(directory);
    // no colons, which Windows forbids in file names
    String name = clock.instant().truncatedTo(ChronoUnit.SECONDS).toString().replace(':', '-');
    Path folder = directory.resolve(name);
    for (int number = 2; Files.exists(folder); number++) {
      folder = directory.resolve(name + "-" + number);
    }
    return Files.createDirectory(folder);
  }

  private static void write(Path file, byte[] bytes) throws IOException {
    AtomicFile.write(file, out -> out.write(bytes));
  }
}
