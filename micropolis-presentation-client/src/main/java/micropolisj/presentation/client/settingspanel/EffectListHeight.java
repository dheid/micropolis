package micropolisj.presentation.client.settingspanel;

/**
 * How tall the list of the effects of the modern mode may be in the settings dialog: as tall as the
 * screen leaves room for, but never shorter than {@link #MINIMUM}, which about five rows need.
 */
public final class EffectListHeight {
  /** The least height of the list, in dp. */
  public static final int MINIMUM = 210;

  /** The height in dp of the heading, the buttons and the margins of the dialog around the list. */
  public static final int REST_OF_DIALOG = 190;

  // the dialog takes this share of the height that is left, so that it never fills the whole screen
  private static final int DIALOG_SHARE_PERCENT = 80;

  private EffectListHeight() {}

  /**
   * The greatest height in dp for the list, when the dialog may be {@code availableHeight} dp tall.
   */
  public static int forAvailableHeight(int availableHeight) {
    return Math.max(MINIMUM, availableHeight * DIALOG_SHARE_PERCENT / 100 - REST_OF_DIALOG);
  }
}
