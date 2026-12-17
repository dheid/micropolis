package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileFrameTest {

  @Test
  void readsTheOffsetAfterTheAtSign() {
    assertThat(TileFrame.parse("coal_smoke_frames@32,16"))
        .isEqualTo(new TileFrame("coal_smoke_frames", 32, 16));
  }

  @Test
  void startsAtTheCornerWithoutOffset() {
    assertThat(TileFrame.parse("dirt")).isEqualTo(new TileFrame("dirt", 0, 0));
  }

  @Test
  void readsAnOffsetWithOnlyTheHorizontalPart() {
    assertThat(TileFrame.parse("roads@48")).isEqualTo(new TileFrame("roads", 48, 0));
  }
}
