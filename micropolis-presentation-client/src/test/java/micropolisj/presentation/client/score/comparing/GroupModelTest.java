package micropolisj.presentation.client.score.comparing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.profile.GroupCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Starting and joining a group of friends. */
class GroupModelTest {

  private static final String CODE = "0123-4567-89AB-CDEF-P";

  private final Comparing comparing = new Comparing();

  private GroupModel model;

  @BeforeEach
  void open() {
    Locale.setDefault(Locale.US);
    model = comparing.shown().getGroup();
  }

  @Test
  void startsAGroupWithACodeOfTheGame() {
    model.start();

    assertThat(model.view().code().flatMap(GroupCode::read)).isPresent();
  }

  @Test
  void joinsWithATypedCode() {
    model.join(" 0123 4567 89ab cdef p ");

    assertThat(model.view().code()).contains(CODE);
  }

  @Test
  void saysThatACodeWithATypingMistakeIsNotOne() {
    model.join("1023-4567-89AB-CDEF-P");

    assertThat(model.view().problem())
        .contains(
            "This code has a typing mistake, or the game did not make it. Copy it again from your"
                + " friend.");
  }

  @Test
  void saysHowLongACodeIs() {
    model.join("our club");

    assertThat(model.view().problem())
        .contains(
            "A group code has 17 letters and digits. Copy the whole code from your friend, or"
                + " press “Start a Group”.");
  }

  @Test
  void joinsNoGroupWithAMistypedCode() {
    model.join("1023-4567-89AB-CDEF-P");

    assertThat(comparing.getProfile().group()).isEmpty();
  }

  @Test
  void sendsNothingForStartingOrJoining() {
    model.start();
    model.join(CODE);

    assertThat(comparing.getReader().getRequests()).hasSize(1);
  }

  @Test
  void forgetsTheProblemOnceItOpensAnew() {
    model.join("our club");

    model.reset();

    assertThat(model.view().problem()).isEmpty();
  }
}
