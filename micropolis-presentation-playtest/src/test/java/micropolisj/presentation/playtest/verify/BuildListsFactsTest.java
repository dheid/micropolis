package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.online.ListRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** A list takes no text of its own from a verdict. */
class BuildListsFactsTest {

  private static final String LIST = Arrival.TEN_YEARS + "/all/everyone";

  @TempDir private Path directory;

  private RunFacts listedFacts(String facts) {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.verdict(idOf(1), "{\"accepted\":true,\"value\":500,\"facts\":{" + facts + "}}");
    return checker.build().rows(LIST, 1).stream().map(ListRow::facts).findFirst().orElseThrow();
  }

  @Test
  void leavesOutTheVersionOfAVerdict() {
    assertThat(listedFacts("\"gameVersion\":\"some text\"").gameVersion()).isNull();
  }

  @ParameterizedTest
  @ValueSource(strings = {"some text", "crime", ""})
  void leavesOutAProblemThatIsNone(String text) {
    assertThat(listedFacts("\"worstProblem\":\"" + text + "\"").worstProblem()).isNull();
  }

  @Test
  void keepsAProblemThatTheGameKnows() {
    assertThat(listedFacts("\"worstProblem\":\"CRIME\"").worstProblem()).isEqualTo("CRIME");
  }
}
