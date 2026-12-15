package micropolisj.presentation.views.panel;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.google.common.base.Splitter;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import micropolisj.gameplay.setting.Speed;
import micropolisj.subsystem.platform.Spacing;

/**
 * One button for every speed, always in sight. The active one stays pressed in, and its tooltip and
 * accessible name say which speed it is.
 */
public final class SpeedControls extends JPanel {
  private static final long serialVersionUID = 1L;

  // from the pause to the fastest; the enum keeps the order of the city file instead
  private static final List<Speed> SLOWEST_FIRST =
      List.of(
          Speed.PAUSED, Speed.SUPER_SLOW, Speed.SLOW, Speed.NORMAL, Speed.FAST, Speed.SUPER_FAST);

  private final Map<Speed, JToggleButton> buttons = new EnumMap<>(Speed.class);

  public SpeedControls(Consumer<Speed> choose) {
    super(new GridBagLayout());
    getAccessibleContext().setAccessibleName(STRINGS.getString("speed"));
    ButtonGroup group = new ButtonGroup();
    GridBagConstraints place = new GridBagConstraints();
    place.gridy = 0;
    for (Speed speed : SLOWEST_FIRST) {
      JToggleButton button = button(speed);
      button.addActionListener(event -> choose.accept(speed));
      buttons.put(speed, button);
      group.add(button);
      add(button, place);
    }
  }

  /**
   * Presses the button of the speed the game runs at: the chosen one, or the pause while the game
   * waits for the player to come back.
   */
  public void show(Speed chosen, boolean waiting) {
    Speed running = waiting ? Speed.PAUSED : chosen;
    checkNotNull(buttons.get(running)).setSelected(true);
  }

  private static JToggleButton button(Speed speed) {
    JToggleButton button = new JToggleButton(new SpeedIcon(SLOWEST_FIRST.indexOf(speed)));
    button.setActionCommand(speed.name());
    String digit =
        Splitter.on(',')
            .trimResults()
            .splitToList(STRINGS.getString("main.speed." + speed.name() + ".shortcut"))
            .get(0);
    button.setToolTipText(name(speed) + " (" + digit + ")");
    button.getAccessibleContext().setAccessibleName(name(speed));
    button.setPreferredSize(Spacing.size(38, 28));
    button.setMinimumSize(Spacing.size(24, 24));
    return button;
  }

  private static String name(Speed speed) {
    return STRINGS.getString("speed." + speed.name());
  }
}
