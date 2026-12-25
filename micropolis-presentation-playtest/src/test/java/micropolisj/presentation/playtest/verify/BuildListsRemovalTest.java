package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static micropolisj.presentation.playtest.verify.Arrival.SECRET;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Requests for removal. */
class BuildListsRemovalTest {

  @TempDir private Path directory;

  /** A checker that has listed the run 1. */
  private Checker listed() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500).withCountry("DE"));
    checker.build();
    checker.clear();
    return checker;
  }

  @Test
  void takesAnEntryOutOfEveryList() {
    Checker checker = listed();
    checker.remove(idOf(1), SECRET);

    int lists = 9;

    // a page and a summary of each list; the status stays and says that the run is removed
    assertThat(checker.build().removed()).hasSize(lists * 2);
  }

  @Test
  void keepsNothingOfARemovedEntry() throws IOException {
    Checker checker = listed();
    checker.remove(idOf(1), SECRET);

    Lists lists = checker.build();

    assertThat(Files.readString(lists.out().resolve("entries.json"), UTF_8))
        .doesNotContain("\"DE\"");
  }

  @Test
  void finishesTheRequest() {
    Checker checker = listed();
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().done()).containsExactly(idOf(1));
  }

  @Test
  void changesNothingWithAWrongSecret() {
    Checker checker = listed();
    checker.remove(idOf(1), "b".repeat(64));

    Lists lists = checker.build();

    assertThat(lists.written()).isEmpty();
  }

  @Test
  void removesNoFileWithAWrongSecret() {
    Checker checker = listed();
    checker.remove(idOf(1), "b".repeat(64));

    assertThat(checker.build().removed()).isEmpty();
  }

  @Test
  void doesNotListARunThatIsRemovedBeforeItIsBuilt() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    checker.remove(idOf(1), SECRET);

    Lists lists = checker.build();

    assertThat(lists.written()).containsExactly("status/" + idOf(1) + ".json");
  }

  @Test
  void keepsAWaitingRunThatARequestWithAWrongSecretNames() {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.remove(idOf(1), "b".repeat(64));

    assertThat(checker.build().done()).isEmpty();
  }
}
