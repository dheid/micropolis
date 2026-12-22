package micropolisj.gameplay.disaster;

import java.util.OptionalInt;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.EmptyZones;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/**
 * What fire, water and monsters leave of a zone center with {@link CityRule#RUINED_ZONES_REGROW}.
 */
@RequiredArgsConstructor
public final class Ruins {

  private final CitySettings settings;

  /** Whether this zone center stays as it is: that of an empty zone, with the rule on. */
  public boolean isSpared(int zoneCenter) {
    return settings.has(CityRule.RUINED_ZONES_REGROW) && EmptyZones.isEmptyCenter(zoneCenter);
  }

  /**
   * The center that a destroyed zone keeps instead of fire, water or an explosion: with the rule
   * on, that of the empty zone on residential, commercial or industrial land, otherwise nothing.
   */
  public OptionalInt ruinOf(int zoneCenter) {
    return settings.has(CityRule.RUINED_ZONES_REGROW)
        ? EmptyZones.centerFor(zoneCenter)
        : OptionalInt.empty();
  }
}
