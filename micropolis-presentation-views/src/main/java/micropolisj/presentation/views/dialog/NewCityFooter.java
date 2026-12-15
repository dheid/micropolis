package micropolisj.presentation.views.dialog;

import java.text.MessageFormat;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JRootPane;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;
import org.jspecify.annotations.Nullable;

/**
 * The buttons at the bottom of the "new city" window and which of them is the default. Quit stays
 * on the far side, cancel is the last button.
 */
public final class NewCityFooter {
  private static final int SPACING = 8;

  /** Keeps the quit button visibly apart from the buttons that go on. */
  private static final int QUIT_GAP = 6 * SPACING;

  @Getter(AccessLevel.PACKAGE)
  private final Box bar = new Box(BoxLayout.LINE_AXIS);

  private final JButton playButton;
  private @Nullable JButton continueButton;
  private Consumer<JButton> defaultButtonTarget = button -> {};

  NewCityFooter(
      boolean showCancelOption,
      JButton playButton,
      Runnable onLoad,
      Runnable onSamples,
      Runnable onScenarios,
      Runnable onLeave) {
    this.playButton = playButton;

    JButton loadButton = new JButton(GuiStrings.STRINGS.getString("welcome.load_city"));
    loadButton.addActionListener(evt -> onLoad.run());
    JButton samplesButton = new JButton(GuiStrings.STRINGS.getString("welcome.samples"));
    samplesButton.addActionListener(evt -> onSamples.run());
    JButton scenariosButton = new JButton(GuiStrings.STRINGS.getString("welcome.scenarios"));
    scenariosButton.addActionListener(evt -> onScenarios.run());
    JButton leaveButton =
        new JButton(
            GuiStrings.STRINGS.getString(showCancelOption ? "welcome.cancel" : "welcome.quit"));
    leaveButton.addActionListener(evt -> onLeave.run());

    bar.setBorder(Spacing.border(SPACING, 2 * SPACING, SPACING, 2 * SPACING));
    if (!showCancelOption) {
      leaveButton.setContentAreaFilled(false);
      bar.add(leaveButton);
      bar.add(Box.createHorizontalStrut(Spacing.length(QUIT_GAP)));
    }
    bar.add(Box.createHorizontalGlue());
    bar.add(playButton);
    bar.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    bar.add(loadButton);
    bar.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    bar.add(samplesButton);
    bar.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    bar.add(scenariosButton);
    if (showCancelOption) {
      bar.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
      bar.add(leaveButton);
    }
  }

  /**
   * Offers to continue the city played last, which then is the default choice.
   *
   * @param onContinue opens it and answers whether that worked; if not, the offer is withdrawn
   */
  public void offerContinue(String cityName, BooleanSupplier onContinue) {
    JButton button =
        new JButton(
            MessageFormat.format(GuiStrings.STRINGS.getString("welcome.continue"), cityName));
    button.addActionListener(evt -> {
      if (!onContinue.getAsBoolean()) {
        withdrawContinue();
      }
    });
    continueButton = button;
    int beforePlay = bar.getComponentZOrder(playButton);
    bar.add(button, beforePlay);
    bar.add(Box.createHorizontalStrut(Spacing.length(SPACING)), beforePlay + 1);
  }

  private void withdrawContinue() {
    int position = bar.getComponentZOrder(continueButton);
    bar.remove(position + 1);
    bar.remove(position);
    continueButton = null;
    defaultButtonTarget.accept(defaultButton());
    focusDefaultButton();
    bar.revalidate();
    bar.repaint();
  }

  /** Makes continuing, or else Play, the default button, so that Enter starts the game. */
  public void makeDefaultButtonOf(JRootPane rootPane) {
    defaultButtonTarget = rootPane::setDefaultButton;
    defaultButtonTarget.accept(defaultButton());
  }

  /** Moves the keyboard focus to the default button, so that the first key press acts on it. */
  public void focusDefaultButton() {
    defaultButton().requestFocusInWindow();
  }

  private JButton defaultButton() {
    return continueButton == null ? playButton : continueButton;
  }
}
