// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collection;

/** Checks window bounds against the usable areas of the screens of the desktop. */
public final class WindowScreens {

  /** A restored window must show at least this much of its width on some screen to be reachable. */
  static final int MIN_VISIBLE_WIDTH = 100;

  /**
   * A restored window must show at least this much of its height on some screen to be reachable.
   */
  static final int MIN_VISIBLE_HEIGHT = 50;

  private WindowScreens() {}

  /**
   * Returns true when a usable part of the bounds lies on at least one of the given screens. Long
   * arithmetic is used because corrupt coordinates near {@code Integer.MAX_VALUE} would overflow
   * plain {@code int} edge computation.
   */
  public static boolean isVisibleOnAny(WindowBounds bounds, Collection<ScreenArea> screens) {
    checkNotNull(bounds, "bounds");
    checkNotNull(screens, "screens");
    long left = bounds.x();
    long top = bounds.y();
    long right = left + bounds.width();
    long bottom = top + bounds.height();
    for (ScreenArea screen : screens) {
      long visibleWidth =
          Math.min(right, (long) screen.x() + screen.width()) - Math.max(left, screen.x());
      long visibleHeight =
          Math.min(bottom, (long) screen.y() + screen.height()) - Math.max(top, screen.y());
      if (visibleWidth >= MIN_VISIBLE_WIDTH && visibleHeight >= MIN_VISIBLE_HEIGHT) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns true when the given bounds cover the whole usable area of one of the screens, i.e. look
   * like a maximized window.
   */
  public static boolean coversAny(ScreenArea bounds, Collection<ScreenArea> screens) {
    checkNotNull(bounds, "bounds");
    checkNotNull(screens, "screens");
    for (ScreenArea screen : screens) {
      if (bounds.contains(screen)) {
        return true;
      }
    }
    return false;
  }
}
