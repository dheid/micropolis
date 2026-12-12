// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.event.MicropolisMessage.COPTER_CRASH_REPORT;
import static micropolisj.engine.event.MicropolisMessage.PLANECRASH_REPORT;
import static micropolisj.engine.event.MicropolisMessage.SHIPWRECK_REPORT;
import static micropolisj.engine.event.MicropolisMessage.TRAIN_CRASH_REPORT;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.event.MicropolisMessage;
import org.jspecify.annotations.Nullable;

/** Enumeration of the various kinds of sprites that may appear in the city. */
@RequiredArgsConstructor
public enum SpriteKind {
  TRA(1, 5, TRAIN_CRASH_REPORT),
  COP(2, 8, COPTER_CRASH_REPORT),
  AIR(3, 11, PLANECRASH_REPORT),
  SHI(4, 8, SHIPWRECK_REPORT),
  GOD(5, 16, null),
  TOR(6, 3, null),
  EXP(7, 6, null),
  BUS(8, 4, TRAIN_CRASH_REPORT);

  @Getter private final int objectId;
  @Getter private final int numFrames;
  private final @Nullable MicropolisMessage crashMessage;

  /** What the player is told when a sprite of this kind crashes, if anything. */
  Optional<MicropolisMessage> crashReport() {
    return Optional.ofNullable(crashMessage);
  }
}
