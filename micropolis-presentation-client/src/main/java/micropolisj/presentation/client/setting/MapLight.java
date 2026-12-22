package micropolisj.presentation.client.setting;

/** The light of the map, which the two light effects make together. */
public enum MapLight {
  TIME_OF_DAY,
  DAY,
  NIGHT;

  public static MapLight chosenIn(GameOptions options) {
    if (options.effectsOn().contains(MapEffect.NIGHT_LOOK)) {
      return NIGHT;
    }
    return options.effectsOn().contains(MapEffect.DAY_LIGHT) ? TIME_OF_DAY : DAY;
  }

  /** {@code options} with this light and everything else, the effect quality too, as it is. */
  public GameOptions appliedTo(GameOptions options) {
    GameOptions lit =
        options
            .withEffect(MapEffect.DAY_LIGHT, this == TIME_OF_DAY)
            .withEffect(MapEffect.NIGHT_LOOK, this == NIGHT);
    // no preset decides on a light, but a custom choice must not turn into the preset it matches
    return options.effectQuality() == EffectQuality.CUSTOM
        ? lit.withQuality(EffectQuality.CUSTOM)
        : lit;
  }
}
