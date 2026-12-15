package micropolisj.presentation.views.prompt;

import static micropolisj.gameplay.persistence.CityFileCodec.EXTENSION;

import java.io.File;
import java.util.Optional;
import java.util.function.ToIntFunction;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import micropolisj.presentation.client.text.GuiStrings;

/** The file chooser for city files. */
public final class CityChooser {

  private CityChooser() {}

  /** Shows the dialog that {@code dialog} opens; empty if the player abandons it. */
  public static Optional<File> choose(ToIntFunction<JFileChooser> dialog) {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(
        new FileNameExtensionFilter(GuiStrings.STRINGS.getString("cty_file"), EXTENSION));
    return dialog.applyAsInt(chooser) == JFileChooser.APPROVE_OPTION
        ? Optional.of(chooser.getSelectedFile())
        : Optional.empty();
  }
}
