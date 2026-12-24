package micropolisj.gameplay.tool;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.CityFinances;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.power.PowerRefresh;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.Tuning;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.Landmark;

/** The parts of a city that tools act on. */
public final class CityToolTarget implements ToolTarget {
  private final CityMap map;
  private final CityFinances finances;
  private final CityEvents events;
  private final CitySettings settings;
  private final RandomGenerator random;
  private final Chronicle chronicle;

  /** Made when the first action needs it, because it holds a scratch map of its own. */
  private final Supplier<PowerRefresh> powerRefresh;

  public CityToolTarget(CityParts parts) {
    map = parts.getMap();
    finances = parts.getFinances();
    events = parts.getCityEvents();
    settings = parts.getSettings();
    random = parts.getRandom();
    chronicle = parts.getHistory().getChronicle();
    powerRefresh = Suppliers.memoize(() -> new PowerRefresh(parts));
  }

  @Override
  public int getWidth() {
    return map.getWidth();
  }

  @Override
  public int getHeight() {
    return map.getHeight();
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return map.getTile(xpos, ypos);
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return map.isTilePowered(xpos, ypos);
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return map.testBounds(xpos, ypos);
  }

  @Override
  public void setTile(int xpos, int ypos, char newTile) {
    map.setTile(xpos, ypos, newTile);
  }

  @Override
  public void gridChanged() {
    if (settings.has(CityRule.POWER_FLOWS_AT_ONCE)) {
      powerRefresh.get().refresh();
    }
  }

  @Override
  public int getTotalFunds() {
    return finances.getBudget().getTotalFunds();
  }

  @Override
  public void spend(int amount) {
    finances.spend(amount);
  }

  @Override
  public void citySound(Sound sound, CityLocation location) {
    events.citySound(sound, location);
  }

  @Override
  public boolean isAutoBulldoze() {
    return settings.getOptions().autoBulldoze();
  }

  @Override
  public Tuning getTuning() {
    return settings.getTuning();
  }

  @Override
  public boolean hasRule(CityRule rule) {
    return settings.has(rule);
  }

  @Override
  public boolean hasEarned(Landmark landmark) {
    return chronicle.hasHappened(landmark.getMilestone());
  }

  @Override
  public RandomGenerator getRandom() {
    return random;
  }
}
