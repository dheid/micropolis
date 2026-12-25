package micropolisj.presentation.client.score.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.SecureRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The secret code of a group of friends. */
class GroupCodeTest {

  private static final String CODE = "0123-4567-89AB-CDEF-P";

  private static String readAndWritten(String typed) {
    return GroupCode.read(typed).map(GroupCode::written).orElse("refused");
  }

  @Test
  void isWrittenInGroupsOfFour() {
    assertThat(GroupCode.create(new SecureRandom()).written())
        .matches("([0-9A-HJKMNP-TV-Z]{4}-){4}[0-9A-HJKMNP-TV-Z]");
  }

  @Test
  void isAnotherOneEveryTime() {
    assertThat(GroupCode.create(new SecureRandom()).written())
        .isNotEqualTo(GroupCode.create(new SecureRandom()).written());
  }

  @Test
  void readsWhatItMade() {
    String made = GroupCode.create(new SecureRandom()).written();

    assertThat(readAndWritten(made)).isEqualTo(made);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "0123456789ABCDEFP",
        " 0123 4567 89ab cdef p\n",
        "O123-4567-89AB-CDEF-P",
        "oI23-4567-89AB-CDEF-P",
        "0l23-4567-89AB-CDEF-P",
      })
  void readsACodeHoweverItIsTyped(String typed) {
    assertThat(readAndWritten(typed)).isEqualTo(CODE);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "friends",
        "0123-4567-89AB-CDEF",
        "0123-4567-89AB-CDEF-PP",
        "1023-4567-89AB-CDEF-P",
        "0123-4567-89AB-CDEG-P",
        "0123-4567-89AB-CDEU-P",
        "AAAA-BBBB-CCCC-DDDD-E",
      })
  void refusesAMistypedOrMadeUpCode(String typed) {
    assertThat(readAndWritten(typed)).isEqualTo("refused");
  }

  @Test
  void tellsACodeOfTheFullLengthFromAPartOfOne() {
    assertThat(
            new boolean[] {
              GroupCode.isComplete("1023-4567-89AB-CDEF-P"), GroupCode.isComplete("0123-4567")
            })
        .containsExactly(true, false);
  }

  /** The SHA-256 of the capitals without hyphens, which server and checker take as it is. */
  @Test
  void isKnownOutsideByTheHashOfItsCharacters() {
    assertThat(GroupCode.read("0123-4567-89ab-cdef-p").orElseThrow().hash())
        .isEqualTo("54e398fe435d9332e8dda50c4afbc3491d350a6c0827d68da7c43af76fa4b779");
  }

  @Test
  void doesNotShowItselfInALog() {
    assertThat(GroupCode.read(CODE).orElseThrow().toString()).doesNotContain("4567");
  }
}
