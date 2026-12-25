package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.RunStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Damaged input. */
class BuildListsFailureTest {

  @TempDir private Path directory;

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "null",
        "{}",
        "{\"entries\":[],\"statuses\":[]}",
        "{\"entries\":[null],\"statuses\":[],\"published\":{}}",
        "{\"entries\":[],\"statuses\":[],\"published\":{\"../x\":\"\"}}",
        "{\"entries\":[],\"statuses\":[],\"published\":{},\"more\":1}"
      })
  void endsWithoutOutputForADamagedFileOfEntries(String damaged) throws IOException {
    Path entries = directory.resolve("entries.json");
    Files.writeString(entries, damaged, UTF_8);
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    checker.setPreviousEntries(entries);

    Lists lists = checker.build();

    assertThat(lists.status() == 1 && !Files.exists(lists.out())).isTrue();
  }

  @Test
  void leavesTheDamagedFileAsItIs() throws IOException {
    Path entries = directory.resolve("entries.json");
    Files.writeString(entries, "{broken", UTF_8);
    Checker checker = new Checker(directory);
    checker.setPreviousEntries(entries);

    checker.build();

    assertThat(entries).hasContent("{broken");
  }

  @Test
  void failsWithoutItsFileOfEntries() {
    Checker checker = new Checker(directory);
    checker.setPreviousEntries(directory.resolve("missing.json"));

    assertThat(checker.build().status()).isEqualTo(1);
  }

  @Test
  void writesNothingIntoAFolderThatHoldsSomething() throws IOException {
    Path out = Files.createDirectory(directory.resolve("used"));
    Files.writeString(out.resolve("old"), "old", UTF_8);

    assertThat(new Checker(directory).run(Checker.NOW, out, null)).isEqualTo(1);
  }

  static Stream<String> submissions() {
    Arrival arrival = Arrival.of10Years(1, 500);
    String good = arrival.json();
    return Stream.of(
        "",
        "null",
        "[1]",
        good.replace("\"value\":500", "\"value\":-1"),
        good.replace("\"value\":500", "\"value\":\"500\""),
        good.replace("\"value\":500,", ""),
        good.replace("000000000001", "000000000002"),
        good.replace("after-10-years", "after-11-years"),
        good.replace("12-63-4821", "12-63"),
        good.replace("12-63-4821", "12-6300-4821"),
        good.replace("desktop", "DESKTOP"),
        good.replace("2027-01-05", "2027-02-30"),
        good.replace("2027-01-05", "+12027-01-05"),
        good.replace("3.11.0", "3.11"),
        good.replace(arrival.moves(), "AAECA"),
        good.replace(arrival.moves(), "A".repeat(1_500_000)),
        good.replace("}", ",\"extra\":1}"),
        good.replace("}", "}{}"));
  }

  @ParameterizedTest
  @MethodSource("submissions")
  void refusesADamagedSubmissionAndFinishesIt(String json) {
    Checker checker = new Checker(directory);
    checker.put(idOf(1) + ".submission.json", json);
    checker.verdict(idOf(1), "{\"accepted\":false,\"reason\":\"DAMAGED\"}");
    checker.accept(Arrival.of10Years(3, 500));

    Lists lists = checker.build();

    assertThat(lists.statusOf(idOf(1)).map(RunStatus::reason).orElse(null))
        .isEqualTo(RefusalReason.DAMAGED);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "{}",
        "{\"accepted\":true}",
        "{\"accepted\":false}",
        "{\"accepted\":true,\"value\":-5}",
        "{\"accepted\":true,\"value\":5,\"reason\":\"AIDED\"}",
        "{\"accepted\":true,\"value\":5,\"facts\":{\"population\":-1}}"
      })
  void leavesARunWithADamagedVerdictForLater(String verdict) {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.verdict(idOf(1), verdict);

    Lists lists = checker.build();

    assertThat(lists.done()).isEmpty();
  }
}
