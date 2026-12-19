// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.map;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import org.jspecify.annotations.Nullable;

/**
 * Lets the bolt of zones without power blink: every half second it switches on or off and asks for
 * the zones drawn since then to be drawn again. Zones are only drawn again while they are drawn, so
 * a zone that got power drops out by itself.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ZoneBlinker {
  private static final int BLINK_MILLIS = 500;
  private final Scheduler scheduler;
  private final Consumer<CityLocation> redraw;
  private final Collection<CityLocation> zones = new LinkedHashSet<>();
  private @Nullable ScheduledTask task;
  private boolean shown;
  private boolean paused;
  private int loopPeriod;
  private int elapsed;

  @Getter(AccessLevel.PACKAGE)
  private boolean on;

  /** A zone without power was drawn there. */
  void unpowered(int x, int y) {
    zones.add(new CityLocation(x, y));
  }

  /** The map is shown, so the bolt blinks unless paused. */
  void start() {
    shown = true;
    schedule();
  }

  /** The map is not shown any more. */
  void stop() {
    shown = false;
    cancelTask();
  }

  /**
   * The simulation loop ticks every {@code periodMillis} (0: it does not). A loop that ticks at
   * least as often as the bolt blinks drives it, and the blinker needs no timer of its own.
   */
  void driveBy(int periodMillis) {
    loopPeriod = periodMillis;
    elapsed = 0;
    if (isDriven()) {
      cancelTask();
    } else {
      schedule();
    }
  }

  /** The loop ticked: the bolt switches when half a second of ticks has passed. */
  void tick() {
    if (!isDriven() || !shown || paused) {
      return;
    }
    elapsed += loopPeriod;
    if (elapsed >= BLINK_MILLIS) {
      elapsed -= BLINK_MILLIS;
      blink();
    }
  }

  /** Shows the bolt steadily without a timer. */
  void pause() {
    paused = true;
    cancelTask();
    if (!on) {
      on = true;
      zones.forEach(redraw);
    }
  }

  /** Lets the bolt blink again. */
  void resume() {
    paused = false;
    schedule();
  }

  private void schedule() {
    if (shown && !paused && !isDriven() && task == null) {
      task = scheduler.repeat(BLINK_MILLIS, this::blink);
    }
  }

  private boolean isDriven() {
    return loopPeriod > 0 && loopPeriod <= BLINK_MILLIS;
  }

  private void cancelTask() {
    if (task != null) {
      task.cancel();
      task = null;
    }
  }

  private void blink() {
    if (zones.isEmpty()) {
      return;
    }
    on = !on;
    zones.forEach(redraw);
    zones.clear();
  }
}
