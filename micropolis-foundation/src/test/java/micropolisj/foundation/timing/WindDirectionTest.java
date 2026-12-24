package micropolisj.foundation.timing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WindDirectionTest {

  @Test
  void northPointsOneRowUp() {
    assertThat(WindDirection.NORTH.dy()).isEqualTo(-1);
  }

  @Test
  void eastPointsOneColumnRight() {
    assertThat(WindDirection.EAST.dx()).isEqualTo(1);
  }

  @Test
  void southPointsOneRowDown() {
    assertThat(WindDirection.SOUTH.dy()).isEqualTo(1);
  }

  @Test
  void westPointsOneColumnLeft() {
    assertThat(WindDirection.WEST.dx()).isEqualTo(-1);
  }
}
