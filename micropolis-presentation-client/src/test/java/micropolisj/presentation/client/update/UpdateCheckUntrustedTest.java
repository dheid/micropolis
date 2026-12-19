package micropolisj.presentation.client.update;

import static micropolisj.presentation.client.update.ReleaseAnswers.PAGE;
import static micropolisj.presentation.client.update.ReleaseAnswers.RUNNING;
import static micropolisj.presentation.client.update.ReleaseAnswers.TAG;
import static micropolisj.presentation.client.update.ReleaseAnswers.release;
import static micropolisj.presentation.client.update.ReleaseAnswers.runAgainst;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The check against answers that are not to be trusted. */
class UpdateCheckUntrustedTest {

  @Test
  void refusesLinksToOtherPlaces() {
    assertThat(runAgainst(RUNNING, release(TAG, "https://example.org/releases/")).status())
        .isEqualTo(UpdateStatus.UNREADABLE);
  }

  @Test
  void refusesLinksThatLeaveTheRepositoryByDotSegments() {
    String page = "https://github.com/dheid/micropolis/releases/../../evil/x";

    assertThat(runAgainst(RUNNING, release(TAG, page)).status()).isEqualTo(UpdateStatus.UNREADABLE);
  }

  @Test
  void refusesTagsWithoutVersion() {
    assertThat(runAgainst(RUNNING, release("nightly", PAGE)).status())
        .isEqualTo(UpdateStatus.UNREADABLE);
  }

  @Test
  void refusesAnswersThatAreNoJson() {
    assertThat(runAgainst(RUNNING, "<html>").status()).isEqualTo(UpdateStatus.UNREADABLE);
  }

  @Test
  void refusesAnswersWithoutTheMembers() {
    assertThat(runAgainst(RUNNING, "{}").status()).isEqualTo(UpdateStatus.UNREADABLE);
  }
}
