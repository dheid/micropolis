package micropolisj.presentation.client.map;

import static micropolisj.foundation.map.TileConstants.LIGHTNINGBOLT;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.timing.Scheduler;

/**
 * What moves on the large map without the simulation: the bolt that blinks on zones without power
 * and the rows that shake in an earthquake. With reduced motion the bolt shows steadily and nothing
 * shakes. It never changes the city (AGENTS.md 6.1).
 */
public final class MapMotion {
  private final ZoneBlinker blinker;
  private final List<Runnable> listeners = new ArrayList<>();
  @Getter private boolean reducedMotion;
  @Getter private int shakeStep;

  /** {@code redrawZone} is called for the zone centers whose bolt switched on or off. */
  public MapMotion(Scheduler scheduler, Consumer<CityLocation> redrawZone) {
    blinker = new ZoneBlinker(scheduler, redrawZone);
  }

  /** The map is shown, so the bolt blinks. */
  public void start() {
    blinker.start();
  }

  /** The map is not shown any more, so no timer runs for it. */
  public void stop() {
    blinker.stop();
  }

  /** The simulation loop ticks every {@code millis} milliseconds, or not at all (0). */
  public void tickPeriod(int millis) {
    blinker.driveBy(millis);
  }

  /** The simulation loop ticked. */
  public void ticked() {
    blinker.tick();
  }

  /** Lets the bolt blink, or shows it steadily without a timer while the game idles. */
  public void setBlinking(boolean blinking) {
    if (blinking) {
      blinker.resume();
    } else {
      blinker.pause();
    }
  }

  /** Stops the earthquake shake and shows the bolt without blinking. */
  public void setReducedMotion(boolean reduced) {
    reducedMotion = reduced;
    shakeStep = 0;
    listeners.forEach(Runnable::run);
  }

  /** Shakes the rows of the map as the earthquake has come that far; 0 ends the shake. */
  public void shake(int step) {
    shakeStep = reducedMotion ? 0 : step;
    listeners.forEach(Runnable::run);
  }

  /** How many pixels the row of tiles is moved sideways by the shake. */
  public int rowOffset(int row) {
    return shakeStep == 0 ? 0 : (int) Math.round(4.0 * StrictMath.sin((shakeStep + row / 2) / 2.0));
  }

  /** The tile to draw at that place: the bolt instead of a zone center without power, at times. */
  public int shownTile(TileView city, int x, int y) {
    int cell = city.getTile(x, y);
    if (isZoneCenter(cell) && !city.isTilePowered(x, y)) {
      blinker.unpowered(x, y);
      if (blinker.isOn() || reducedMotion) {
        return LIGHTNINGBOLT;
      }
    }
    return cell;
  }

  /** Calls the listener when the shake or the reduced motion changes; the result stops it. */
  public Runnable subscribe(Runnable changed) {
    listeners.add(changed);
    return () -> listeners.remove(changed);
  }
}
