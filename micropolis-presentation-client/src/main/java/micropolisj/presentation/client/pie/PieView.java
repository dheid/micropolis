package micropolisj.presentation.client.pie;

import java.util.List;

/**
 * The open pie menu: its {@code kind} with the entries it shows, its middle in pixels of the map,
 * the highlighted slot {@code active} (-1 for none) and whether it is drawn yet.
 */
public record PieView(
    PieKind kind, List<PieSlot> slots, int x, int y, int active, boolean visible) {

  public PieView {
    slots = List.copyOf(slots);
  }
}
