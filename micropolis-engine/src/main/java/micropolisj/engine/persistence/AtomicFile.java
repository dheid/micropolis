package micropolisj.engine.persistence;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.UUID;

/** Replaces files so that a failure never destroys what was there before. */
public final class AtomicFile {
  /** Produces the new content of a file. */
  @FunctionalInterface
  public interface Content {
    void writeTo(OutputStream out) throws IOException;
  }

  private AtomicFile() {}

  /**
   * Writes a new file next to {@code target} and moves it over the target only when it is complete
   * and on disk. A symbolic link stays a link and the permissions of a replaced file are kept.
   *
   * @throws IOException if writing fails or the target is read-only; the target is unchanged then
   */
  public static void write(Path target, Content content) throws IOException {
    boolean replaces = Files.exists(target);
    Path file = replaces ? target.toRealPath() : target.toAbsolutePath();
    if (replaces && !Files.isWritable(file)) {
      throw new AccessDeniedException(file.toString());
    }
    // not createTempFile, which would give a new city the permissions of a temporary file
    Path temporary =
        Files.createFile(
            file.resolveSibling(file.getFileName() + "." + UUID.randomUUID() + ".tmp"));
    try {
      if (replaces) {
        copyPermissions(file, temporary);
      }
      writeDurably(temporary, content);
      move(temporary, file);
    } finally {
      Files.deleteIfExists(temporary);
    }
  }

  private static void writeDurably(Path file, Content content) throws IOException {
    try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE);
        OutputStream out = new BufferedOutputStream(Channels.newOutputStream(channel))) {
      content.writeTo(out);
      out.flush();
      channel.force(true);
    }
  }

  private static void copyPermissions(Path from, Path to) throws IOException {
    PosixFileAttributeView source = Files.getFileAttributeView(from, PosixFileAttributeView.class);
    PosixFileAttributeView copy = Files.getFileAttributeView(to, PosixFileAttributeView.class);
    if (source != null && copy != null) {
      copy.setPermissions(source.readAttributes().permissions());
    }
  }

  private static void move(Path from, Path to) throws IOException {
    try {
      Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException e) {
      Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
    }
  }
}
