package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The test resources hold stand-ins for numbered files of the modern set. */
class SoundSetVariantsTest {

  private static List<String> files(SoundSet set, String name) {
    return set.files(name).stream()
        .map(URL::getPath)
        .map(path -> path.substring(path.lastIndexOf("/sounds/")))
        .toList();
  }

  @Test
  void findsTheNumberedFilesNextToThePlainOne() {
    assertThat(files(SoundSet.modern(), "test-mixed"))
        .containsExactly(
            "/sounds/modern/test-mixed.wav",
            "/sounds/modern/test-mixed-2.wav",
            "/sounds/modern/test-mixed-5.mp3");
  }

  @Test
  void findsNumberedFilesInAFolderWithoutAPlainOne() {
    assertThat(files(SoundSet.modern(), "ambience/test-birds"))
        .containsExactly("/sounds/modern/ambience/test-birds-1.wav");
  }

  @Test
  void takesNoMoreThanFiveVariants() {
    assertThat(files(SoundSet.modern(), "test-sixth")).isEmpty();
  }

  @Test
  void hasNoVariantsInTheClassicSet() {
    assertThat(files(SoundSet.classic(), "tool-query")).containsExactly("/sounds/tool-query.wav");
  }

  @Test
  void takesTheVariantsInsteadOfTheClassicFile() {
    assertThat(files(SoundSet.modern(), "tool-query")).hasSize(3).doesNotHaveDuplicates();
  }
}
