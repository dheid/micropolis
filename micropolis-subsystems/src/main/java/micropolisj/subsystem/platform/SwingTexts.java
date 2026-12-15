package micropolisj.subsystem.platform;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import javax.swing.UIManager;

/**
 * The texts of Swing's own dialogs (file chooser, message boxes) in the languages of the game that
 * the JDK does not translate.
 */
public final class SwingTexts {
  static final List<String> KEYS =
      List.of(
          "OptionPane.yesButtonText",
          "OptionPane.noButtonText",
          "OptionPane.okButtonText",
          "OptionPane.cancelButtonText",
          "OptionPane.titleText",
          "OptionPane.inputDialogTitle",
          "OptionPane.messageDialogTitle",
          "FileChooser.openDialogTitleText",
          "FileChooser.saveDialogTitleText",
          "FileChooser.openButtonText",
          "FileChooser.saveButtonText",
          "FileChooser.cancelButtonText",
          "FileChooser.updateButtonText",
          "FileChooser.helpButtonText",
          "FileChooser.directoryOpenButtonText",
          "FileChooser.openButtonToolTipText",
          "FileChooser.saveButtonToolTipText",
          "FileChooser.cancelButtonToolTipText",
          "FileChooser.lookInLabelText",
          "FileChooser.saveInLabelText",
          "FileChooser.fileNameLabelText",
          "FileChooser.folderNameLabelText",
          "FileChooser.filesOfTypeLabelText",
          "FileChooser.upFolderToolTipText",
          "FileChooser.homeFolderToolTipText",
          "FileChooser.newFolderToolTipText",
          "FileChooser.listViewButtonToolTipText",
          "FileChooser.detailsViewButtonToolTipText",
          "FileChooser.upFolderAccessibleName",
          "FileChooser.homeFolderAccessibleName",
          "FileChooser.newFolderAccessibleName",
          "FileChooser.listViewButtonAccessibleName",
          "FileChooser.detailsViewButtonAccessibleName",
          "FileChooser.fileNameHeaderText",
          "FileChooser.fileSizeHeaderText",
          "FileChooser.fileTypeHeaderText",
          "FileChooser.fileDateHeaderText",
          "FileChooser.acceptAllFileFilterText",
          "FileChooser.newFolderErrorText",
          "FileChooser.viewMenuLabelText",
          "FileChooser.listViewActionLabelText",
          "FileChooser.detailsViewActionLabelText",
          "FileChooser.newFolderActionLabelText",
          "FileChooser.refreshActionLabelText");

  private SwingTexts() {}

  /** Installs the texts of a language and removes those of the one before. */
  public static void install(Locale locale) {
    checkNotNull(locale);
    Properties texts = load(locale.getLanguage());
    KEYS.forEach(key -> UIManager.put(key, texts.getProperty(key)));
  }

  static Set<String> translatedKeys(String language) {
    return load(language).stringPropertyNames();
  }

  private static Properties load(String language) {
    Properties texts = new Properties();
    try (InputStream in =
        SwingTexts.class.getResourceAsStream("/strings/SwingStrings_" + language + ".properties")) {
      if (in != null) {
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
          texts.load(reader);
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the Swing texts of " + language, e);
    }
    return texts;
  }
}
