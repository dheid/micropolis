package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AnonymizerTest {

  private final Anonymizer anonymizer = new Anonymizer("jdoe", "/home/jdoe");

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "Cannot read /home/jdoe/cities/town.cty | Cannot read <path>",
        "Cannot read /home/jdoe/My Cities/town.cty (No such file) | Cannot read <path> (No such file)",
        "open \"/var/tmp/a.cty\" failed | open \"<path>\" failed",
        "saved to C:\\Users\\Jane Roe\\town.cty | saved to <path>",
        "see file:/opt/games/micropolis.jar! | see <path>",
        "kept in ~/.micropolis/autosave | kept in <path>",
        "\\\\server\\share\\town.cty is gone | <path> is gone",
      })
  void removesFilePaths(String text, String cleaned) {
    assertThat(anonymizer.clean(text)).isEqualTo(cleaned);
  }

  @Test
  void removesTheUserNameInAnyCase() {
    assertThat(anonymizer.clean("JDoe built a road")).isEqualTo("<user> built a road");
  }

  @Test
  void keepsWordsThatContainTheUserName() {
    assertThat(anonymizer.clean("the jdoes live there")).isEqualTo("the jdoes live there");
  }

  @Test
  void removesEmailAddresses() {
    assertThat(anonymizer.clean("mail me: a.b@example.org")).isEqualTo("mail me: <email>");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "the road/rail crossing at 3/4 is gone",
        "at micropolisj.gameplay.City.step(City.java:12)",
        "see https://github.com/dheid/micropolis/issues/1",
      })
  void keepsWhatIsNoPath(String text) {
    assertThat(anonymizer.clean(text)).isEqualTo(text);
  }

  @Test
  void leavesTextAsItIsWithoutAUserName() {
    assertThat(new Anonymizer("", "").clean("a road")).isEqualTo("a road");
  }
}
