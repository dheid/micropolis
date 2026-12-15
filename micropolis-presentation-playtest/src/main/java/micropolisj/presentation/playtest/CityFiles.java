package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Where the city files of the commands {@code load} and {@code save} are. */
interface CityFiles {

  /** The file to load for the name a command gave. */
  Path toRead(String file) throws CommandException;

  /** The file to save to for the name a command gave. */
  Path toWrite(String file) throws CommandException;

  /** The content of the city file for the name a command gave. */
  default InputStream read(String file) throws CommandException, IOException {
    return Files.newInputStream(toRead(file));
  }

  /** Called after a city was loaded from the file a command named. */
  default void loaded(String file) throws IOException {
    // only a recording has to keep the file
  }
}
