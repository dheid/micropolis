package micropolisj.presentation.views.dialog;

import java.awt.Component;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.text.GuiStrings;
import org.jspecify.annotations.Nullable;

/** Window around the {@link ScenarioPanel}. */
public final class ScenarioDialog extends JDialog {
  private static final long serialVersionUID = 1L;

  private ScenarioDialog(@Nullable Window owner, AtomicReference<Scenario> chosen) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("scenarios.caption"));
    setModal(true);

    // the previews are only looked at, so chance does not matter to them
    ScenarioPanel panel =
        new ScenarioPanel(
            scenario -> {
              City city = new City(new Random(0));
              ShippedScenario.startIn(city.getStorage(), scenario);
              return city.getMapSource();
            },
            scenario -> {
              chosen.set(scenario);
              dispose();
            },
            this::dispose);
    getContentPane().add(panel);
    panel.makeStartTheDefaultButtonOf(getRootPane());

    pack();
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setLocationRelativeTo(owner);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowOpened(WindowEvent evt) {
            panel.focusList();
          }
        });
  }

  /** Lets the player pick a scenario on top of {@code parent}; empty if they leave. */
  public static Optional<Scenario> choose(Component parent) {
    Window owner =
        parent instanceof Window window ? window : SwingUtilities.getWindowAncestor(parent);
    AtomicReference<Scenario> chosen = new AtomicReference<>();
    new ScenarioDialog(owner, chosen).setVisible(true);
    return Optional.ofNullable(chosen.get());
  }
}
