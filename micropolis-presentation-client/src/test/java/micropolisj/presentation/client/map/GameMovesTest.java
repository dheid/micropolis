package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Which moves of the view the game makes by itself. */
class GameMovesTest {
  private final GameMoves moves = new GameMoves();
  private final List<Boolean> seen = new ArrayList<>();

  @Test
  void knowsAMoveOfTheGameWhileItRuns() {
    moves.make(() -> seen.add(moves.isMaking()));

    assertThat(seen).containsExactly(true);
  }

  @Test
  void knowsNoMoveOfTheGameAfterwards() {
    moves.make(() -> seen.add(moves.isMaking()));

    assertThat(moves.isMaking()).isFalse();
  }
}
