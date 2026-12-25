package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ListedNameWireFormTest {

  @Test
  void isSentAsThreeNumbersWithoutLeadingZeros() {
    assertThat(new ListedName(3, 0, 4821).wireForm()).isEqualTo("3-0-4821");
  }

  @Test
  void isReadFromItsSentForm() {
    assertThat(ListedName.fromWireForm("12-63-4821")).contains(new ListedName(12, 63, 4821));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "1-2", "a-b-c", "1-2-999", "1000-2-4821", "1-2-4821-5"})
  void readsNoNameFromOtherText(String text) {
    assertThat(ListedName.fromWireForm(text)).isEmpty();
  }
}
