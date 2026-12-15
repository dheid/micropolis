package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import micropolisj.gameplay.City;
import micropolisj.subsystem.platform.InterfaceLook;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BudgetPanelSpacingTest {

  private static final int COLUMN_GAP = 8;
  private static final int ROW_GAP = 2;

  @AfterEach
  void restoreTheInterfaceSize() {
    InterfaceLook.zoom(1);
  }

  private static City cityWithHistory() {
    City city = new City(new Random(5));
    for (int i = 0; i < 200_000 && city.getBudget().getHistory().size() < 3; i++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  /** The pairs of neighbors in a grid that are closer than the gap. */
  private static List<String> crowded(JPanel grid) {
    List<String> found = new ArrayList<>();
    Component[] cells = grid.getComponents();
    for (int i = 0; i < cells.length; i++) {
      for (int j = i + 1; j < cells.length; j++) {
        Rectangle tooClose = cells[i].getBounds();
        tooClose.grow(Spacing.length(COLUMN_GAP), Spacing.length(ROW_GAP));
        if (tooClose.intersects(cells[j].getBounds())) {
          found.add(cells[i].getBounds() + " and " + cells[j].getBounds());
        }
      }
    }
    return found;
  }

  @ParameterizedTest
  @ValueSource(floats = {1, 1.75f})
  void keepsTheCellsApartAtItsPreferredSize(float zoom) {
    InterfaceLook.zoom(zoom);
    BudgetPanel panel = CityPanels.budgetPanel(cityWithHistory(), () -> {});

    Snapshot.picture(panel, panel.getPreferredSize());

    assertThat(
            Snapshot.parts(panel, JPanel.class)
                .filter(grid -> grid.getLayout() instanceof GridBagLayout)
                .flatMap(grid -> crowded(grid).stream()))
        .isEmpty();
  }
}
