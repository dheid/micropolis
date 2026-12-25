package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.publishing.ScoreParcel;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Publishing as a member of a group of friends. */
class GroupPublishingTest {

  private static final GroupCode CODE = GroupCode.read("0123-4567-89AB-CDEF-P").orElseThrow();

  @TempDir private Path folder;

  private Sharing sharing;

  @BeforeEach
  void open() {
    sharing = new Sharing(folder);
  }

  private PublishModel publishing() {
    return sharing.getShared().publishing(sharing.reached(TEN_YEARS, 1, 1554));
  }

  private static Stream<String> alsoSent(PublishModel model) {
    return model.view().alsoSent().stream().map(AlsoSent::sentence);
  }

  @Test
  void saysThatTheResultGoesToTheGroupToo() {
    sharing.getProfile().joinGroup(CODE);

    assertThat(alsoSent(publishing()))
        .contains(
            "The fingerprint of the code of your group. The result also appears in its list.");
  }

  @Test
  void saysNothingOfAGroupToOthers() {
    assertThat(alsoSent(publishing())).noneMatch(row -> row.contains("group"));
  }

  @Test
  void keepsTheGroupOfThePressForAResultThatWaits() {
    CompletableFuture<@Nullable Void> arrival = new CompletableFuture<>();
    sharing.getServer().setArrival(arrival);
    sharing.getProfile().joinGroup(CODE);
    publishing().publish();
    sharing.getShared().publishing(sharing.reached(TEN_YEARS, 2, 1600)).publish();

    sharing.getProfile().leaveGroup();
    arrival.complete(null);

    assertThat(sharing.getServer().getSent())
        .extracting(ScoreParcel::group)
        .containsExactly(CODE.hash(), CODE.hash());
  }
}
