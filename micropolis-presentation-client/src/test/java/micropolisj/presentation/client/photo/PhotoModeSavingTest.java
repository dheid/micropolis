package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PhotoModeSavingTest {
  private final PhotoMode mode = new PhotoMode();

  @Test
  void blocksSavingAgainWhileSaving() {
    mode.startSaving();

    assertThat(mode.isSaving()).isTrue();
  }

  @Test
  void showsTheTextWhenSavingEnds() {
    mode.startSaving();

    mode.finishSaving("Saved city.png");

    assertThat(mode.getStatus()).isEqualTo("Saved city.png");
  }

  @Test
  void allowsSavingAgainWhenSavingEnds() {
    mode.startSaving();

    mode.finishSaving("x");

    assertThat(mode.isSaving()).isFalse();
  }

  @Test
  void forgetsTheTextOnEnteringAgain() {
    mode.enter();
    mode.finishSaving("Saved city.png");
    mode.leave();

    mode.enter();

    assertThat(mode.getStatus()).isEmpty();
  }

  @Test
  void savesWithWhatWasSet() {
    List<String> calls = new ArrayList<>();
    mode.setSaver(() -> calls.add("saved"));

    mode.save();

    assertThat(calls).containsExactly("saved");
  }

  @Test
  void savesNothingWithoutASaver() {
    mode.save();

    assertThat(mode.isSaving()).isFalse();
  }
}
