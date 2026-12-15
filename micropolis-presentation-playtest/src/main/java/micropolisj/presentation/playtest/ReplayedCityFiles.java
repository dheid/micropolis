package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.protocol.CommandException;

/**
 * The files of a replay: a command names a file without folders, which is read from the report
 * folder and written only into the folder of the replay, because a report may come from anyone.
 */
@RequiredArgsConstructor
public final class ReplayedCityFiles implements CityFiles {

  private final Path source;
  private final Path target;
  private final Set<String> written = new HashSet<>();

  @Override
  public InputStream read(String file) throws CommandException, IOException {
    requirePlainName(file);
    return Files.newInputStream((written.contains(file) ? target : source).resolve(file));
  }

  @Override
  public Path toWrite(String file) throws CommandException {
    requirePlainName(file);
    written.add(file);
    return target.resolve(file);
  }

  private static void requirePlainName(String file) throws CommandException {
    Path name = Path.of(file).getFileName();
    if (name == null || !name.toString().equals(file) || file.startsWith(".")) {
      throw new CommandException("a replay uses only files of its folder, not " + file);
    }
  }
}
