package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static micropolisj.presentation.client.score.sharing.Sharing.entry;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.listing.OnlineNote;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What a result says about the online lists. */
class SharedResultsNoteTest {

  @TempDir private Path folder;

  @Test
  void offersToPublishAResultWithItsRecord() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.reached(TEN_YEARS, 1, 100);

    assertThat(sharing.getShared().detail(entry))
        .contains(new OnlineNote("", /* publishable= */ true));
  }

  @Test
  void saysNothingInTheRowOfAResultThatWasNeverSent() {
    Sharing sharing = new Sharing(folder);

    assertThat(sharing.getShared().word(sharing.reached(TEN_YEARS, 1, 100))).isEmpty();
  }

  @Test
  void asksTheServerNothingBeforePublishIsPressed() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.reached(TEN_YEARS, 1, 100);

    sharing.getShared().word(entry);
    sharing.getShared().detail(entry);
    sharing.refresh();
    PublishModel model = sharing.getShared().publishing(entry);
    model.view();
    model.anotherName();
    model.chooseCountry("DE");

    assertThat(sharing.getServer().getRequests()).isEmpty();
  }

  @Test
  void saysWhyAResultWithoutRecordCannotBePublished() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = entry(TEN_YEARS, 1, 100);

    assertThat(sharing.getShared().detail(entry))
        .contains(
            new OnlineNote(
                "No moves were kept for this result, for example because it is older than"
                    + " publishing. It stays on this computer.",
                /* publishable= */ false));
  }

  @Test
  void saysThatOnlyAReleaseCanPublish() {
    Sharing sharing = new Sharing(folder, "3.1.0-SNAPSHOT");
    ScoreEntry entry = sharing.reached(TEN_YEARS, 1, 100);

    assertThat(sharing.sentence(entry))
        .isEqualTo("Only released versions of the game can publish results.");
  }

  @ParameterizedTest
  @EnumSource(value = SubmissionState.class, names = "UNCONFIRMED", mode = EnumSource.Mode.EXCLUDE)
  void offersNoSecondPublication(SubmissionState state) {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.published(1, 100, state);

    assertThat(sharing.getShared().detail(entry)).map(OnlineNote::publishable).contains(false);
  }

  @Test
  void offersToSendAgainWhatMayNotHaveArrived() {
    Sharing sharing = new Sharing(folder);
    ScoreEntry entry = sharing.published(1, 100, SubmissionState.UNCONFIRMED);

    assertThat(sharing.getShared().detail(entry)).map(OnlineNote::publishable).contains(true);
  }
}
