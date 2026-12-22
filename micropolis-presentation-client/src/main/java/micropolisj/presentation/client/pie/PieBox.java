package micropolisj.presentation.client.pie;

/** Where the entry {@code index} of a pie menu lies, in dp from the middle of the menu. */
public record PieBox(int index, int x, int y, int width, int height) {

  boolean overlaps(PieBox other) {
    return x < other.x + other.width
        && other.x < x + width
        && y < other.y + other.height
        && other.y < y + height;
  }
}
