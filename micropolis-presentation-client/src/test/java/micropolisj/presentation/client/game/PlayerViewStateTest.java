package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PlayerViewStateTest {
  private final PlayerViewState state = new PlayerViewState();

  @Test
  void startsWithoutATool() {
    assertThat(state.getView().tool()).isNull();
  }

  @Test
  void remembersTheSelectedTool() {
    state.selectTool(MicropolisTool.PARK);

    assertThat(state.getView().tool()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void puttingTheToolDownForgetsIt() {
    state.selectTool(MicropolisTool.PARK);
    state.selectTool(null);

    assertThat(state.getView().tool()).isNull();
  }

  @Test
  void remembersTheVisibleArea() {
    state.showArea(30, 40, 24);

    assertThat(state.getView()).isEqualTo(new PlayerView(null, 30, 40, 24));
  }

  @Test
  void changingTheAreaKeepsTheTool() {
    state.selectTool(MicropolisTool.PARK);
    state.showArea(30, 40, 24);

    assertThat(state.getView().tool()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void restoresAStoredView() {
    PlayerView stored = new PlayerView(MicropolisTool.ROADS, 5, 6, 8);
    state.restore(stored);

    assertThat(state.getView()).isEqualTo(stored);
  }

  @Test
  void restoringRoundsAnUnknownZoomToTheNearestLevel() {
    state.restore(new PlayerView(null, 5, 6, 15));

    assertThat(state.getView().tileSize()).isEqualTo(16);
  }

  @Test
  void rejectsANegativeCenter() {
    assertThatThrownBy(() -> state.showArea(-1, 0, 16))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
