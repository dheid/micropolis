package micropolisj.gui.setting;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.KeyStroke;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.setting.GameLevel;
import micropolisj.gui.platform.UiScale;
import micropolisj.gui.render.InterpolationMode;
import micropolisj.gui.render.ZoomLevels;

/**
 * The form of the settings dialog. Nothing is changed until the player confirms with OK. Free of
 * window code, so it can be tested without a display; {@link SettingsDialog} hosts it.
 */
final class SettingsPanel extends JPanel {
  private static final String[] LANGUAGES = {"", "en", "de", "fr", "sv"};

  private final JCheckBox sound = button(new JCheckBox(), "settings.sound");
  private final JCheckBox smooth = button(new JCheckBox(), "settings.smooth_scaling");
  private final JCheckBox reducedMotion = button(new JCheckBox(), "settings.reduce_motion");
  private final JCheckBox autosave = button(new JCheckBox(), "settings.autosave");
  private final List<JRadioButton> levels = new ArrayList<>();
  private final JComboBox<String> language = new JComboBox<>(LANGUAGES);
  private final JComboBox<Integer> zoom = new JComboBox<>();
  private final JComboBox<Integer> uiScale = new JComboBox<>();

  /** The dialog's default button. */
  @Getter(AccessLevel.PACKAGE)
  private final JButton okButton = button(new JButton(), "settings.ok");

  private final JPanel form = new JPanel(new GridBagLayout());
  private int rows;

  SettingsPanel(GameOptions current, Consumer<GameOptions> onOk, Runnable onCancel) {
    super(new BorderLayout());
    addFields();
    add(form, BorderLayout.CENTER);

    JPanel buttons = new JPanel();
    JButton reset = button(new JButton(), "settings.reset");
    reset.addActionListener(evt -> show(GameOptions.defaults()));
    buttons.add(reset);
    JButton cancel = button(new JButton(), "settings.cancel");
    cancel.addActionListener(evt -> onCancel.run());
    buttons.add(cancel);
    okButton.addActionListener(evt -> {
      onOk.accept(shownOptions());
      onCancel.run();
    });
    buttons.add(okButton);
    add(buttons, BorderLayout.PAGE_END);

    show(current);
  }

  private void addFields() {
    form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    addRow(sound);
    addRow(smooth);
    addRow(reducedMotion);
    addRow(autosave);

    JPanel levelBox = new JPanel();
    ButtonGroup group = new ButtonGroup();
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      JRadioButton radio = new JRadioButton(STRINGS.getString("menu.difficulty." + level));
      radio.setMnemonic(mnemonic("menu.difficulty." + level));
      group.add(radio);
      levelBox.add(radio);
      levels.add(radio);
    }
    addRow("settings.difficulty", levelBox, levels.get(0));

    language.setRenderer(new LanguageRenderer());
    addRow("settings.language", language, language);

    for (int size : ZoomLevels.all()) {
      zoom.addItem(size);
    }
    addRow("settings.zoom", zoom, zoom);

    for (int percent : UiScale.choices(System.getProperty("os.name"))) {
      uiScale.addItem(percent);
    }
    uiScale.setRenderer(new UiScaleRenderer());
    uiScale.setEnabled(uiScale.getItemCount() > 1);
    addRow("settings.ui_scale", uiScale, uiScale);
  }

  private void addRow(Component field) {
    form.add(field, constraints(1, rows++));
  }

  private void addRow(String key, Component field, Component focusTarget) {
    JLabel label = new JLabel(STRINGS.getString(key));
    label.setDisplayedMnemonic(mnemonic(key));
    label.setLabelFor(focusTarget);
    form.add(label, constraints(0, rows));
    addRow(field);
  }

  private static GridBagConstraints constraints(int column, int row) {
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = column;
    c.gridy = row;
    c.insets = new Insets(6, 6, 6, 6);
    c.anchor = GridBagConstraints.LINE_START;
    return c;
  }

  private static <T extends AbstractButton> T button(T button, String key) {
    button.setText(STRINGS.getString(key));
    button.setMnemonic(mnemonic(key));
    return button;
  }

  private static int mnemonic(String key) {
    return KeyStroke.getKeyStroke(STRINGS.getString(key + ".key")).getKeyCode();
  }

  private void show(GameOptions options) {
    sound.setSelected(options.sound());
    smooth.setSelected(options.interpolation() == InterpolationMode.BILINEAR);
    reducedMotion.setSelected(options.reducedMotion());
    autosave.setSelected(options.autosave());
    levels.get(options.difficulty() - GameLevel.MIN_LEVEL).setSelected(true);
    language.setSelectedItem(options.language());
    zoom.setSelectedItem(options.zoom());
    uiScale.setSelectedItem(options.uiScale());
  }

  private GameOptions shownOptions() {
    int level = GameLevel.MIN_LEVEL;
    for (int i = 0; i < levels.size(); i++) {
      if (levels.get(i).isSelected()) {
        level += i;
      }
    }
    return new GameOptions(
        sound.isSelected(),
        level,
        (String) language.getSelectedItem(),
        (Integer) zoom.getSelectedItem(),
        smooth.isSelected() ? InterpolationMode.BILINEAR : InterpolationMode.NEAREST_NEIGHBOR,
        reducedMotion.isSelected(),
        (Integer) uiScale.getSelectedItem(),
        autosave.isSelected());
  }

  private static final class UiScaleRenderer extends DefaultListCellRenderer {
    private static final long serialVersionUID = 1L;

    @Override
    public Component getListCellRendererComponent(
        JList<?> list, Object value, int index, boolean selected, boolean focused) {
      int percent = (Integer) value;
      String name =
          percent == UiScale.AUTOMATIC
              ? STRINGS.getString("settings.ui_scale.automatic")
              : NumberFormat.getPercentInstance().format(percent / 100.0);
      return super.getListCellRendererComponent(list, name, index, selected, focused);
    }
  }

  /** Shows each language by its own name. */
  private static final class LanguageRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(
        JList<?> list, Object value, int index, boolean selected, boolean focused) {
      String code = (String) value;
      String name =
          code.isEmpty()
              ? STRINGS.getString("settings.language.system")
              : Locale.of(code).getDisplayLanguage(Locale.of(code));
      return super.getListCellRendererComponent(list, name, index, selected, focused);
    }
  }
}
