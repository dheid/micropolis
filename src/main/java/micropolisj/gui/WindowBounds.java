// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import java.awt.Rectangle;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * The normal (non-maximized) bounds of the main window plus its maximized state, persisted in the
 * user preferences so the window opens at its last used size (issue #7). On the first start no
 * bounds are stored and the caller maximizes the window instead.
 *
 * <p>Stored values are untrusted input in the same sense as a preferences file edited by hand or
 * written by an older version: {@link #loadFrom(Preferences)} therefore only returns bounds with a
 * plausible size, and {@link #isVisibleOnAny(Collection)} rejects bounds that would open (almost)
 * completely off-screen, e.g. after a monitor was disconnected.
 */
record WindowBounds(int x, int y, int width, int height, boolean maximized) {

  private static final Logger LOGGER = Logger.getLogger(WindowBounds.class.getName());

  // Preference keys, next to their single consumer. The naming follows "enable_sounds".
  private static final String X_PREF = "window_x";
  private static final String Y_PREF = "window_y";
  private static final String WIDTH_PREF = "window_width";
  private static final String HEIGHT_PREF = "window_height";
  private static final String MAXIMIZED_PREF = "window_maximized";

  /**
   * Smallest window we are willing to restore; below this the stored size is treated as corrupt.
   */
  static final int MIN_WIDTH = 640;

  /**
   * Smallest window we are willing to restore; below this the stored size is treated as corrupt.
   */
  static final int MIN_HEIGHT = 480;

  /** Sanity cap so corrupt values cannot produce an absurd window. */
  static final int MAX_WIDTH = 10_000;

  /** Sanity cap so corrupt values cannot produce an absurd window. */
  static final int MAX_HEIGHT = 10_000;

  /** A restored window must show at least this much of its width on some screen to be reachable. */
  static final int MIN_VISIBLE_WIDTH = 100;

  /**
   * A restored window must show at least this much of its height on some screen to be reachable.
   */
  static final int MIN_VISIBLE_HEIGHT = 50;

  /**
   * Loads the stored bounds, or returns empty when nothing was stored yet (first start) or the
   * stored values are incomplete or implausible.
   */
  static Optional<WindowBounds> loadFrom(Preferences prefs) {
    Objects.requireNonNull(prefs, "prefs");
    if (prefs.get(X_PREF, null) == null
        || prefs.get(Y_PREF, null) == null
        || prefs.get(WIDTH_PREF, null) == null
        || prefs.get(HEIGHT_PREF, null) == null) {
      return Optional.empty();
    }
    WindowBounds bounds =
        new WindowBounds(
            prefs.getInt(X_PREF, 0),
            prefs.getInt(Y_PREF, 0),
            prefs.getInt(WIDTH_PREF, 0),
            prefs.getInt(HEIGHT_PREF, 0),
            prefs.getBoolean(MAXIMIZED_PREF, false));
    return bounds.hasPlausibleSize() ? Optional.of(bounds) : Optional.empty();
  }

  /** Stores these bounds and flushes them to the backing store; a failure only logs a warning. */
  void saveTo(Preferences prefs) {
    Objects.requireNonNull(prefs, "prefs");
    prefs.putInt(X_PREF, x);
    prefs.putInt(Y_PREF, y);
    prefs.putInt(WIDTH_PREF, width);
    prefs.putInt(HEIGHT_PREF, height);
    prefs.putBoolean(MAXIMIZED_PREF, maximized);
    try {
      prefs.flush();
    } catch (BackingStoreException e) {
      // Losing the window position must never prevent the game from closing.
      LOGGER.log(Level.WARNING, "Could not persist window bounds", e);
    }
  }

  boolean hasPlausibleSize() {
    return width >= MIN_WIDTH && width <= MAX_WIDTH && height >= MIN_HEIGHT && height <= MAX_HEIGHT;
  }

  /**
   * Returns true when a usable part of these bounds lies on at least one of the given screens. Long
   * arithmetic is used because corrupt coordinates near {@code Integer.MAX_VALUE} would overflow
   * plain {@code int} edge computation.
   */
  boolean isVisibleOnAny(Collection<Rectangle> screens) {
    Objects.requireNonNull(screens, "screens");
    long left = x;
    long top = y;
    long right = left + width;
    long bottom = top + height;
    for (Rectangle screen : screens) {
      long visibleWidth =
          Math.min(right, (long) screen.x + screen.width) - Math.max(left, screen.x);
      long visibleHeight =
          Math.min(bottom, (long) screen.y + screen.height) - Math.max(top, screen.y);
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
  static boolean coversAny(Rectangle bounds, Collection<Rectangle> screens) {
    Objects.requireNonNull(bounds, "bounds");
    Objects.requireNonNull(screens, "screens");
    for (Rectangle screen : screens) {
      if (bounds.contains(screen)) {
        return true;
      }
    }
    return false;
  }
}
