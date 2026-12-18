// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PlotAreaTest {

  @Test
  void firstPointStartsAtLeftEdge() {
    assertThat(new PlotArea(10, 0, 130, 50).xOf(0)).isEqualTo(10.0);
  }

  @Test
  void lastPointEndsAtRightEdge() {
    assertThat(new PlotArea(10, 0, 130, 50).xOf(120)).isEqualTo(130.0);
  }

  @Test
  void pointsAreSpacedEvenly() {
    assertThat(new PlotArea(0, 0, 240, 50).xOf(60)).isEqualTo(120.0);
  }

  @Test
  void placesAFullHeightCurveAtTheTop() {
    assertThat(new PlotArea(0, 20, 240, 120).yOf(1.0)).isEqualTo(20.0);
  }

  @Test
  void placesAnEmptyCurveAtTheBottom() {
    assertThat(new PlotArea(0, 20, 240, 120).yOf(0.0)).isEqualTo(120.0);
  }

  @Test
  void placesHalfAHeightInTheMiddle() {
    assertThat(new PlotArea(0, 20, 240, 120).yOf(0.5)).isEqualTo(70.0);
  }
}
