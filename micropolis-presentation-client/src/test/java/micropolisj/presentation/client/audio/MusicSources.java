package micropolisj.presentation.client.audio;

import com.google.common.base.Splitter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;

/**
 * What a folder of shipped music files does not explain: every file needs a row in its SOURCES.md
 * whose first cell is the file and that names the script of the piece.
 */
@RequiredArgsConstructor
final class MusicSources {
  private static final String SOURCES = "SOURCES.md";
  private static final Pattern SCRIPT = Pattern.compile("[a-z0-9_]+\\.py");

  private final Path music;
  private final Path pieces;

  List<String> unexplained() throws IOException {
    if (Files.notExists(music)) {
      return List.of();
    }
    Path sources = music.resolve(SOURCES);
    List<String> rows = Files.exists(sources) ? Files.readAllLines(sources) : List.of();
    try (Stream<Path> files = Files.walk(music)) {
      return files
          .filter(Files::isRegularFile)
          .filter(file -> !file.equals(sources))
          .map(file -> music.relativize(file).toString().replace('\\', '/'))
          .sorted()
          .flatMap(name -> problem(name, rows).stream())
          .toList();
    }
  }

  private Optional<String> problem(String name, List<String> rows) {
    Optional<String> row = rows.stream().filter(line -> isRowOf(line, name)).findFirst();
    if (row.isEmpty()) {
      return Optional.of(name + ": no row in " + SOURCES);
    }
    Matcher script = SCRIPT.matcher(row.get());
    if (!script.find()) {
      return Optional.of(name + ": its row names no script");
    }
    return Files.exists(pieces.resolve(script.group()))
        ? Optional.empty()
        : Optional.of(name + ": the script " + script.group() + " is missing");
  }

  private static boolean isRowOf(String line, String name) {
    List<String> cells = Splitter.on('|').trimResults().splitToList(line);
    return cells.size() > 2 && cells.get(1).replace("`", "").equals(name);
  }
}
