package micropolisj.presentation.client.chronicle;

/**
 * One moment of the chronicle as it is read.
 *
 * @param date month and year of the city
 * @param text what happened
 * @param detail what a milestone took, empty for other moments
 */
public record ChronicleLine(String date, String text, String detail) {

  /** The line as plain text, as it is copied. */
  public String plainText() {
    String line = date + ": " + text;
    return detail.isEmpty() ? line : line + " (" + detail + ")";
  }
}
