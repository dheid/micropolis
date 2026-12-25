package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.SECRET;
import static micropolisj.presentation.playtest.verify.Arrival.TEN_YEARS;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.online.ListRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Ids are public, so anybody can send a submission or a request for removal that names one. */
class BuildListsRequestTest {

  private static final String LIST = TEN_YEARS + "/all/everyone";

  private static final String OTHER_SECRET = "b".repeat(64);

  @TempDir private Path directory;

  private Checker listed() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    checker.build();
    checker.clear();
    return checker;
  }

  @Test
  void removesAnEntryIfOneOfItsRequestsFits() {
    Checker checker = listed();
    checker.remove(idOf(1), OTHER_SECRET);
    checker.remove(idOf(1), SECRET);
    checker.remove(idOf(1), "c".repeat(64));

    assertThat(checker.build().removed()).contains(LIST + "/summary.json");
  }

  @Test
  void finishesARequestForAnIdWithoutAnEntry() {
    Checker checker = new Checker(directory);
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().done()).containsExactly(idOf(1));
  }

  @Test
  void listsNothingOfARefusedRunThatIsRemovedInTheSameRun() {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.verdict(idOf(1), "{\"accepted\":false,\"reason\":\"AIDED\"}");
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().written()).containsExactly("status/" + idOf(1) + ".json");
  }

  @Test
  void finishesAWaitingRunThatIsRemovedInTheSameRun() {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().done()).containsExactly(idOf(1));
  }

  @Test
  void leavesAWaitingRunOpenForADamagedRequest() {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.put(idOf(1) + "." + Arrival.sha256(SECRET) + ".removal.json", "{}");

    assertThat(checker.build().done()).isEmpty();
  }

  @Test
  void finishesAnotherRunOfAListedIdAtOnce() {
    Checker checker = listed();
    checker.arrive(Arrival.of10Years(1, 900).withSecret(OTHER_SECRET));

    assertThat(checker.build().done()).containsExactly(idOf(1));
  }

  @Test
  void changesNeitherEntryNorStatusForAnotherRunOfAListedId() {
    Checker checker = listed();
    checker.accept(Arrival.of10Years(1, 900).withSecret(OTHER_SECRET));

    assertThat(checker.build().written()).isEmpty();
  }

  @Test
  void keepsAnEntryThatOnlyTheKeyOfAnotherRunWouldRemove() {
    Checker checker = listed();
    checker.accept(Arrival.of10Years(1, 900).withSecret(OTHER_SECRET));
    checker.remove(idOf(1), OTHER_SECRET);

    assertThat(checker.build().removed()).isEmpty();
  }

  @Test
  void leavesTheEntryOfAnIdAsItWasFirstSent() {
    Checker checker = listed();
    checker.accept(Arrival.of10Years(1, 900).withSecret(OTHER_SECRET));
    checker.accept(Arrival.of10Years(2, 100));

    assertThat(checker.build().rows(LIST, 1)).extracting(ListRow::value).containsExactly(500, 100);
  }
}
