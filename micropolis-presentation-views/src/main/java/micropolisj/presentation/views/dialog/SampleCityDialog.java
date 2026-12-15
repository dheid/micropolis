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
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import org.jspecify.annotations.Nullable;

/** Window around the {@link SampleCityPanel}. */
public final class SampleCityDialog extends JDialog {
  private static final long serialVersionUID = 1L;

  private SampleCityDialog(@Nullable Window owner, AtomicReference<SampleCity> chosen) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("samples.caption"));
    setModal(true);

    // the previews are only looked at, so chance does not matter to them
    SampleCityPanel panel =
        new SampleCityPanel(
            sample -> {
              City city = new City(new Random(0));
              sample.loadInto(city.getStorage());
              return city.getMapSource();
            },
            city -> {
              chosen.set(city);
              dispose();
            },
            this::dispose);
    getContentPane().add(panel);
    panel.makeOpenTheDefaultButtonOf(getRootPane());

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

  /** Lets the player pick a sample city on top of {@code parent}; empty if they leave. */
  public static Optional<SampleCity> choose(Component parent) {
    Window owner =
        parent instanceof Window window ? window : SwingUtilities.getWindowAncestor(parent);
    AtomicReference<SampleCity> chosen = new AtomicReference<>();
    new SampleCityDialog(owner, chosen).setVisible(true);
    return Optional.ofNullable(chosen.get());
  }
}
