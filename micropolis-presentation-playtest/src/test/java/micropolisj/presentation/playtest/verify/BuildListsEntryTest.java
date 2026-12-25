package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.LocalDate;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.RunStatus;
import micropolisj.presentation.client.score.online.StatusState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What becomes of a submission. */
class BuildListsEntryTest {

  private static final String LIST = Arrival.TEN_YEARS + "/all/everyone";

  @TempDir private Path directory;

  private Checker newChecker() {
    return new Checker(directory);
  }

  @Test
  void takesValueAndFactsOfTheVerdict() {
    Checker checker = newChecker();
    checker.arrive(Arrival.of10Years(1, 9999).withCountry("DE"));
    checker.verdict(idOf(1), "{\"accepted\":true,\"value\":1554,\"facts\":{\"population\":2280}}");

    assertThat(checker.build().rows(LIST, 1))
        .containsExactly(
            new ListRow(
                1,
                idOf(1),
                new ListedName(12, 63, 4821),
                1554,
                LocalDate.of(2027, 1, 5),
                Platform.DESKTOP,
                "DE",
                "3.11.0",
                new RunFacts(2280, null, null, null, null, null, null, null, null, null, null)));
  }

  @Test
  void saysThatAnAcceptedRunIsListed() {
    Checker checker = newChecker();
    checker.accept(Arrival.of10Years(1, 500));

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::state)
        .contains(StatusState.LISTED);
  }

  @Test
  void givesARefusedRunOnlyItsReason() {
    Checker checker = newChecker();
    checker.arrive(Arrival.of10Years(1, 500));
    checker.verdict(idOf(1), "{\"accepted\":false,\"reason\":\"VALUE_DIFFERS\"}");

    Lists lists = checker.build();

    assertThat(lists.written()).containsExactly("status/" + idOf(1) + ".json");
  }

  @Test
  void namesTheReason() {
    Checker checker = newChecker();
    checker.arrive(Arrival.of10Years(1, 500));
    checker.verdict(idOf(1), "{\"accepted\":false,\"reason\":\"OTHER_VERSION\"}");

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::reason)
        .contains(RefusalReason.OTHER_VERSION);
  }

  @Test
  void finishesWhatIsDecided() {
    Checker checker = newChecker();
    checker.accept(Arrival.of10Years(1, 500));
    checker.arrive(Arrival.of10Years(2, 500));
    checker.verdict(idOf(2), "{\"accepted\":false,\"reason\":\"TIMEOUT\"}");
    checker.arrive(Arrival.of10Years(3, 500));

    assertThat(checker.build().done()).containsExactly(idOf(1), idOf(2));
  }

  @Test
  void ignoresAVerdictForAnUnknownRun() {
    Checker checker = newChecker();
    checker.verdict(idOf(1), "{\"accepted\":true,\"value\":5}");

    Lists lists = checker.build();

    assertThat(lists.done()).isEmpty();
  }

  @Test
  void keepsTheFirstEntryOfAnId() {
    Checker checker = newChecker();
    checker.accept(Arrival.of10Years(1, 500));
    checker.build();
    checker.clear();
    checker.arrive(Arrival.of10Years(1, 900));
    checker.verdict(idOf(1), "{\"accepted\":false,\"reason\":\"AIDED\"}");

    Lists lists = checker.build();

    assertThat(lists.written()).isEmpty();
  }
}
