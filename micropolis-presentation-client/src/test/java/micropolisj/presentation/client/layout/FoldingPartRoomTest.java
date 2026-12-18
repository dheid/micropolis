// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** A part that makes room while the window is too small for it. */
class FoldingPartRoomTest {
  private final FoldingPart part = FoldingPart.resizable();

  @Test
  void foldsWhenTheWindowGetsTooSmall() {
    part.fitWindow(true);

    assertThat(part.isFolded()).isTrue();
  }

  @Test
  void comesBackWhenTheWindowGrowsAgain() {
    part.fitWindow(true);
    part.fitWindow(false);

    assertThat(part.isFolded()).isFalse();
  }

  @Test
  void staysOpenWhenThePlayerBringsItBackInASmallWindow() {
    part.fitWindow(true);
    part.toggle();
    part.fitWindow(true);

    assertThat(part.isFolded()).isFalse();
  }

  @Test
  void staysFoldedWhenThePlayerHadFoldedIt() {
    part.toggle();
    part.fitWindow(true);
    part.fitWindow(false);

    assertThat(part.isFolded()).isTrue();
  }

  @Test
  void staysAsThePlayerLeftItAfterBringingItBackAndFoldingIt() {
    part.fitWindow(true);
    part.toggle();
    part.toggle();
    part.fitWindow(false);

    assertThat(part.isFolded()).isTrue();
  }
}
