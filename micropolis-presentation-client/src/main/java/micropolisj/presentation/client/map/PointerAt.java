package micropolisj.presentation.client.map;

/**
 * Where the pointer is on the view of the map, in pixels, and whether Ctrl is held, which asks for
 * a straight line.
 */
public record PointerAt(int x, int y, boolean control) {}
