package micropolisj.presentation.client.maplook.effect;

import micropolisj.presentation.client.setting.MapEffect;

/** What shows the effects of the map; the large map is one. */
public interface EffectScreen {
  /** Shows the effect, or stops showing it. */
  void show(MapEffect effect, boolean shown);

  /** Lets what moves over the map move, or stops it. */
  void showMotion(boolean moving);
}
