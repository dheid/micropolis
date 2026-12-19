package micropolisj.presentation.client.update;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReleaseVersionTest {

  private static ReleaseVersion version(String text) {
    return ReleaseVersion.parse(text).orElseThrow();
  }

  @Test
  void ranksTenAfterNine() {
    assertThat(version("2.10.0")).isGreaterThan(version("2.9.0"));
  }

  @Test
  void ignoresTheLeadingV() {
    assertThat(version("v2.1.0")).isEqualByComparingTo(version("2.1.0"));
  }

  @Test
  void treatsMissingPartsAsZero() {
    assertThat(version("2.1")).isEqualTo(version("2.1.0"));
  }

  @Test
  void readsTheNumbersOfASnapshot() {
    assertThat(version("2.1.0-SNAPSHOT")).isEqualTo(version("2.1"));
  }

  @Test
  void rejectsTextWithoutNumbers() {
    assertThat(ReleaseVersion.parse("unknown")).isEmpty();
  }

  @Test
  void rejectsHugeNumbers() {
    assertThat(ReleaseVersion.parse("1.99999999999")).isEmpty();
  }
}
