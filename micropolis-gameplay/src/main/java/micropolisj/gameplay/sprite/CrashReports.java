// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import java.util.Optional;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.event.MicropolisMessage;

/** What the player is told when a sprite crashes. */
public final class CrashReports {

  private CrashReports() {}

  /** The report for a crash of a sprite of the given kind, if there is one. */
  public static Optional<MicropolisMessage> reportFor(SpriteKind kind) {
    return switch (kind) {
      case TRA, BUS -> Optional.of(MicropolisMessage.TRAIN_CRASH_REPORT);
      case COP -> Optional.of(MicropolisMessage.COPTER_CRASH_REPORT);
      case AIR -> Optional.of(MicropolisMessage.PLANECRASH_REPORT);
      case SHI -> Optional.of(MicropolisMessage.SHIPWRECK_REPORT);
      case GOD, TOR, EXP -> Optional.empty();
    };
  }
}
