package micropolisj.presentation.playtest;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;

/** The one city file a copy of a city was loaded from, as it was when it was loaded. */
final class RememberedCityFile implements CityFiles {

  private final String name;
  private final byte[] content;

  RememberedCityFile(String name, byte[] content) {
    this.name = name;
    this.content = content.clone();
  }

  @Override
  public InputStream read(String file) throws CommandException {
    if (!name.equals(file)) {
      throw new CommandException("a forecast knows only the city file " + name);
    }
    return new ByteArrayInputStream(content);
  }

  @Override
  public Path toRead(String file) throws CommandException {
    throw new CommandException("a forecast reads no files of its own");
  }

  @Override
  public Path toWrite(String file) throws CommandException {
    throw new CommandException("a forecast writes no files");
  }
}
