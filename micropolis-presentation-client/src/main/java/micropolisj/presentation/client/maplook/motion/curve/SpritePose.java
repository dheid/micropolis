package micropolisj.presentation.client.maplook.motion.curve;

/**
 * How to draw a sprite at one moment.
 *
 * @param x the position in sprite units, without the offset of the picture
 * @param y the position in sprite units, without the offset of the picture
 * @param frame the picture to draw
 * @param turnDegrees how far to turn that picture clockwise around its middle, at most half of 45
 *     degrees either way
 * @param altitude the height above the ground in sprite units
 */
public record SpritePose(float x, float y, int frame, float turnDegrees, float altitude) {}
