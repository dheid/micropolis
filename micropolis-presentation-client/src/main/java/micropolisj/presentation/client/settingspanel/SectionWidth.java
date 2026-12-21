package micropolisj.presentation.client.settingspanel;

/**
 * How wide the rows of a section of the settings dialog are: {@link #PREFERRED} where the screen
 * has room, so that the names of the effects do not wrap, and never less than {@link #MINIMUM},
 * with which the dialog fits a screen of 1280 pixels at twice the interface size.
 */
public final class SectionWidth {
  /** The least width of the rows, in dp. */
  public static final int MINIMUM = 380;

  /** The width of the rows where the screen has room, in dp. */
  public static final int PREFERRED = 500;

  /** The width in dp of the list of sections, the divider and the margins around the rows. */
  public static final int REST_OF_DIALOG = 260;

  private SectionWidth() {}

  /** The width in dp for the rows, when the dialog may be {@code availableWidth} dp wide. */
  public static int forAvailableWidth(int availableWidth) {
    return Math.clamp(availableWidth - REST_OF_DIALOG, MINIMUM, PREFERRED);
  }
}
