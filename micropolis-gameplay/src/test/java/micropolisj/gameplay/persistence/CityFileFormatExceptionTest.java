package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;

class CityFileFormatExceptionTest {

  @Test
  void keepsTheReasonWhyAFileIsNoCity() {
    IOException reason = new IOException("truncated");

    assertThat(new CityFileFormatException("damaged", reason)).hasCause(reason);
  }
}
