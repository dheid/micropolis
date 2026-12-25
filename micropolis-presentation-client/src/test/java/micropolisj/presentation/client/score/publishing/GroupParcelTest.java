package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.ID;
import static micropolisj.presentation.client.score.publishing.Samples.RECORD;
import static micropolisj.presentation.client.score.publishing.Samples.SUBMISSION;
import static micropolisj.presentation.client.score.publishing.Samples.entry;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Random;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

/** What a result of a member of a group of friends sends. */
class GroupParcelTest {

  private static final String HASH =
      "54e398fe435d9332e8dda50c4afbc3491d350a6c0827d68da7c43af76fa4b779";

  private static Sender member() {
    FakePreferenceStore preferences = new FakePreferenceStore();
    preferences.store("score.name", "3-4-4821");
    ScoreProfile profile = new ScoreProfile(preferences, new Random(1));
    profile.joinGroup(GroupCode.read("0123-4567-89AB-CDEF-P").orElseThrow());
    return new Sender(profile, "3.1.0", Platform.DESKTOP);
  }

  /** The whole request, so that the code is in no part of it. */
  @Test
  void sendsTheFingerprintOfTheCodeAndNotTheCode() throws IOException {
    try (ScoreServer server = new ScoreServer()) {
      ScoreParcel parcel = (ScoreParcel) ScoreParcel.pack(entry(), RECORD, member(), SUBMISSION);

      server.service().submit(parcel).toCompletableFuture().join();

      assertThat(server.getReceived())
          .containsExactly(
              "POST /submit.php 1 Micropolis protocol=1&id="
                  + ID
                  + "&key=ffe054fe7ae0cb6dc65c3af9b61d5209f439851db43d0ba5997337df154668eb"
                  + "&game=3.1.0&board=after-10-years%2Fnone%2Fmodern%2Fmedium&value=1554"
                  + "&name=3-4-4821&platform=desktop&group="
                  + HASH
                  + "&moves=cnVu");
    }
  }
}
