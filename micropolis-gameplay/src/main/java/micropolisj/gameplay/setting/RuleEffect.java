package micropolisj.gameplay.setting;

/** What a rule of the modern mode changes; every new {@link CityRule} has to say which. */
enum RuleEffect {
  /** The rule changes what happens in the city or what the player can do in it. */
  SIMULATION,

  /** The rule only changes what is shown, named or announced. */
  SHOWN_ONLY
}
