package micropolisj.presentation.client.pie;

/**
 * The open pie menu: its {@code kind}, its middle in pixels of the map, the highlighted slot {@code
 * active} (-1 for none) and whether it is drawn yet.
 */
public record PieView(PieKind kind, int x, int y, int active, boolean visible) {}
