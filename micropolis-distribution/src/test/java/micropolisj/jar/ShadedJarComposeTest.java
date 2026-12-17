package micropolisj.jar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The player JAR starts the game with Compose on every supported system and processor. */
class ShadedJarComposeTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "libskiko-linux-x64.so",
        "libskiko-linux-arm64.so",
        "skiko-windows-x64.dll",
        "skiko-windows-arm64.dll",
        "libskiko-macos-x64.dylib",
        "libskiko-macos-arm64.dylib",
      })
  void carriesTheNativeSkikoLibrary(String library) throws IOException {
    assertThat(ShadedJar.entryNames()).contains(library);
  }

  @Test
  void carriesTheSaveableRuntimeOfBothGroups() throws IOException {
    List<String> names = ShadedJar.entryNames();
    assertThat(names)
        .contains(
            "androidx/compose/runtime/saveable/SaveableStateRegistry.class",
            "androidx/compose/runtime/saveable/SaveableStateRegistryKt.class");
  }
}
