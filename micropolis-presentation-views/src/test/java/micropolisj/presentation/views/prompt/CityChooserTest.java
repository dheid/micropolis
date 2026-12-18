package micropolisj.presentation.views.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import javax.swing.JFileChooser;
import org.junit.jupiter.api.Test;

class CityChooserTest {

  @Test
  void answersTheFileTheDialogApproved() {
    File city = new File("Berlin.cty");

    assertThat(
            CityChooser.choose(chooser -> {
              chooser.setSelectedFile(city);
              return JFileChooser.APPROVE_OPTION;
            }))
        .contains(city);
  }

  @Test
  void answersNothingWhenThePlayerCancels() {
    assertThat(CityChooser.choose(chooser -> JFileChooser.CANCEL_OPTION)).isEmpty();
  }

  @Test
  void offersOnlyCityFilesFirst() {
    assertThat(
            CityChooser.choose(chooser -> {
              assertThat(chooser.getFileFilter().accept(new File("Rome.cty"))).isTrue();
              return JFileChooser.CANCEL_OPTION;
            }))
        .isEmpty();
  }
}
