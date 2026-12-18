package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class MapMotionTest {
  private static final boolean POWERED = true;
  private static final boolean UNPOWERED = false;

  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<CityLocation> redrawn = new ArrayList<>();
  private final MapMotion motion = new MapMotion(scheduler, redrawn::add);

  @Test
  void showsTheZoneUntilTheBoltBlinksOn() {
    assertThat(motion.shownTile(new ZoneTiles(UNPOWERED), 1, 1))
        .isEqualTo((int) TileConstants.RESCLR);
  }

  @Test
  void showsTheBoltOnAZoneWithoutPower() {
    motion.start();
    motion.shownTile(new ZoneTiles(UNPOWERED), 1, 1);
    scheduler.elapse();

    assertThat(motion.shownTile(new ZoneTiles(UNPOWERED), 1, 1))
        .isEqualTo(TileConstants.LIGHTNINGBOLT);
  }

  @Test
  void redrawsTheZonesWhoseBoltSwitched() {
    motion.start();
    motion.shownTile(new ZoneTiles(UNPOWERED), 1, 2);
    scheduler.elapse();

    assertThat(redrawn).containsExactly(new CityLocation(1, 2));
  }

  @Test
  void neverShowsTheBoltOnAPoweredZone() {
    motion.setReducedMotion(true);

    assertThat(motion.shownTile(new ZoneTiles(POWERED), 1, 1))
        .isEqualTo((int) TileConstants.RESCLR);
  }

  @Test
  void showsTheBoltSteadilyWithReducedMotion() {
    motion.setReducedMotion(true);

    assertThat(motion.shownTile(new ZoneTiles(UNPOWERED), 1, 1))
        .isEqualTo(TileConstants.LIGHTNINGBOLT);
  }

  @Test
  void runsNoTimerWhileTheGameIdles() {
    motion.start();
    motion.setBlinking(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void runsNoTimerAfterTheMapIsGone() {
    motion.start();
    motion.stop();

    assertThat(scheduler.activeTasks()).isZero();
  }
}
