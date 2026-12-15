package micropolisj.subsystem.platform;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.subsystem.platform.ColorPair.graphic;
import static micropolisj.subsystem.platform.ColorPair.text;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import micropolisj.foundation.setting.InterfaceTheme;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/** Every theme can be read: WCAG contrast of all color pairs. */
class ThemeContrastTest {
  private static final double HIGH_CONTRAST_MINIMUM = 7;
  private static final String DEFAULT_TEXT = "Button.default.foreground";
  private static final String PANEL = "Panel.background";
  private static final String GRAPH = "Micropolis.graph.background";
  private static final String HEADER_TEXT = "Micropolis.notification.foreground";

  private static final List<ColorPair> PAIRS =
      List.of(
          text("Label.foreground", PANEL),
          text("Button.foreground", "Button.background"),
          text(DEFAULT_TEXT, "Button.default.background"),
          text(DEFAULT_TEXT, "Button.default.hoverBackground"),
          text("ToggleButton.foreground", "ToggleButton.background"),
          text("ToggleButton.selectedForeground", "ToggleButton.selectedBackground"),
          text("CheckBox.foreground", PANEL),
          text("RadioButton.foreground", PANEL),
          text("TextField.foreground", "TextField.background"),
          text("TextPane.foreground", "TextPane.background"),
          text("ComboBox.foreground", "ComboBox.background"),
          text("List.foreground", "List.background"),
          text("List.selectionForeground", "List.selectionBackground"),
          text("Menu.foreground", "MenuBar.background"),
          text("MenuItem.foreground", "PopupMenu.background"),
          text("MenuItem.acceleratorForeground", "PopupMenu.background"),
          text("MenuItem.selectionForeground", "MenuItem.selectionBackground"),
          text("ToolTip.foreground", "ToolTip.background"),
          text(DEFAULT_TEXT, "Button.default.pressedBackground"),
          text(DEFAULT_TEXT, "Button.default.focusedBackground"),
          graphic("Button.default.focusedBorderColor", PANEL),
          graphic("Label.disabledForeground", PANEL),
          graphic("Component.focusColor", PANEL),
          graphic("Component.focusedBorderColor", PANEL),
          graphic("CheckBox.icon.checkmarkColor", "CheckBox.icon.background"),
          text("Micropolis.budgetHeader.foreground", PANEL),
          text("Micropolis.graph.foreground", GRAPH),
          graphic("Micropolis.graph.axis", GRAPH),
          graphic("Micropolis.graph.RESPOP", GRAPH),
          graphic("Micropolis.graph.COMPOP", GRAPH),
          graphic("Micropolis.graph.INDPOP", GRAPH),
          graphic("Micropolis.graph.MONEY", GRAPH),
          graphic("Micropolis.graph.CRIME", GRAPH),
          graphic("Micropolis.graph.POLLUTION", GRAPH),
          text(HEADER_TEXT, "Micropolis.notification.query.background"),
          text(HEADER_TEXT, "Micropolis.notification.alert.background"),
          text(HEADER_TEXT, "Micropolis.notification.milestone.background"),
          graphic("Micropolis.demand.outline", "Micropolis.demand.background"));

  /**
   * Theme colors that need no pair of their own: borders that only decorate a button or field which
   * its label and fill show, and the demand bars, which keep the zone colors of the classic game
   * and are told apart by their outline and letters.
   */
  private static final Set<String> EXEMPT =
      Set.of(
          "Button.borderColor",
          "Button.default.borderColor",
          "Component.borderColor",
          "Micropolis.demand.residential",
          "Micropolis.demand.commercial",
          "Micropolis.demand.industrial");

  private static Set<String> colorKeys(InterfaceTheme theme) throws IOException {
    Class<?> look = ThemeLooks.create(theme).getClass();
    Properties properties = new Properties();
    try (InputStream in = look.getResourceAsStream(look.getSimpleName() + ".properties")) {
      properties.load(checkNotNull(in, "%s has no properties", look));
    }
    return properties.stringPropertyNames().stream()
        .filter(key -> !key.startsWith("@") && properties.getProperty(key).startsWith("#"))
        .collect(Collectors.toSet());
  }

  private static Set<String> coveredKeys() {
    return Stream.concat(
            EXEMPT.stream(),
            PAIRS.stream().flatMap(pair -> Stream.of(pair.foreground(), pair.background())))
        .collect(Collectors.toSet());
  }

  private static Color color(Map<Object, Object> theme, String key) {
    return (Color) checkNotNull(theme.get(key), "the theme has no color %s", key);
  }

  static Stream<Arguments> themesAndPairs() {
    return Arrays.stream(InterfaceTheme.values())
        .flatMap(theme -> PAIRS.stream().map(pair -> Arguments.of(theme, pair)));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("themesAndPairs")
  void colorsStandOutFromEachOther(InterfaceTheme theme, ColorPair pair) {
    Map<Object, Object> colors = ThemeLooks.create(theme).getDefaults();
    double minimum = theme == InterfaceTheme.HIGH_CONTRAST ? HIGH_CONTRAST_MINIMUM : pair.minimum();

    assertThat(Contrast.ratio(color(colors, pair.foreground()), color(colors, pair.background())))
        .isGreaterThanOrEqualTo(minimum);
  }

  @ParameterizedTest
  @EnumSource(InterfaceTheme.class)
  void everyColorOfAThemeIsChecked(InterfaceTheme theme) throws IOException {
    assertThat(colorKeys(theme)).isSubsetOf(coveredKeys());
  }
}
