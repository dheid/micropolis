package micropolisj.presentation.client.game;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.update.UpdateResult;
import micropolisj.presentation.client.update.UpdateStatus;
import org.junit.jupiter.api.Test;

class UpdateAnnouncementTest {
  private static final String PAGE = "https://github.com/dheid/micropolis/releases/tag/v2.10.0";
  private static final UpdateResult NEWER = new UpdateResult(UpdateStatus.NEWER, "2.10.0", PAGE);

  private final FakePrompts prompts = new FakePrompts();
  private final FakeReleasePrompts releases = new FakeReleasePrompts();
  private final List<URI> opened = new ArrayList<>();

  @Test
  void offersTheNewReleaseByVersion() {
    UpdateAnnouncement.announce(NEWER, releases, prompts, opened::add);

    assertThat(releases.getOffered()).containsExactly("2.10.0");
  }

  @Test
  void opensTheReleasePageWhenTheOfferIsAccepted() {
    releases.setAccepted(true);

    UpdateAnnouncement.announce(NEWER, releases, prompts, opened::add);

    assertThat(opened).containsExactly(URI.create(PAGE));
  }

  @Test
  void opensNothingWhenTheOfferIsDeclined() {
    UpdateAnnouncement.announce(NEWER, releases, prompts, opened::add);

    assertThat(opened).isEmpty();
  }

  @Test
  void showsTheAddressWhenNoBrowserStarts() {
    releases.setAccepted(true);

    UpdateAnnouncement.announce(NEWER, releases, prompts, address -> false);

    assertThat(prompts.getInformation())
        .containsExactly(STRINGS.getString("about.no_browser") + "\n" + PAGE);
  }

  @Test
  void saysThatTheGameIsUpToDate() {
    UpdateAnnouncement.announce(
        new UpdateResult(UpdateStatus.UP_TO_DATE, "", ""), releases, prompts, opened::add);

    assertThat(prompts.getInformation()).containsExactly(STRINGS.getString("update.up_to_date"));
  }

  @Test
  void saysThatTheNetworkIsMissing() {
    UpdateAnnouncement.announce(
        UpdateResult.failed(UpdateStatus.OFFLINE), releases, prompts, opened::add);

    assertThat(prompts.getInformation()).containsExactly(STRINGS.getString("update.offline"));
  }
}
