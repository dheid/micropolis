package micropolisj.presentation.client.map;

/**
 * The colors of a tool cursor: the frame around its tiles and the translucent fill inside it.
 *
 * @param border the color of the frame, as ARGB
 * @param fill the color of the tiles, as ARGB, which may be translucent
 */
public record ToolCursorColors(int border, int fill) {}
