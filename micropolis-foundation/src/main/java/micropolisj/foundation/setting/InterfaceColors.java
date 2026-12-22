package micropolisj.foundation.setting;

import static java.util.Map.entry;

import java.util.Map;

/**
 * The colors of the interface around the map, defined once for every front end. The keys are the
 * names of the Swing look (FlatLaf) and double as the names of the colors in any other toolkit; the
 * values are opaque colors as {@code 0xRRGGBB}. Keys that only the look needs, such as sizes, stay
 * with the look. The surface roles are the window chrome ({@code Micropolis.chrome.background}),
 * the panels and dialogs ({@code @background}), cards and tables ({@code
 * Micropolis.card.background}), the dividers ({@code Micropolis.divider}), the text
 * ({@code @foreground}) and muted text ({@code Micropolis.muted.foreground}).
 */
public final class InterfaceColors {
  private static final Map<String, Integer> LIGHT =
      Map.ofEntries(
          entry("@background", 0xf2f4f5),
          entry("@foreground", 0x1d2328),
          entry("Micropolis.chrome.background", 0xe9ecee),
          entry("Micropolis.card.background", 0xffffff),
          entry("Micropolis.divider", 0xd5d9dd),
          entry("Micropolis.muted.foreground", 0x5b6670),
          entry("@accentColor", 0x55595e),
          entry("Component.focusColor", 0x00695c),
          entry("Component.focusedBorderColor", 0x00695c),
          entry("Button.default.background", 0x00695c),
          entry("Button.default.foreground", 0xffffff),
          entry("Button.default.hoverBackground", 0x005b50),
          entry("Button.default.pressedBackground", 0x004d43),
          entry("Button.default.focusedBackground", 0x00695c),
          entry("Button.default.borderColor", 0x00695c),
          entry("Button.default.focusedBorderColor", 0x003d35),
          entry("Label.disabledForeground", 0x737373),
          entry("Micropolis.budgetHeader.foreground", 0x5b3a8e),
          entry("Micropolis.graph.background", 0xffffff),
          entry("Micropolis.graph.foreground", 0x000000),
          entry("Micropolis.graph.axis", 0x000000),
          entry("Micropolis.graph.RESPOP", 0x007d00),
          entry("Micropolis.graph.COMPOP", 0x0000e6),
          entry("Micropolis.graph.INDPOP", 0x8a6d00),
          entry("Micropolis.graph.MONEY", 0x00757a),
          entry("Micropolis.graph.CRIME", 0x7f0000),
          entry("Micropolis.graph.POLLUTION", 0x7a5c2e),
          entry("Micropolis.graph.TRAFFIC", 0x8e2f8e),
          entry("Micropolis.graph.POWER", 0xb34700),
          entry("Micropolis.notification.foreground", 0xffffff),
          entry("Micropolis.notification.info.background", 0x55595e),
          entry("Micropolis.notification.alert.background", 0x8a5a00),
          entry("Micropolis.notification.disaster.background", 0xb00020),
          entry("Micropolis.notification.milestone.background", 0x00695c),
          entry("Micropolis.demand.residential", 0x2e9d4f),
          entry("Micropolis.demand.commercial", 0x2f6fd0),
          entry("Micropolis.demand.industrial", 0xc8962a));
  private static final Map<String, Integer> DARK =
      Map.ofEntries(
          entry("@background", 0x313438),
          entry("@foreground", 0xe3e5e8),
          entry("Micropolis.chrome.background", 0x2b2d30),
          entry("Micropolis.card.background", 0x3c3f43),
          entry("Micropolis.divider", 0x4a4e53),
          entry("Micropolis.muted.foreground", 0xa9b0b7),
          entry("@accentColor", 0x5c6066),
          entry("Component.focusColor", 0x4db6ac),
          entry("Component.focusedBorderColor", 0x4db6ac),
          entry("Button.default.background", 0x4db6ac),
          entry("Button.default.foreground", 0x000000),
          entry("Button.default.hoverBackground", 0x66c2b9),
          entry("Button.default.pressedBackground", 0x80cbc4),
          entry("Button.default.focusedBackground", 0x4db6ac),
          entry("Button.default.borderColor", 0x4db6ac),
          entry("Button.default.focusedBorderColor", 0xffffff),
          entry("ToggleButton.selectedBackground", 0x3a3d41),
          entry("Micropolis.budgetHeader.foreground", 0xc9b3ee),
          entry("Micropolis.graph.background", 0x1e1e1e),
          entry("Micropolis.graph.foreground", 0xe0e0e0),
          entry("Micropolis.graph.axis", 0xc0c0c0),
          entry("Micropolis.graph.RESPOP", 0x4cd964),
          entry("Micropolis.graph.COMPOP", 0x6ea8ff),
          entry("Micropolis.graph.INDPOP", 0xffe14d),
          entry("Micropolis.graph.MONEY", 0x4dd0e1),
          entry("Micropolis.graph.CRIME", 0xff6b6b),
          entry("Micropolis.graph.POLLUTION", 0xc8a878),
          entry("Micropolis.graph.TRAFFIC", 0xe07cff),
          entry("Micropolis.graph.POWER", 0xff9a3c),
          entry("Micropolis.notification.foreground", 0x000000),
          entry("Micropolis.notification.info.background", 0xa9b0b7),
          entry("Micropolis.notification.alert.background", 0xe0b060),
          entry("Micropolis.notification.disaster.background", 0xff8a80),
          entry("Micropolis.notification.milestone.background", 0x66c2b9),
          entry("Micropolis.demand.residential", 0x6fd08f),
          entry("Micropolis.demand.commercial", 0x8ab4f8),
          entry("Micropolis.demand.industrial", 0xc8962a));
  private static final Map<String, Integer> HIGH_CONTRAST =
      Map.ofEntries(
          entry("@background", 0x000000),
          entry("@foreground", 0xffffff),
          entry("@componentBackground", 0x000000),
          entry("@menuBackground", 0x000000),
          entry("Micropolis.chrome.background", 0x000000),
          entry("Micropolis.card.background", 0x000000),
          entry("Micropolis.divider", 0xffffff),
          entry("Micropolis.muted.foreground", 0xffffff),
          entry("@disabledForeground", 0xb0b0b0),
          entry("@accentColor", 0xffffff),
          entry("@selectionBackground", 0xffffff),
          entry("@selectionForeground", 0x000000),
          entry("Label.disabledForeground", 0xb0b0b0),
          entry("MenuItem.acceleratorForeground", 0xffffff),
          entry("MenuItem.selectionBackground", 0xffffff),
          entry("MenuItem.selectionForeground", 0x000000),
          entry("Component.borderColor", 0xffffff),
          entry("Component.focusColor", 0xffd600),
          entry("Component.focusedBorderColor", 0xffd600),
          entry("Button.borderColor", 0xffffff),
          entry("Button.default.background", 0xffd600),
          entry("Button.default.foreground", 0x000000),
          entry("Button.default.hoverBackground", 0xffe24d),
          entry("Button.default.pressedBackground", 0xffea80),
          entry("Button.default.focusedBackground", 0xffd600),
          entry("Button.default.borderColor", 0xffd600),
          entry("Button.default.focusedBorderColor", 0xffffff),
          entry("ToggleButton.selectedBackground", 0xffffff),
          entry("ToggleButton.selectedForeground", 0x000000),
          entry("CheckBox.icon.background", 0x000000),
          entry("CheckBox.icon.checkmarkColor", 0xffffff),
          entry("Micropolis.budgetHeader.foreground", 0xffd600),
          entry("Micropolis.graph.background", 0x000000),
          entry("Micropolis.graph.foreground", 0xffffff),
          entry("Micropolis.graph.axis", 0xffffff),
          entry("Micropolis.graph.RESPOP", 0x5cff5c),
          entry("Micropolis.graph.COMPOP", 0x80b4ff),
          entry("Micropolis.graph.INDPOP", 0xffff00),
          entry("Micropolis.graph.MONEY", 0x00ffff),
          entry("Micropolis.graph.CRIME", 0xff8080),
          entry("Micropolis.graph.POLLUTION", 0xd9b98c),
          entry("Micropolis.graph.TRAFFIC", 0xff80ff),
          entry("Micropolis.graph.POWER", 0xffa000),
          entry("Micropolis.notification.foreground", 0x000000),
          entry("Micropolis.notification.info.background", 0xffffff),
          entry("Micropolis.notification.alert.background", 0xffc040),
          entry("Micropolis.notification.disaster.background", 0xff8a8a),
          entry("Micropolis.notification.milestone.background", 0x7fff7f),
          entry("Micropolis.demand.residential", 0x00ff00),
          entry("Micropolis.demand.commercial", 0x0000ff),
          entry("Micropolis.demand.industrial", 0xffff00));

  private InterfaceColors() {}

  /** All colors of a theme by key; the map is unmodifiable. */
  public static Map<String, Integer> forTheme(InterfaceTheme theme) {
    return switch (theme) {
      case LIGHT -> LIGHT;
      case DARK -> DARK;
      case HIGH_CONTRAST -> HIGH_CONTRAST;
    };
  }
}
