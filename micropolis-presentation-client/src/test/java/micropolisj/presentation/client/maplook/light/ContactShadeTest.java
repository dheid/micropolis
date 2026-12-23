package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ContactShadeTest {
  @Test
  void theShoreGetsAFaintShade() {
    assertThat(ContactShade.SHORE_SHADE).isBetween(0.01f, 0.11f);
  }
}
