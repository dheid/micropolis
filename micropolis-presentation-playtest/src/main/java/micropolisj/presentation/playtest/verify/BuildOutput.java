package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.playtest.protocol.Protocol;

/** The folder the lists are built into, which must be empty, so that nothing old is stored. */
final class BuildOutput {

  private final Path folder;

  /**
   * The output folder.
   *
   * @throws IOException if it holds something or cannot be read
   */
  BuildOutput(Path folder) throws IOException {
    this.folder = folder;
    if (Files.exists(folder)) {
      try (DirectoryStream<Path> content = Files.newDirectoryStream(folder)) {
        if (content.iterator().hasNext()) {
          throw new IOException("The output folder is not empty: " + folder);
        }
      }
    }
  }

  /**
   * Writes the files, the lists of what is removed and finished, and the two states of the entries,
   * the final one last.
   *
   * @throws IOException if a file cannot be written
   */
  void write(Publication publication, List<String> done, CheckerState before, CheckerState after)
      throws IOException {
    Path lists = Files.createDirectories(folder.resolve("lists"));
    for (Map.Entry<String, byte[]> file : publication.files().entrySet()) {
      Path target = lists.resolve(file.getKey());
      Files.createDirectories(checkNotNull(target.getParent()));
      Files.write(target, file.getValue());
    }
    write("remove.json", Protocol.JSON.writeValueAsBytes(publication.removed()));
    write("done.json", Protocol.JSON.writeValueAsBytes(done));
    write("entries.pending.json", before.toJson());
    write("entries.json", after.toJson());
  }

  private void write(String name, byte[] content) throws IOException {
    AtomicFile.write(folder.resolve(name), out -> out.write(content));
  }
}
