package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/** Numbers and money the way each language of the game writes them. */
class GameFormatsLocaleTest {

  @Test
  void showsAGainWithAPlusSignInGerman() {
    assertThat(GameFormats.fundsChange(1200, Locale.GERMAN)).isEqualTo("+1.200 $");
  }

  @Test
  void showsALossWithAMinusSignInFrench() {
    assertThat(GameFormats.fundsChange(-1234, Locale.FRENCH)).isEqualTo("−1 234 $");
  }
}
