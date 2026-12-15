package micropolisj.subsystem.platform;

/** A color of a theme that is seen against another one, and the least contrast it needs. */
record ColorPair(String foreground, String background, double minimum) {
  static ColorPair text(String foreground, String background) {
    return new ColorPair(foreground, background, 4.5);
  }

  /** Lines, icons, focus marks and inactive elements. */
  static ColorPair graphic(String foreground, String background) {
    return new ColorPair(foreground, background, 3);
  }
}
