package micropolisj.presentation.client.mod;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;

/** Builds a mod folder for a test, starting with a valid manifest, and reads it. */
@RequiredArgsConstructor
final class ModFolderFixture {

  private final Path folder;

  static ModFolderFixture withManifest(Path folder) throws IOException {
    ModFolderFixture mod = new ModFolderFixture(folder);
    mod.write(ModManifest.FILE_NAME, ManifestText.VALID);
    return mod;
  }

  Path write(String file, String content) throws IOException {
    Path path = folder.resolve(file);
    Files.createDirectories(path.getParent());
    return Files.writeString(path, content);
  }

  /** A sparse file, so that a large one takes neither time nor space. */
  void writeSparse(String file, long length) throws IOException {
    Path path = write(file, "");
    try (RandomAccessFile opened = new RandomAccessFile(path.toFile(), "rw")) {
      opened.setLength(length);
    }
  }

  void link(String file, Path target) throws IOException {
    Path path = folder.resolve(file);
    Files.deleteIfExists(path);
    Files.createSymbolicLink(path, target);
  }

  ModReading<ModFolder> read() {
    return ModFolderReader.read(folder);
  }

  List<ModProblem> problems() {
    return read().getProblems();
  }
}
