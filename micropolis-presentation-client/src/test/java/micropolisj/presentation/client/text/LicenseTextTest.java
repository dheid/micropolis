package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LicenseTextTest {

  @Test
  void readsTheShippedLicense() {
    assertThat(LicenseText.read()).contains("GNU GENERAL PUBLIC LICENSE");
  }
}
