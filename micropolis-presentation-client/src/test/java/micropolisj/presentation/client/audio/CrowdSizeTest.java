package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A handful of voices in the village, many in the metropolis. */
class CrowdSizeTest {

  @ParameterizedTest
  @CsvSource({"0, small", "1, small", "2, large", "5, large"})
  void growsWithTheCity(int sizeClass, String size) {
    CrowdFixture fixture = new CrowdFixture();
    fixture.grow(sizeClass);

    fixture.tax(7, 5);

    assertThat(fixture.played()).containsExactly("crowd-cheer-" + size);
  }

  @ParameterizedTest
  @CsvSource({"0, large", "2, small"})
  void takesTheOtherSizeIfOnlyThatOneHasAFile(int sizeClass, String size) {
    CrowdFixture fixture = new CrowdFixture((set, name) -> onlySize(set, name, size));
    fixture.grow(sizeClass);

    fixture.tax(7, 5);

    assertThat(fixture.played()).containsExactly("crowd-cheer-" + size);
  }

  private static List<URL> onlySize(SoundSet set, String name, String size) {
    return name.endsWith(size) ? MessageSoundsFixture.madeUp(set, name) : List.of();
  }
}
