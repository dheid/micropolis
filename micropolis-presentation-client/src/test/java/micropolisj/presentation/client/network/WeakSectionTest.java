package micropolisj.presentation.client.network;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

class WeakSectionTest {

  @Test
  void isMarkedAtItsMiddleTile() {
    WeakSection section =
        new WeakSection(
            3, List.of(new CityLocation(1, 1), new CityLocation(2, 1), new CityLocation(3, 1)));

    assertThat(section.middle()).isEqualTo(new CityLocation(2, 1));
  }
}
