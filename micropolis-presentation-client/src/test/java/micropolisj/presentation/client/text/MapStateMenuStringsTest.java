package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Every map overlay needs a menu label, otherwise the menu cannot be built. */
class MapStateMenuStringsTest {

  private static final ResourceBundle STRINGS =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);

  @ParameterizedTest
  @EnumSource(MapState.class)
  void everyMapStateHasAMenuLabel(MapState state) {
    boolean labelled =
        STRINGS.containsKey("menu.zones." + state.name())
            || STRINGS.containsKey("menu.overlays." + state.name());

    assertThat(labelled).as("menu label for %s", state).isTrue();
  }

  @Test
  void mapStateListsAllFourteenOverlays() {
    assertThat(MapState.values()).hasSize(14);
  }
}
