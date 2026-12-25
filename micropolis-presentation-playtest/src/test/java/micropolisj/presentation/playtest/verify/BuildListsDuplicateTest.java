package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.RunStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A run that is in a list already is not listed a second time. */
class BuildListsDuplicateTest {

  private static final String LIST = Arrival.TEN_YEARS + "/all/everyone";

  private static final Arrival FIRST = Arrival.of10Years(1, 500);

  private static final Arrival SAME_RUN = Arrival.of10Years(2, 500).withMoves(FIRST.moves());

  @TempDir private Path directory;

  private Checker newChecker() {
    return new Checker(directory);
  }

  @Test
  void listsARunOnce() {
    Checker checker = newChecker();
    checker.accept(FIRST);
    checker.accept(SAME_RUN);

    assertThat(checker.build().rows(LIST, 1)).extracting(ListRow::id).containsExactly(idOf(1));
  }

  @Test
  void saysWhyARunThatIsListedAlreadyIsRefused() {
    Checker checker = newChecker();
    checker.accept(FIRST);
    checker.build();
    checker.clear();
    checker.accept(SAME_RUN);

    assertThat(checker.build().statusOf(idOf(2)))
        .map(RunStatus::reason)
        .contains(RefusalReason.DUPLICATE);
  }

  @Test
  void listsTheRunOnAnotherBoardToo() {
    Checker checker = newChecker();
    checker.accept(FIRST);
    checker.accept(SAME_RUN.withBoard("after-10-years/none/modern/hard"));

    assertThat(checker.build().rows("after-10-years/none/modern/hard/all/everyone", 1))
        .extracting(ListRow::id)
        .containsExactly(idOf(2));
  }

  @Test
  void listsARunAgainOnceItsEntryIsRemoved() {
    Checker checker = newChecker();
    checker.accept(FIRST);
    checker.build();
    checker.clear();
    checker.remove(idOf(1), Arrival.SECRET);
    checker.build();
    checker.clear();
    checker.accept(SAME_RUN);

    assertThat(checker.build().rows(LIST, 1)).extracting(ListRow::id).containsExactly(idOf(2));
  }
}
