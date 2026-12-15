package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The edit menu, which offers undo and redo only if the player allows them. */
class EditMenuTest {
  private static final String EDIT = "menu.edit";
  private static final String UNDO = "menu.edit.undo";
  private static final int FUNDS = 10_000;

  private final MenuBarFixture fixture = new MenuBarFixture();

  private void allowUndo(boolean allowed) {
    fixture
        .getBar()
        .showOptions(
            fixture.getGame().city().getSettings().getOptions(),
            /* soundOn= */ true,
            /* announcesScenario= */ false,
            InterpolationMode.BILINEAR,
            allowed);
  }

  @Test
  void offersNoUndoUnlessAllowed() {
    allowUndo(false);

    assertThat(fixture.item(EDIT, UNDO).isEnabled()).isFalse();
  }

  @Test
  void undoRefundsTheLastStroke() {
    City city = fixture.getGame().city();
    city.getBudget().setTotalFunds(FUNDS);
    fixture.getStrokes().apply(MicropolisTool.PARK.beginStroke(city.getToolTarget(), 30, 30));
    allowUndo(true);

    fixture.item(EDIT, UNDO).doClick();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(FUNDS);
  }
}
