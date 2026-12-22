package micropolisj.gameplay.economy;

/** How a budget that the available money cannot pay is divided between roads, fire and police. */
public enum ShortageSharing {
  /**
   * The classic order: roads are paid first, then the fire department, the police gets the rest.
   */
  IN_ORDER,
  /** Each of the three gets the same share of what it asked for. */
  SHARED
}
