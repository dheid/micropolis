package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The words for the states of published results. */
class SharedResultsStateTest {

  @TempDir private Path folder;

  private List<String> refusals() {
    Sharing sharing = new Sharing(folder);
    return Arrays.stream(RefusalReason.values())
        .map(reason -> {
          int number = List.of(RefusalReason.values()).indexOf(reason) + 1;
          ScoreEntry entry = sharing.published(number, number, SubmissionState.TAKEN);
          sharing.getServer().answerStatus(idOf(number), new RunCheck(CheckState.REFUSED, reason));
          sharing.refresh();
          return sharing.sentence(entry);
        })
        .toList();
  }

  @ParameterizedTest
  @EnumSource(SubmissionState.class)
  void saysTheStateOfAPublishedResultInASentence(SubmissionState state) {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.published(1, 100, state);

    assertThat(sharing.sentence(entry)).endsWith(".");
  }

  @ParameterizedTest
  @EnumSource(SubmissionState.class)
  void saysTheStateInTheRow(SubmissionState state) {
    Sharing sharing = new Sharing(folder);

    assertThat(sharing.getShared().word(sharing.published(1, 100, state))).isPresent();
  }

  @Test
  void hasASentenceOfItsOwnForEveryReason() {
    assertThat(refusals()).doesNotHaveDuplicates().hasSize(RefusalReason.values().length);
  }

  @Test
  void namesAReasonInTheRow() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.published(1, 100, SubmissionState.TAKEN);
    sharing
        .getServer()
        .answerStatus(idOf(1), new RunCheck(CheckState.REFUSED, RefusalReason.VALUE_DIFFERS));
    sharing.refresh();

    assertThat(sharing.getShared().word(entry)).contains("Refused: the replay gave another value");
  }

  @Test
  void hasWordsForAReasonOfANewerGame() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.published(1, 100, SubmissionState.TAKEN);
    sharing.getServer().answerStatus(idOf(1), new RunCheck(CheckState.REFUSED, null));
    sharing.refresh();

    assertThat(sharing.getShared().word(entry)).contains("Refused: unknown reason");
  }

  @Test
  void saysThatTheServerCouldNotBeAsked() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.published(1, 100, SubmissionState.TAKEN);
    sharing.getServer().setOtherwise(new RunCheck(CheckState.OFFLINE, null));
    sharing.refresh();

    assertThat(sharing.sentence(entry)).startsWith("The server could not be asked");
  }

  @Test
  void tellsItsListenersWhenAStateArrives() {
    Sharing sharing = new Sharing(folder);
    sharing.published(1, 100, SubmissionState.TAKEN);
    sharing.getServer().answerStatus(idOf(1), new RunCheck(CheckState.LISTED, null));
    List<String> changes = new ArrayList<>();
    sharing.getShared().subscribe(() -> changes.add("changed"));

    sharing.refresh();

    assertThat(changes).isNotEmpty();
  }
}
