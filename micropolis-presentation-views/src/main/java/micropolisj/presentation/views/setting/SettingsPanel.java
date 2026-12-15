package micropolisj.presentation.views.setting;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.KeyStroke;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.WheelMode;
import micropolisj.presentation.client.settingspanel.SettingsChoices;
import micropolisj.presentation.client.settingspanel.SettingsModel;
import micropolisj.subsystem.platform.Spacing;

/**
 * The form of the settings dialog. Nothing is changed until the player confirms with Save. Free of
 * window code, so it can be tested without a display; {@link SettingsDialog} hosts it.
 */
final class SettingsPanel extends JPanel {
  private final JCheckBox sound = button(new JCheckBox(), "settings.sound");
  private final JCheckBox smooth = button(new JCheckBox(), "settings.smooth_scaling");
  private final JCheckBox reducedMotion = button(new JCheckBox(), "settings.reduce_motion");
  private final JCheckBox autosave = button(new JCheckBox(), "settings.autosave");
  private final JCheckBox pauseInBackground =
      button(new JCheckBox(), "settings.pause_in_background");
  private final JCheckBox resume = button(new JCheckBox(), "settings.resume_last_city");
  private final JCheckBox praise = button(new JCheckBox(), "settings.praise");
  private final JCheckBox explanations = button(new JCheckBox(), "settings.explanations");
  private final JCheckBox undo = button(new JCheckBox(), "settings.undo");
  private final List<JRadioButton> levels = new ArrayList<>();
  private final JComboBox<String> language = new JComboBox<>();
  private final JComboBox<Integer> zoom = new JComboBox<>();
  private final JComboBox<Integer> uiScale = new JComboBox<>();
  private final JComboBox<InterfaceTheme> theme = new JComboBox<>();
  private final JComboBox<WheelMode> wheel = new JComboBox<>();

  /** The dialog's default button. */
  @Getter(AccessLevel.PACKAGE)
  private final JButton saveButton = button(new JButton(), "settings.save");

  private final SettingsModel model;
  private final JPanel form = new JPanel(new GridBagLayout());
  private int rows;

  SettingsPanel(GameOptions current, Consumer<GameOptions> onSave, Runnable onCancel) {
    super(new BorderLayout());
    model = new SettingsModel(current);
    addFields();
    add(form, BorderLayout.CENTER);

    JPanel buttons = new JPanel();
    JButton reset = button(new JButton(), "settings.reset");
    reset.addActionListener(evt -> {
      model.reset();
      showOptions();
    });
    buttons.add(reset);
    JButton cancel = button(new JButton(), "settings.cancel");
    cancel.addActionListener(evt -> onCancel.run());
    buttons.add(cancel);
    saveButton.addActionListener(evt -> {
      onSave.accept(shownOptions());
      onCancel.run();
    });
    buttons.add(saveButton);
    add(buttons, BorderLayout.PAGE_END);

    showOptions();
  }

  private void addFields() {
    form.setBorder(Spacing.border(8, 16, 8, 16));
    // few lines and a narrow border, so that the panel fits a small screen: the rows are filled so
    // that none is wider than the pair of autosave and undo was (SettingsPanelSizeTest)
    addCheckBoxes(autosave, smooth);
    addCheckBoxes(pauseInBackground, explanations);
    addCheckBoxes(sound, reducedMotion, undo);
    addCheckBoxes(resume, praise);

    JPanel levelBox = new JPanel();
    ButtonGroup group = new ButtonGroup();
    for (int level : SettingsChoices.DIFFICULTIES) {
      JRadioButton radio = difficultyButton(level);
      group.add(radio);
      levelBox.add(radio);
      levels.add(radio);
    }
    addRow("settings.difficulty", levelBox, levels.get(0));

    SettingsChoices.THEMES.forEach(theme::addItem);
    theme.setRenderer(new NamedRenderer<>(SettingsChoices::themeName));
    addRow("settings.theme", theme, theme);

    SettingsChoices.WHEEL_MODES.forEach(wheel::addItem);
    wheel.setRenderer(new NamedRenderer<>(SettingsChoices::wheelName));
    addRow("settings.wheel", wheel, wheel);

    SettingsChoices.LANGUAGES.forEach(language::addItem);
    language.setRenderer(new NamedRenderer<>(SettingsChoices::languageName));
    addRow("settings.language", language, language);

    SettingsChoices.ZOOM_LEVELS.forEach(zoom::addItem);
    addRow("settings.zoom", zoom, zoom);

    SettingsChoices.UI_SCALES.forEach(uiScale::addItem);
    Locale formatLocale = Locale.getDefault(Locale.Category.FORMAT);
    uiScale.setRenderer(
        new NamedRenderer<Integer>(percent -> SettingsChoices.uiScaleName(percent, formatLocale)));
    uiScale.setEnabled(uiScale.getItemCount() > 1);
    addRow("settings.ui_scale", uiScale, uiScale);
  }

  private static JRadioButton difficultyButton(int level) {
    JRadioButton radio = new JRadioButton(SettingsChoices.difficultyName(level));
    radio.setMnemonic(mnemonic("menu.difficulty." + level));
    return radio;
  }

  private void addField(Component field) {
    form.add(field, constraints(1, rows));
    rows++;
  }

  /** Check boxes name themselves, so they may use the column of the labels too. */
  private void addCheckBoxes(JCheckBox... boxes) {
    JPanel line = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
    for (JCheckBox box : boxes) {
      box.setBorder(Spacing.border(2, 0, 2, 16));
      line.add(box);
    }
    GridBagConstraints c = constraints(0, rows);
    rows++;
    c.gridwidth = 2;
    form.add(line, c);
  }

  private void addRow(String key, Component field, Component focusTarget) {
    JLabel label = new JLabel(STRINGS.getString(key));
    label.setDisplayedMnemonic(mnemonic(key));
    label.setLabelFor(focusTarget);
    form.add(label, constraints(0, rows));
    addField(field);
  }

  private static GridBagConstraints constraints(int column, int row) {
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = column;
    c.gridy = row;
    c.insets = Spacing.insets(4, 4, 4, 4);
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

  private void showOptions() {
    GameOptions options = model.getOptions();
    sound.setSelected(options.sound());
    smooth.setSelected(model.isSmoothScaling());
    reducedMotion.setSelected(options.reducedMotion());
    autosave.setSelected(options.autosave());
    pauseInBackground.setSelected(options.pauseInBackground());
    resume.setSelected(options.resumeLastCity());
    praise.setSelected(options.praise());
    explanations.setSelected(options.explanations());
    undo.setSelected(options.undo());
    levels.get(options.difficulty() - GameLevel.MIN_LEVEL).setSelected(true);
    language.setSelectedItem(options.language());
    zoom.setSelectedItem(options.zoom());
    uiScale.setSelectedItem(options.uiScale());
    theme.setSelectedItem(options.theme());
    wheel.setSelectedItem(options.wheel());
  }

  private GameOptions shownOptions() {
    model.setSound(sound.isSelected());
    model.setSmoothScaling(smooth.isSelected());
    model.setReducedMotion(reducedMotion.isSelected());
    model.setAutosave(autosave.isSelected());
    model.setPauseInBackground(pauseInBackground.isSelected());
    model.setResumeLastCity(resume.isSelected());
    model.setPraise(praise.isSelected());
    model.setExplanations(explanations.isSelected());
    model.setUndo(undo.isSelected());
    for (int i = 0; i < levels.size(); i++) {
      if (levels.get(i).isSelected()) {
        model.setDifficulty(GameLevel.MIN_LEVEL + i);
      }
    }
    model.setLanguage((String) language.getSelectedItem());
    model.setZoom((Integer) zoom.getSelectedItem());
    model.setUiScale((Integer) uiScale.getSelectedItem());
    model.setTheme((InterfaceTheme) theme.getSelectedItem());
    model.setWheel((WheelMode) wheel.getSelectedItem());
    return model.getOptions();
  }
}
