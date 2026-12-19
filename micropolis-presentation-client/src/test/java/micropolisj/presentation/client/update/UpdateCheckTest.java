package micropolisj.presentation.client.update;

import static micropolisj.presentation.client.update.ReleaseAnswers.PAGE;
import static micropolisj.presentation.client.update.ReleaseAnswers.RUNNING;
import static micropolisj.presentation.client.update.ReleaseAnswers.TAG;
import static micropolisj.presentation.client.update.ReleaseAnswers.json;
import static micropolisj.presentation.client.update.ReleaseAnswers.release;
import static micropolisj.presentation.client.update.ReleaseAnswers.runAgainst;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The check against answers of a working server. */
class UpdateCheckTest {

  @Test
  void namesTheNewerRelease() {
    assertThat(runAgainst(RUNNING, release(TAG, PAGE)))
        .isEqualTo(new UpdateResult(UpdateStatus.NEWER, "2.10.0", PAGE));
  }

  @Test
  void isUpToDateWithTheLatestRelease() {
    assertThat(runAgainst("2.10.0", release(TAG, PAGE)).status())
        .isEqualTo(UpdateStatus.UP_TO_DATE);
  }

  @Test
  void isUpToDateWhenRunningANewerBuild() {
    assertThat(runAgainst("3.0.0-SNAPSHOT", release(TAG, PAGE)).status())
        .isEqualTo(UpdateStatus.UP_TO_DATE);
  }

  @Test
  void ignoresPreReleases() {
    assertThat(runAgainst(RUNNING, json(TAG, PAGE, "false", "true")).status())
        .isEqualTo(UpdateStatus.UP_TO_DATE);
  }

  @Test
  void ignoresDrafts() {
    assertThat(runAgainst(RUNNING, json(TAG, PAGE, "true", "false")).status())
        .isEqualTo(UpdateStatus.UP_TO_DATE);
  }
}
