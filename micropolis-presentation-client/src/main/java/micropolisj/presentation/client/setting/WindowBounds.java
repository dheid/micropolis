// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Optional;

/**
 * The normal (non-maximized) bounds of the main window plus its maximized state, persisted in the
 * user preferences so the window opens at its last used size (issue #7). On the first start no
 * bounds are stored and the caller maximizes the window instead.
 *
 * <p>Stored values are untrusted input in the same sense as a preferences file edited by hand or
 * written by an older version: {@link #loadFrom(PreferenceStore)} therefore only returns bounds
 * with a plausible size; the views check that a restored window is reachable on a screen.
 */
public record WindowBounds(int x, int y, int width, int height, boolean maximized) {

  // Preference keys, next to their single consumer.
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

  /**
   * Loads the stored bounds, or returns empty when nothing was stored yet (first start) or the
   * stored values are incomplete or implausible.
   */
  static Optional<WindowBounds> loadFrom(PreferenceStore prefs) {
    checkNotNull(prefs, "prefs");
    if (prefs.get(X_PREF, "").isEmpty()
        || prefs.get(Y_PREF, "").isEmpty()
        || prefs.get(WIDTH_PREF, "").isEmpty()
        || prefs.get(HEIGHT_PREF, "").isEmpty()) {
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

  /** Stores these bounds in the given store; the caller decides when to flush. */
  void saveTo(PreferenceStore prefs) {
    checkNotNull(prefs, "prefs");
    prefs.storeInt(X_PREF, x);
    prefs.storeInt(Y_PREF, y);
    prefs.storeInt(WIDTH_PREF, width);
    prefs.storeInt(HEIGHT_PREF, height);
    prefs.storeBoolean(MAXIMIZED_PREF, maximized);
  }

  /** Removes any stored bounds, e.g. after the settings were reset to their defaults. */
  static void clear(PreferenceStore prefs) {
    checkNotNull(prefs, "prefs");
    prefs.forget(X_PREF);
    prefs.forget(Y_PREF);
    prefs.forget(WIDTH_PREF);
    prefs.forget(HEIGHT_PREF);
    prefs.forget(MAXIMIZED_PREF);
  }

  boolean hasPlausibleSize() {
    return width >= MIN_WIDTH && width <= MAX_WIDTH && height >= MIN_HEIGHT && height <= MAX_HEIGHT;
  }
}
