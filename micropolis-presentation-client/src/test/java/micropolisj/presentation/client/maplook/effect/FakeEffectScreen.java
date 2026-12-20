package micropolisj.presentation.client.maplook.effect;

import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;
import micropolisj.presentation.client.setting.MapEffect;

/** Remembers what it was told. */
final class FakeEffectScreen implements EffectScreen {
  @Getter private final Map<MapEffect, Boolean> shown = new EnumMap<>(MapEffect.class);
  @Getter private int effectCalls;
  @Getter private boolean moving;
  @Getter private boolean watched = true;
  @Getter private int watchedCalls;

  @Override
  public void show(MapEffect effect, boolean isShown) {
    effectCalls++;
    shown.put(effect, isShown);
  }

  @Override
  public void showMotion(boolean isMoving) {
    moving = isMoving;
  }

  @Override
  public void showWatched(boolean isWatched) {
    watchedCalls++;
    watched = isWatched;
  }
}
