package micropolisj.presentation.client.score.comparing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Leaving a group of friends, which the player confirms. */
class GroupLeavingTest {

  private static final String CODE = "0123-4567-89AB-CDEF-P";

  private final Comparing comparing = new Comparing();

  private GroupModel model;

  @BeforeEach
  void join() {
    Locale.setDefault(Locale.US);
    model = comparing.shown().getGroup();
    model.join(CODE);
  }

  @Test
  void asksBeforeLeaving() {
    model.askToLeave();

    assertThat(model.view())
        .extracting("leaving", "code")
        .containsExactly(true, model.view().code());
  }

  @Test
  void keepsTheGroupIfThePlayerStays() {
    model.askToLeave();

    model.reset();

    assertThat(model.view().code()).contains(CODE);
  }

  @Test
  void forgetsTheGroupOnLeaving() {
    model.askToLeave();

    model.leave();

    assertThat(comparing.getProfile().group()).isEmpty();
  }
}
