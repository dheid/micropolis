package micropolisj.presentation.client.maplook.effect;

import micropolisj.presentation.client.setting.EffectSwitch;

/** What shows the effects of the map; the large map is one. */
public interface EffectScreen {
  /** Shows the effect, or stops showing it. */
  void show(EffectSwitch effect, boolean shown);

  /** Lets what moves over the map move, or stops it. */
  void showMotion(boolean moving);

  /**
   * Tells whether someone watches the map, which is when the game runs and its window is in sight,
   * for what changes slowly on its own and needs a wake-up of its own, as the light of the day.
   */
  void showWatched(boolean watched);
}
