package micropolisj.jar;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * The player JAR that the shade plugin built; the tests of it run in {@code verify} (see the pom).
 */
final class ShadedJar {

  private static final Path PATH = Path.of(System.getProperty("micropolis.jar"));

  private ShadedJar() {}

  static String attribute(String name) throws IOException {
    try (JarFile jar = new JarFile(PATH.toFile())) {
      return jar.getManifest().getMainAttributes().getValue(name);
    }
  }

  static List<String> entryNames() throws IOException {
    try (JarFile jar = new JarFile(PATH.toFile())) {
      return jar.stream().map(JarEntry::getName).toList();
    }
  }

  static String text(String entryName) throws IOException {
    try (JarFile jar = new JarFile(PATH.toFile());
        InputStream stream = jar.getInputStream(jar.getEntry(entryName))) {
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
