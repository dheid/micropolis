package micropolisj.presentation.client.settingspanel;

/**
 * How tall the list of the effects of the modern mode may be in the settings dialog: as tall as the
 * screen leaves room for, but the dialog never taller than {@link #MAX_DIALOG_HEIGHT}, because a
 * dialog as tall as a large screen is hard to take in, and the list never shorter than {@link
 * #MINIMUM}, which about five rows need.
 */
public final class EffectListHeight {
  /** The least height of the list, in dp. */
  public static final int MINIMUM = 210;

  /** The greatest height of the dialog in dp where the screen has room. */
  public static final int MAX_DIALOG_HEIGHT = 640;

  /**
   * The height in dp of the heading, the quality row, the filter field, the buttons and the margins
   * of the dialog around the list.
   */
  public static final int REST_OF_DIALOG = 340;

  // the dialog takes this share of the height that is left, so that it never fills the whole screen
  private static final int DIALOG_SHARE_PERCENT = 80;

  private EffectListHeight() {}

  /**
   * The greatest height in dp for the list, when the dialog may be {@code availableHeight} dp tall.
   */
  public static int forAvailableHeight(int availableHeight) {
    int dialogHeight = Math.min(MAX_DIALOG_HEIGHT, availableHeight * DIALOG_SHARE_PERCENT / 100);
    return Math.max(MINIMUM, dialogHeight - REST_OF_DIALOG);
  }
}
