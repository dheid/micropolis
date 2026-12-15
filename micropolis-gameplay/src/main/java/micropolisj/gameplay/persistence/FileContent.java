package micropolisj.gameplay.persistence;

import java.io.IOException;
import java.io.OutputStream;

/** Produces the new content of a file. */
@FunctionalInterface
public interface FileContent {
  void writeTo(OutputStream out) throws IOException;
}
