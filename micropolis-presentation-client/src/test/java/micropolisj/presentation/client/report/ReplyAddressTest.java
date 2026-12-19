package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReplyAddressTest {

  @ParameterizedTest
  @ValueSource(strings = {"", "  ", "a@example.org", " jane.roe+game@mail.example.org "})
  void acceptsAnAddressOrNone(String address) {
    assertThat(ReplyAddress.isAcceptable(address)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(strings = {"jane", "jane@", "@example.org", "a@b", "a..b@example.org", "a@b.c d"})
  void refusesWhatIsNoAddress(String address) {
    assertThat(ReplyAddress.isAcceptable(address)).isFalse();
  }
}
