// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class LegendLayoutTest {

  @Test
  void centersALabelOnTheEndOfItsCurve() {
    assertThat(LegendLayout.baselines(List.of(50.0), 10, 100)).containsExactly(55);
  }

  @Test
  void keepsALabelInsideThePlot() {
    assertThat(LegendLayout.baselines(List.of(98.0), 10, 100)).containsExactly(100);
  }

  @Test
  void movesALabelUpOverTheOneBelow() {
    assertThat(LegendLayout.baselines(List.of(62.0, 60.0), 10, 100)).containsExactly(67, 57);
  }

  @Test
  void leavesLabelsAloneThatDoNotTouch() {
    assertThat(LegendLayout.baselines(List.of(80.0, 40.0), 10, 100)).containsExactly(85, 45);
  }

  @Test
  void placesNothingWithoutCurves() {
    assertThat(LegendLayout.baselines(List.of(), 10, 100)).isEmpty();
  }
}
