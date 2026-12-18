package micropolisj.presentation.client.keys;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ShortcutTest {

  @Test
  void readsModifiersAndKey() {
    assertThat(Shortcut.parse("ctrl shift S"))
        .isEqualTo(new Shortcut("S", /* control= */ true, /* shift= */ true, /* alt= */ false));
  }

  @Test
  void readsAKeyAlone() {
    assertThat(Shortcut.parse("NUMPAD0")).isEqualTo(Shortcut.withoutModifiers("NUMPAD0"));
  }

  @Test
  void readsAListOfAlternatives() {
    assertThat(Shortcut.parseAll("ADD, shift EQUALS"))
        .containsExactly(
            Shortcut.withoutModifiers("ADD"),
            new Shortcut("EQUALS", /* control= */ false, /* shift= */ true, /* alt= */ false));
  }

  @Test
  void rejectsAnUnknownModifier() {
    assertThatThrownBy(() -> Shortcut.parse("hyper S"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void aKeyWithoutModifiersIsPlain() {
    assertThat(Shortcut.withoutModifiers("S").isPlain()).isTrue();
  }

  @Test
  void aKeyWithAModifierIsNotPlain() {
    assertThat(Shortcut.parse("alt S").isPlain()).isFalse();
  }
}
