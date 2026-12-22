// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.notification;

import java.util.ArrayList;
import java.util.List;

/** Those who want to know about each change. */
final class Listeners {
  private final List<Runnable> added = new ArrayList<>();

  /** Has {@code listener} called on each change; returns the undo. */
  Runnable add(Runnable listener) {
    added.add(listener);
    return () -> added.remove(listener);
  }

  /** Calls all, which may remove themselves meanwhile. */
  void run() {
    for (Runnable listener : List.copyOf(added)) {
      listener.run();
    }
  }
}
