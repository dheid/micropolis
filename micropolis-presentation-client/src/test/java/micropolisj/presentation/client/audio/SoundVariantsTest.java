package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class SoundVariantsTest {
  private static final String THREE = "test-three";
  private static final String BOP = "bop";

  private final List<String> lookedUp = new ArrayList<>();
  private final SoundVariants variants =
      new SoundVariants(
          (set, name) -> {
            lookedUp.add(set.folder() + name);
            return set.files(name);
          },
          new Random(1));

  private String chosen(String name) {
    return variants.choose(name, variants.files(SoundSet.modern(), name)).toExternalForm();
  }

  @Test
  void neverChoosesTheFileThatWasChosenLast() {
    List<String> files = Stream.generate(() -> chosen(THREE)).limit(50).toList();

    assertThat(IntStream.range(1, files.size()).boxed())
        .noneMatch(index -> files.get(index).equals(files.get(index - 1)));
  }

  @Test
  void takesEveryVariantInItsTurn() {
    assertThat(Stream.generate(() -> chosen(THREE)).limit(50).distinct()).hasSize(3);
  }

  @Test
  void looksAFileUpOnceForEachSetAndName() {
    variants.files(SoundSet.modern(), THREE);
    variants.files(SoundSet.modern(), THREE);
    variants.files(SoundSet.classic(), BOP);
    variants.files(SoundSet.classic(), BOP);

    assertThat(lookedUp).containsExactly("modern/" + THREE, BOP);
  }

  @Test
  void choosesTheOnlyFileAgain() {
    List<URL> files = variants.files(SoundSet.classic(), BOP);
    variants.choose(BOP, files);

    assertThat(variants.choose(BOP, files).getPath()).endsWith("/sounds/bop.wav");
  }
}
