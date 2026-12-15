package micropolisj.foundation.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The stored settings keep the constant names as values (docs/SAVE_FORMAT.md, AGENTS.md 6.2). */
class StoredNamesTest {

  @Test
  void themesKeepTheirStoredNames() {
    assertThat(InterfaceTheme.values())
        .extracting(Enum::name)
        .containsExactly("LIGHT", "DARK", "HIGH_CONTRAST");
  }

  @Test
  void interpolationModesKeepTheirStoredNames() {
    assertThat(InterpolationMode.values())
        .extracting(Enum::name)
        .containsExactly("BILINEAR", "NEAREST_NEIGHBOR");
  }
}
