package micropolisj.presentation.client.score.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.SecureRandom;
import java.util.Random;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

/** The group of the player, which the game keeps. */
class GroupProfileTest {

  private final FakePreferenceStore preferences = new FakePreferenceStore();

  private ScoreProfile profile() {
    return new ScoreProfile(preferences, new Random(1));
  }

  private static GroupCode code() {
    return GroupCode.read("0123-4567-89AB-CDEF-P").orElseThrow();
  }

  @Test
  void isInNoGroupAtFirst() {
    assertThat(profile().groupHash()).isEmpty();
  }

  @Test
  void keepsTheGroupForTheNextStart() {
    profile().joinGroup(code());

    assertThat(profile().group().map(GroupCode::written)).contains("0123-4567-89AB-CDEF-P");
  }

  @Test
  void isInOneGroupOnly() {
    ScoreProfile profile = profile();
    profile.joinGroup(code());
    GroupCode next = GroupCode.create(new SecureRandom());

    profile.joinGroup(next);

    assertThat(profile.groupHash()).contains(next.hash());
  }

  @Test
  void forgetsTheGroupOnLeaving() {
    profile().joinGroup(code());

    profile().leaveGroup();

    assertThat(profile().group()).isEmpty();
  }
}
