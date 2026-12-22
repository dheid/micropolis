package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DemolitionCheckWarningTest {
  private final DemolitionTown town = new DemolitionTown();

  @BeforeEach
  void buildPlant() {
    town.buildPlantWithFourZones();
  }

  @Test
  void countsTheZonesAndCanBeUndoneWithUndoAllowed() {
    assertThat(warning(/* undoAllowed= */ true))
        .isEqualTo(new DemolitionWarning(4, /* undoable= */ true));
  }

  @Test
  void cannotBeUndoneWithoutUndo() {
    assertThat(warning(/* undoAllowed= */ false))
        .isEqualTo(new DemolitionWarning(4, /* undoable= */ false));
  }

  @Test
  void theClassicModeSaysNothingNewWithUndoAllowed() {
    town.getCity().getSettings().setMode(GameMode.CLASSIC);

    assertThat(warning(/* undoAllowed= */ true))
        .isEqualTo(new DemolitionWarning(0, /* undoable= */ false));
  }

  private DemolitionWarning warning(boolean undoAllowed) {
    return town.getCheck().warningFor(town.bulldozePlant(), undoAllowed);
  }
}
