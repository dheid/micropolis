package micropolisj.presentation.playtest.sweep;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SpreadTest {

  @Test
  void takesTheLeastTheQuartilesAndTheMostInAnyOrder() {
    assertThat(Spread.over(List.of(50, 10, 30, 20, 40))).isEqualTo(new Spread(10, 20, 30, 40, 50));
  }

  @Test
  void roundsToWholeNumbers() {
    // the quartiles are 1.25, 1.5 and 1.75
    assertThat(Spread.over(List.of(1, 2))).isEqualTo(new Spread(1, 1, 2, 2, 2));
  }

  @Test
  void roundsALossLikeAGainSoThatSwappedScriptsMirrorEachOther() {
    assertThat(Spread.over(List.of(-1, -2))).isEqualTo(new Spread(-2, -2, -2, -1, -1));
  }
}
