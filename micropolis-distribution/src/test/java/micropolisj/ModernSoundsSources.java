package micropolisj;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Compares the files of the modern sounds with the table of their sources, whose columns are the
 * file, the script below {@code tools/sounds/}, its function, the author and the licence.
 */
final class ModernSoundsSources {
  private static final int COLUMNS = 5;
  private static final int HEADER_ROWS = 2;

  private ModernSoundsSources() {}

  static List<String> problems(Set<String> files, String table, Predicate<String> scriptExists) {
    Map<String, List<String>> rows =
        table
            .lines()
            .filter(line -> line.startsWith("|"))
            .skip(HEADER_ROWS)
            .map(ModernSoundsSources::cells)
            .collect(Collectors.toMap(List::getFirst, row -> row, (a, b) -> a, TreeMap::new));
    List<String> problems = new ArrayList<>();
    files.stream()
        .filter(file -> !rows.containsKey(file))
        .sorted()
        .forEach(file -> problems.add(file + " has no row"));
    rows.forEach((file, row) -> {
      if (!files.contains(file)) {
        problems.add(file + " has a row but no file");
      }
      if (row.size() != COLUMNS || row.stream().anyMatch(String::isEmpty)) {
        problems.add("The row of " + file + " is incomplete");
      } else if (!scriptExists.test(row.get(1))) {
        problems.add(file + " names a script that does not exist: " + row.get(1));
      }
    });
    return problems;
  }

  private static List<String> cells(String line) {
    String inner = line.substring(1, line.lastIndexOf('|'));
    return Arrays.stream(inner.split("\\|", -1))
        .map(cell -> cell.replace("`", "").strip())
        .toList();
  }
}
