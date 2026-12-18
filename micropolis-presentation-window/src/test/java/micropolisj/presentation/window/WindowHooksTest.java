// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class WindowHooksTest {
  private final WindowHooks hooks = new WindowHooks();
  private final List<String> ran = new ArrayList<>();

  @Test
  void runsTheClosingActionsWhenThePlayerClosesTheWindow() {
    hooks.onClosing(() -> ran.add("closing"));
    hooks.onClosed(() -> ran.add("closed"));

    hooks.closing();

    assertThat(ran).containsExactly("closing");
  }

  @Test
  void runsTheClosedActionsInTheOrderTheyCame() {
    hooks.onClosed(() -> ran.add("first"));
    hooks.onClosed(() -> ran.add("second"));

    hooks.closed();

    assertThat(ran).containsExactly("first", "second");
  }

  @Test
  void runsTheDeactivatedActionsWhenAnotherWindowIsActivated() {
    hooks.onDeactivated(() -> ran.add("deactivated"));
    hooks.onClosed(() -> ran.add("closed"));

    hooks.deactivated();

    assertThat(ran).containsExactly("deactivated");
  }
}
