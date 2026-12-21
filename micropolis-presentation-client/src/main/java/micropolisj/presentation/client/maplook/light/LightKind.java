package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The kinds of artificial light of the night: what a tile adds to the light map, as a strength from
 * 0 to 255 and a color as 0xRRGGBB.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum LightKind {
  /** Gives no light. */
  NONE(0, 0x000000),
  /** The faint glow of the windows of a powered zone, in the color of the lamps. */
  GLOW(40, 0xFFB266),
  /** A street lamp: weak and warm. */
  LAMP(110, 0xFFB266),
  /** The floodlight of a stadium, an airport or a seaport: white, a little stronger than a lamp. */
  FLOODLIGHT(150, 0xFFFAF0);

  @Getter private final int strength;
  @Getter private final int rgb;
}
