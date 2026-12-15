package micropolisj.jar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/** The manifest of the player JAR keeps what the POM and git know about the project. */
class ShadedJarManifestTest {

  @Test
  void namesTheProject() throws IOException {
    assertThat(ShadedJar.attribute("Implementation-Title")).isEqualTo("Micropolis");
  }

  @Test
  void namesTheVersion() throws IOException {
    assertThat(ShadedJar.attribute("Implementation-Version")).matches("\\d+\\.\\d+\\.\\d+.*");
  }

  @Test
  void repeatsTheVersionAsSpecificationVersion() throws IOException {
    assertThat(ShadedJar.attribute("Specification-Version"))
        .isEqualTo(ShadedJar.attribute("Implementation-Version"));
  }

  @Test
  void namesTheVendor() throws IOException {
    assertThat(ShadedJar.attribute("Implementation-Vendor")).isEqualTo("Daniel Heid");
  }

  @Test
  void namesTheHomepage() throws IOException {
    assertThat(ShadedJar.attribute("Implementation-URL"))
        .isEqualTo("https://github.com/dheid/micropolis");
  }

  @Test
  void namesTheLicenseAsSpdxIdentifier() throws IOException {
    assertThat(ShadedJar.attribute("Bundle-License")).isEqualTo("GPL-3.0-only");
  }

  @Test
  void namesTheCommitTheJarWasBuiltFrom() throws IOException {
    assertThat(ShadedJar.attribute("SCM-Revision")).matches("[0-9a-f]{40}");
  }

  @Test
  void namesTheSourceRepository() throws IOException {
    assertThat(ShadedJar.attribute("SCM-Url"))
        .isEqualTo("https://github.com/dheid/micropolis/tree/main");
  }

  @Test
  void keepsTheMainClass() throws IOException {
    assertThat(ShadedJar.attribute("Main-Class")).isEqualTo("micropolisj.Micropolis");
  }
}
