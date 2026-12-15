package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.render.OverlayMapView;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class SampleCityPanelTest {
  private final List<SampleCity> opened = new ArrayList<>();
  private final List<String> cancelled = new ArrayList<>();
  private final SampleCityPanel panel =
      CityPanels.sampleCityPanel(
          () -> new City(new Random(1)), opened::add, () -> cancelled.add("cancel"));

  private JList<?> list() {
    return find(panel, JList.class).get(0);
  }

  private JButton button(String key) {
    String label = GuiStrings.STRINGS.getString(key);
    return find(panel, JButton.class).stream()
        .filter(b -> label.equals(b.getText()))
        .findFirst()
        .orElseThrow();
  }

  @Test
  void listsEverySampleCity() {
    assertThat(list().getModel().getSize()).isEqualTo(SampleCity.values().length);
  }

  @Test
  void opensTheSelectedCity() {
    list().setSelectedValue(SampleCity.BLUEBIRD, false);

    button("samples.open").doClick();

    assertThat(opened).containsExactly(SampleCity.BLUEBIRD);
  }

  @Test
  void describesTheSelectedCity() {
    list().setSelectedValue(SampleCity.BRUCE, false);

    assertThat(find(panel, JLabel.class))
        .extracting(JLabel::getText)
        .anyMatch(text -> text.contains(SampleCity.BRUCE.description()));
  }

  @Test
  void previewsTheSelectedCity() {
    OverlayMapView before = find(panel, OverlayMapView.class).get(0);

    list().setSelectedIndex(4);

    assertThat(find(panel, OverlayMapView.class)).singleElement().isNotSameAs(before);
  }

  @Test
  void cancelsWithoutOpening() {
    button("welcome.cancel").doClick();

    assertThat(cancelled).hasSize(1);
  }

  @Test
  void escapeCancels() {
    Object name =
        panel
            .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .get(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));

    panel.getActionMap().get(name).actionPerformed(new ActionEvent(panel, 0, ""));

    assertThat(cancelled).hasSize(1);
  }

  @Test
  void openIsTheDefaultButton() {
    JRootPane rootPane = new JRootPane();

    panel.makeOpenTheDefaultButtonOf(rootPane);

    assertThat(rootPane.getDefaultButton()).isSameAs(button("samples.open"));
  }

  @Test
  void listIsNamedForScreenReaders() {
    assertThat(list().getAccessibleContext().getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString("samples.list"));
  }
}
