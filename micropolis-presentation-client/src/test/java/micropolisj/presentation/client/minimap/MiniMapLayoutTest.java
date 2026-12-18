package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MiniMapLayoutTest {
  @Test
  void followsTheProportionsOfTheCity() {
    assertThat(MiniMapLayout.heightFor(120, 100)).isEqualTo(MiniMapLayout.HEADER_HEIGHT + 216);
  }
}
