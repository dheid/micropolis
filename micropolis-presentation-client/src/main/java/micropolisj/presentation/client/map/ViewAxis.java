package micropolisj.presentation.client.map;

/** The arithmetic of one axis of the view: how far it may scroll and where it must go. */
final class ViewAxis {
  private ViewAxis() {}

  /** The position nearest to {@code wanted} that shows no space beyond the start or the end. */
  static int clamp(int wanted, int mapLength, int viewLength) {
    return Math.clamp(wanted, 0, Math.max(0, mapLength - viewLength));
  }

  /**
   * The position nearest to {@code position} that shows the part from {@code start} that is {@code
   * length} long, or its start if the view is shorter.
   */
  static int reveal(int position, int start, int length, int viewLength) {
    if (start < position) {
      return start;
    }
    if (start + length > position + viewLength) {
      return Math.min(start, start + length - viewLength);
    }
    return position;
  }
}
