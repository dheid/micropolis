// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.ScreenArea;
import org.junit.jupiter.api.Test;

/** The smallest size of the main window, from the sizes of its parts at 100 %. */
class WindowLayoutTest {
  private static final ScreenArea LARGE_SCREEN = new ScreenArea(0, 0, 4000, 3000);
  private static final ScreenArea SMALL_SCREEN = new ScreenArea(0, 0, 1280, 800);

  // menu 32, status 47 x 1100, tools 140, side 260, graphs 176, divider 10
  private final WindowLayout layout = new WindowLayout(32, 47, 1100, 140, 260, 176, 10);

  @Test
  void isAsWideAsTheStatusRowWhichIsWiderThanTheParts() {
    assertThat(layout.minimum(1.0f, LARGE_SCREEN).width()).isEqualTo(1100);
  }

  @Test
  void isAsWideAsThePartsBesideANarrowStatusRow() {
    WindowLayout narrowStatus = new WindowLayout(32, 47, 500, 140, 260, 176, 10);

    assertThat(narrowStatus.minimum(1.0f, LARGE_SCREEN).width()).isEqualTo(740);
  }

  @Test
  void isAsHighAsTheMapColumnWithTheGraphs() {
    assertThat(layout.minimum(1.0f, LARGE_SCREEN).height()).isEqualTo(32 + 47 + 200 + 10 + 176);
  }

  @Test
  void growsWithTheInterfaceSize() {
    assertThat(layout.minimum(1.5f, LARGE_SCREEN)).isEqualTo(new WindowSize(1650, 698));
  }

  @Test
  void isNeverLargerThanTheUsableScreen() {
    assertThat(layout.minimum(2.0f, SMALL_SCREEN)).isEqualTo(new WindowSize(1280, 800));
  }

  @Test
  void theSidePanelIsCrowdedBelowTheWidthOfTheParts() {
    assertThat(layout.crowdsSidePanel(739, 1.0f)).isTrue();
  }

  @Test
  void theSidePanelFitsAtTheWidthOfTheParts() {
    assertThat(layout.crowdsSidePanel(740, 1.0f)).isFalse();
  }

  @Test
  void theGraphsAreCrowdedBelowTheHeightOfTheParts() {
    assertThat(layout.crowdsGraphs(697, 1.5f)).isTrue();
  }

  @Test
  void theGraphsFitAtTheHeightOfTheParts() {
    assertThat(layout.crowdsGraphs(698, 1.5f)).isFalse();
  }
}
