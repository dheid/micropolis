package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.TEN_YEARS;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.stream.IntStream;
import micropolisj.presentation.client.score.online.ListSummary;
import micropolisj.presentation.client.score.online.PageRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The pages and the summary of a list. */
class BuildListsPageTest {

  private static final String LIST = TEN_YEARS + "/all/everyone";

  @TempDir private Path directory;

  /** Entries with the values 1 to {@code count}. */
  private Checker entries(int count) {
    Checker checker = new Checker(directory);
    IntStream.rangeClosed(1, count)
        .forEach(number -> checker.accept(Arrival.of10Years(number, number)));
    return checker;
  }

  @Test
  void splitsIntoPagesOfAHundred() {
    Lists lists = entries(250).build();

    assertThat(lists.written())
        .filteredOn(path -> path.startsWith(LIST + "/"))
        .containsExactly(
            LIST + "/page-1.json",
            LIST + "/page-2.json",
            LIST + "/page-3.json",
            LIST + "/summary.json");
  }

  @Test
  void namesTheValuesOfEachPage() {
    Lists lists = entries(250).build();

    assertThat(lists.summary(LIST).orElseThrow().pages())
        .containsExactly(new PageRange(250, 151), new PageRange(150, 51), new PageRange(50, 1));
  }

  @Test
  void goesOnWithTheRankOfTheWholeList() {
    Lists lists = entries(250).build();

    assertThat(lists.rows(LIST, 3).getFirst().rank()).isEqualTo(201);
  }

  @Test
  void givesTheValueAtEveryPercent() {
    ListSummary summary = entries(250).build().summary(LIST).orElseThrow();

    // the value of the entry at the rank of p percent of 250, at least the first
    assertThat(summary.percentiles())
        .containsExactlyElementsOf(
            IntStream.rangeClosed(0, 100)
                .mapToObj(p -> 251 - Math.max(1, (int) Math.ceil(p * 2.5)))
                .toList());
  }

  @Test
  void countsTheEntries() {
    assertThat(entries(250).build().summary(LIST)).map(ListSummary::count).contains(250);
  }

  @Test
  void repeatsTheOnlyValueAsEveryPercentile() {
    Lists lists = entries(1).build();

    assertThat(lists.summary(LIST).orElseThrow().percentiles()).hasSize(101).containsOnly(1);
  }

  @Test
  void namesThePagesThatAListNoLongerHas() {
    Checker checker = entries(101);
    checker.build();
    checker.clear();
    checker.remove(idOf(5), Arrival.SECRET);

    assertThat(checker.build().removed())
        .contains(LIST + "/page-2.json")
        .doesNotContain(LIST + "/page-1.json");
  }
}
