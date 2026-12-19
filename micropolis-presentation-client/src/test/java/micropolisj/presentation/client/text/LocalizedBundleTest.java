package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

/** A bundle that follows the language the player chose. */
class LocalizedBundleTest {
  private static final String KEY = "citytime";

  private final ResourceBundle bundle = new LocalizedBundle("strings.GuiStrings");

  @Test
  void knowsTheKeysOfItsBundle() {
    assertThat(bundle.containsKey(KEY)).isTrue();
  }

  @Test
  void listsTheKeysOfItsBundle() {
    assertThat(Collections.list(bundle.getKeys())).contains(KEY);
  }
}
