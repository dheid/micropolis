// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import java.util.ArrayList;
import java.util.List;

/** Where the labels of the curves go, next to the right end of the plot. */
public final class LegendLayout {
  private LegendLayout() {}

  /**
   * The baselines of the labels, each centered on the end of its curve, but inside the plot and
   * above the label that was placed before it.
   *
   * @param ends the pixel heights of the ends of the curves, the lowest on screen first
   * @param ascent the height of a label above its baseline
   * @param bottom the lowest baseline in the plot
   */
  public static List<Integer> baselines(List<Double> ends, int ascent, int bottom) {
    List<Integer> baselines = new ArrayList<>();
    int lowest = bottom;
    for (double end : ends) {
      int baseline = Math.min(lowest, (int) Math.round(end + ascent / 2.0));
      baselines.add(baseline);
      lowest = baseline - ascent;
    }
    return baselines;
  }
}
