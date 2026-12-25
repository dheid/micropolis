package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ListedNameTest {

  @ParameterizedTest
  @CsvSource({"-1, 0, 1000", "0, 1000, 1000", "0, 0, 999", "0, 0, 10000"})
  void refusesNumbersThatNoNameHas(int adjective, int noun, int number) {
    assertThatIllegalArgumentException().isThrownBy(() -> new ListedName(adjective, noun, number));
  }
}
