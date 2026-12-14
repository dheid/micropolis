package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CityRectTextTest {

  @Test
  void namesPositionAndSize() {
    CityRect rect = new CityRect();
    rect.setX(1);
    rect.setY(2);
    rect.setWidth(3);
    rect.setHeight(4);

    assertThat(rect).hasToString("[1,2,3x4]");
  }
}
