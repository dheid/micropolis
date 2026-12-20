package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FoldingPartListenerTest {
  private static final String CHANGED = "changed";

  private final FoldingPart part = FoldingPart.resizable();
  private final List<String> calls = new ArrayList<>();

  @Test
  void tellsItsListenerOfAToggle() {
    part.subscribe(() -> calls.add(CHANGED));

    part.toggle();

    assertThat(calls).containsExactly(CHANGED);
  }

  @Test
  void tellsItsListenerThatItMadeRoom() {
    part.subscribe(() -> calls.add(CHANGED));

    part.fitWindow(true);

    assertThat(calls).containsExactly(CHANGED);
  }

  @Test
  void staysQuietWhenTheRoomChangesNothing() {
    part.subscribe(() -> calls.add(CHANGED));

    part.fitWindow(false);

    assertThat(calls).isEmpty();
  }

  @Test
  void forgetsAListenerThatStopped() {
    part.subscribe(() -> calls.add(CHANGED)).run();

    part.toggle();

    assertThat(calls).isEmpty();
  }
}
