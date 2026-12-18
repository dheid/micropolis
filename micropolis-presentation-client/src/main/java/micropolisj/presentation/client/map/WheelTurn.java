package micropolisj.presentation.client.map;

/**
 * A turn of the wheel or a touchpad gesture over the map: the steps it turned, fractions for a
 * touchpad, the keys held, when it happened in milliseconds, and the pixel of the view it was over.
 */
public record WheelTurn(double rotation, boolean shift, boolean control, long when, int x, int y) {}
