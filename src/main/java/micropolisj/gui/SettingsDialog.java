package micropolisj.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import micropolisj.engine.GameLevel;

/**
 * Dialog for editing the persistent {@link UserSettings}.
 *
 * <p>Changes only take effect when the user confirms with OK; cancelling discards them. The
 * language setting is applied on the next restart because the resource bundles are loaded when the
 * main window class is initialized.
 */
public class SettingsDialog extends JDialog {
  private static final String[] LANGUAGE_TAGS = {"en", "de", "fr", "sv"};
  private static final String[] LANGUAGE_NAMES = {"English", "German", "French", "Swedish"};
  private static final int[] ZOOM_VALUES = {8, 16, 32};

  private final UserSettings settings;
  private JCheckBox soundCheck;
  private final JRadioButton[] difficultyBtns =
      new JRadioButton[GameLevel.MAX_LEVEL - GameLevel.MIN_LEVEL + 1];
  private JComboBox<String> languageCombo;
  private JComboBox<Integer> zoomCombo;
  private JList<String> recentList;

  public SettingsDialog(MainWindow owner, UserSettings settings) {
    super(owner);
    this.settings = settings;

    setTitle(MainWindow.strings.getString("settings.title"));
    setModal(true);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    JPanel form = new JPanel(new GridBagLayout());
    form.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(6, 6, 6, 6);
    c.anchor = GridBagConstraints.LINE_START;

    c.gridx = 0;
    c.gridy = 0;
    form.add(new JLabel(MainWindow.strings.getString("settings.sound")), c);
    c.gridx = 1;
    soundCheck = new JCheckBox();
    form.add(soundCheck, c);
    c.gridx = 0;

    c.gridy = 1;
    form.add(new JLabel(MainWindow.strings.getString("settings.difficulty")), c);
    c.gridx = 1;
    JPanel levelPanel = new JPanel();
    ButtonGroup group = new ButtonGroup();
    for (int lev = GameLevel.MIN_LEVEL; lev <= GameLevel.MAX_LEVEL; lev++) {
      int x = lev;
      JRadioButton btn = new JRadioButton(MainWindow.strings.getString("menu.difficulty." + lev));
      btn.setActionCommand(Integer.toString(x));
      group.add(btn);
      levelPanel.add(btn);
      difficultyBtns[lev] = btn;
    }
    form.add(levelPanel, c);
    c.gridx = 0;

    c.gridy = 2;
    form.add(new JLabel(MainWindow.strings.getString("settings.language")), c);
    c.gridx = 1;
    languageCombo = new JComboBox<>(LANGUAGE_NAMES);
    form.add(languageCombo, c);
    c.gridx = 0;

    c.gridy = 3;
    form.add(new JLabel(MainWindow.strings.getString("settings.zoom")), c);
    c.gridx = 1;
    zoomCombo = new JComboBox<>();
    for (int z : ZOOM_VALUES) {
      zoomCombo.addItem(z);
    }
    form.add(zoomCombo, c);
    c.gridx = 0;

    c.gridy = 4;
    c.gridwidth = 2;
    form.add(new JLabel(MainWindow.strings.getString("settings.recent_cities")), c);
    c.gridwidth = 1;
    c.gridy = 5;
    c.gridwidth = 2;
    recentList = new JList<>();
    recentList.setVisibleRowCount(5);
    JScrollPane scroll = new JScrollPane(recentList);
    scroll.setPreferredSize(new Dimension(300, 100));
    form.add(scroll, c);
    c.gridwidth = 1;

    JPanel buttonPane = new JPanel();
    JButton resetBtn = new JButton(MainWindow.strings.getString("settings.reset"));
    resetBtn.addActionListener(evt -> onResetClicked());
    buttonPane.add(resetBtn);
    buttonPane.add(Box.createHorizontalGlue());
    JButton cancelBtn = new JButton(MainWindow.strings.getString("settings.cancel"));
    cancelBtn.addActionListener(evt -> dispose());
    buttonPane.add(cancelBtn);
    JButton okBtn = new JButton(MainWindow.strings.getString("settings.ok"));
    okBtn.addActionListener(evt -> onOkClicked());
    buttonPane.add(okBtn);
    getRootPane().setDefaultButton(okBtn);

    getContentPane().add(form, BorderLayout.CENTER);
    getContentPane().add(buttonPane, BorderLayout.PAGE_END);

    pack();
    setLocationRelativeTo(owner);

    loadSettings();
  }

  private void loadSettings() {
    soundCheck.setSelected(settings.isSound());
    for (int lev = GameLevel.MIN_LEVEL; lev <= GameLevel.MAX_LEVEL; lev++) {
      difficultyBtns[lev].setSelected(settings.getDifficulty() == lev);
    }
    int langIndex = indexOf(LANGUAGE_TAGS, settings.getLanguage());
    languageCombo.setSelectedIndex(langIndex >= 0 ? langIndex : 0);
    for (int i = 0; i < ZOOM_VALUES.length; i++) {
      if (ZOOM_VALUES[i] == settings.getZoom()) {
        zoomCombo.setSelectedIndex(i);
        break;
      }
    }
    recentList.setListData(settings.getRecentCities().toArray(new String[0]));
  }

  private void onResetClicked() {
    settings.resetToDefaults();
    loadSettings();
  }

  private void onOkClicked() {
    settings.setSound(soundCheck.isSelected());
    for (int lev = GameLevel.MIN_LEVEL; lev <= GameLevel.MAX_LEVEL; lev++) {
      if (difficultyBtns[lev].isSelected()) {
        settings.setDifficulty(lev);
        break;
      }
    }
    settings.setLanguage(LANGUAGE_TAGS[languageCombo.getSelectedIndex()]);
    settings.setZoom(ZOOM_VALUES[zoomCombo.getSelectedIndex()]);
    settings.store();
    dispose();
  }

  private static int indexOf(String[] array, String value) {
    for (int i = 0; i < array.length; i++) {
      if (array[i].equals(value)) {
        return i;
      }
    }
    return -1;
  }
}
