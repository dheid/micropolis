package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.profile.GroupCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The list of a group of friends, as the game asks for it and the checker stores it. */
class BuildListsGroupTest {

  @TempDir private Path directory;

  @Test
  void storesTheListWhereTheGameOfAFriendLooksForIt() {
    GroupCode code = GroupCode.read("o123 4567 89ab cdef p").orElseThrow();
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500).withGroup(code.hash()));

    assertThat(checker.build().written())
        .contains(TEN_YEARS + "/all/group-54e398fe435d9332e8dda50c4afbc349/summary.json");
  }
}
