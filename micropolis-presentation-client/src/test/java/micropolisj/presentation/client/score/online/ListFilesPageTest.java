package micropolisj.presentation.client.score.online;

import static micropolisj.presentation.client.score.online.ListFileSamples.PAGE_PATH;
import static micropolisj.presentation.client.score.online.ListFileSamples.page;
import static micropolisj.presentation.client.score.online.ListFileSamples.row;
import static micropolisj.presentation.client.score.online.ListFileSamples.signed;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ListFilesPageTest {

  private static boolean isRead(String content) {
    return new ListFiles(List.of(ListFileSamples.KEYS.getPublic()))
        .page(signed(content), PAGE_PATH, ScoreCategory.AFTER_10_YEARS, 2)
        .isPresent();
  }

  private static String rows(int count) {
    return IntStream.range(0, count)
        .mapToObj(index -> row(101 + index, 900))
        .collect(Collectors.joining(","));
  }

  @Test
  void readsASoundPage() {
    assertThat(isRead(page(row(101, 900) + "," + row(102, 800)))).isTrue();
  }

  @Test
  void readsAFullPage() {
    assertThat(isRead(page(rows(100)))).isTrue();
  }

  @Test
  void leavesOutACountryThatItDoesNotKnowAndKeepsThePage() {
    ListFiles files = new ListFiles(List.of(ListFileSamples.KEYS.getPublic()));
    byte[] file = signed(page(row(101, 900).replace("\"DE\"", "\"XX\"")));

    assertThat(files.page(file, PAGE_PATH, ScoreCategory.AFTER_10_YEARS, 2))
        .hasValueSatisfying(read -> assertThat(read.entries().getFirst().country()).isNull());
  }

  static Stream<String> damaged() {
    String sound = row(101, 900);
    return Stream.of(
        rows(101),
        row(1, 900),
        sound + "," + row(103, 800),
        sound + "," + row(102, 901),
        row(101, -1),
        sound.replace("00000000-0000-4000-8000-000000000001", "../store.php"),
        sound.replace("\"DE\"", "\"DEU\""),
        sound.replace("\"DE\"", "\"de\""),
        sound.replace("\"adjective\":1", "\"adjective\":1000"),
        sound.replace("\"number\":1234", "\"number\":1"),
        sound.replace("desktop", "browser"),
        sound.replace("3.12.0", "<b>3</b>"),
        sound.replace("\"2027-01-04\"", "null"),
        sound.replace("\"value\":900,", ""),
        "null");
  }

  @ParameterizedTest
  @MethodSource("damaged")
  void readsNothingOfADamagedPage(String rows) {
    assertThat(isRead(page(rows))).isFalse();
  }
}
