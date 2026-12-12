package micropolisj.gui;

import static micropolisj.gui.CityFileNames.EXTENSION;

import java.io.File;
import java.util.Optional;
import java.util.function.ToIntFunction;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** The file chooser for city files. */
final class CityChooser {

  private CityChooser() {}

  /** Shows the dialog that {@code dialog} opens; empty if the player abandons it. */
  static Optional<File> choose(ToIntFunction<JFileChooser> dialog) {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(
        new FileNameExtensionFilter(GuiStrings.STRINGS.getString("cty_file"), EXTENSION));
    return dialog.applyAsInt(chooser) == JFileChooser.APPROVE_OPTION
        ? Optional.of(chooser.getSelectedFile())
        : Optional.empty();
  }
}
