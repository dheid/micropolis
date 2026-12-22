package micropolisj.gameplay.power;

import static micropolisj.gameplay.event.MicropolisMessage.ZONES_LOST_POWER;

import java.util.List;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.view.UnpoweredZones;

/**
 * Says at once in the modern mode when zones lose their power, and where: once for an outage, and
 * again only when it grows or a new one begins. It draws no random number.
 */
@RequiredArgsConstructor
public final class PowerLossNotice implements Checkpointed {

  /** The fewest zones that make an outage. */
  private static final int MIN_LOST_ZONES = 3;

  private final TileView map;
  private final CityEvents events;

  /** Whether the city plays in the modern mode, the only one that says it. */
  private final BooleanSupplier modern;

  private ZoneCounts lastWeek = ZoneCounts.NONE;

  /**
   * The counts before those of last week: an action of the player during a map scan switches the
   * zones of one outage in two weeks.
   */
  private ZoneCounts weekBefore = ZoneCounts.NONE;

  /** The dark zones of the outage that was said last, 0 once it is over. */
  private int reported;

  /** Whether that was said last week, so that the rest of a split map scan still belongs to it. */
  private boolean settling;

  /** Compares the counts of this week's map scan with the earlier ones; call it once a week. */
  public void watch(Census census) {
    ZoneCounts now =
        new ZoneCounts(
            census.get(CensusCounter.POWERED_ZONE), census.get(CensusCounter.UNPOWERED_ZONE));
    int lost = Math.max(now.lostSince(lastWeek), now.lostSince(weekBefore));
    if (settling) {
      reported = Math.max(reported, now.unpowered());
      settling = false;
    }
    if (now.unpowered() < MIN_LOST_ZONES) {
      reported = 0;
    } else if (lost >= MIN_LOST_ZONES
        && (reported == 0 || now.unpowered() >= reported + MIN_LOST_ZONES)
        && modern.getAsBoolean()) {
      report(now.unpowered());
    }
    weekBefore = lastWeek;
    lastWeek = now;
  }

  /** Forgets the counts, so that the next week only remembers what it finds. */
  public void forget() {
    lastWeek = ZoneCounts.NONE;
    weekBefore = ZoneCounts.NONE;
    reported = 0;
    settling = false;
  }

  @Override
  public void sync(StateCursor state) {
    lastWeek = sync(state, lastWeek);
    weekBefore = sync(state, weekBefore);
    reported = state.sync(reported);
    settling = state.sync(settling);
  }

  private static ZoneCounts sync(StateCursor state, ZoneCounts counts) {
    int powered = state.sync(counts.powered());
    return new ZoneCounts(powered, state.sync(counts.unpowered()));
  }

  private void report(int unpowered) {
    List<CityLocation> dark = UnpoweredZones.centers(map);
    // the zones may have their power again since the scan counted them
    if (!dark.isEmpty()) {
      reported = unpowered;
      settling = true;
      events.cityMessage(ZONES_LOST_POWER, middleOf(dark));
    }
  }

  /** The dark zone nearest to the average place of them all, the first of equally near ones. */
  private static CityLocation middleOf(List<CityLocation> dark) {
    long sumX = dark.stream().mapToLong(CityLocation::getX).sum();
    long sumY = dark.stream().mapToLong(CityLocation::getY).sum();
    CityLocation nearest = dark.getFirst();
    long nearestDistance = Long.MAX_VALUE;
    for (CityLocation zone : dark) {
      // scaled by the number of zones, so that the average needs no fraction
      long dx = (long) zone.getX() * dark.size() - sumX;
      long dy = (long) zone.getY() * dark.size() - sumY;
      long distance = dx * dx + dy * dy;
      if (distance < nearestDistance) {
        nearest = zone;
        nearestDistance = distance;
      }
    }
    return nearest;
  }
}
