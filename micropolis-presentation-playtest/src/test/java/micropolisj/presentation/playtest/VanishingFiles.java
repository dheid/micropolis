package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;

/** City files that are gone when they are read, as if deleted after the city was loaded. */
final class VanishingFiles implements CityFiles {

  @Override
  public InputStream read(String file) throws IOException {
    throw new IOException("gone");
  }

  @Override
  public Path toWrite(String file) throws CommandException {
    throw new CommandException("no writing");
  }
}
