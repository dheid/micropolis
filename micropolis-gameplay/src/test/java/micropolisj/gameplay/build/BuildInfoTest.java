package micropolisj.gameplay.build;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class BuildInfoTest {

  @Test
  void keepsTheShortCommitHash() {
    assertThat(BuildInfo.from("2.2.0", "69b9309").build()).isEqualTo("69b9309");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"${git.commit.id.abbrev}", "Unknown", "  "})
  void replacesAMissingBuildId(String build) {
    assertThat(BuildInfo.from("2.2.0", build).build()).isEqualTo(BuildInfo.UNKNOWN);
  }

  @Test
  void readsTheVersionTheBuildWroteIntoTheGame() {
    assertThat(BuildInfo.current().version()).isNotEqualTo(BuildInfo.UNKNOWN);
  }

  @ParameterizedTest
  @NullAndEmptySource
  void replacesAMissingVersion(String version) {
    assertThat(BuildInfo.from(version, "69b9309").version()).isEqualTo(BuildInfo.UNKNOWN);
  }
}
