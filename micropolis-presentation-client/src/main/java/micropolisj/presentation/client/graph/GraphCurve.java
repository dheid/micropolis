// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import java.util.List;

/**
 * One curve of the graph.
 *
 * @param data what the curve shows
 * @param heights the 120 points from the oldest to the newest, each as the share of the plot
 *     height; money below zero is negative
 * @param latestValue the newest entry as the history holds it, which the heights show only as a
 *     share
 * @param change the newest entry less the oldest one shown, so its sign is the course of the curve
 */
public record GraphCurve(GraphData data, List<Double> heights, int latestValue, int change) {
  public GraphCurve {
    heights = List.copyOf(heights);
  }

  /** The height of the newest point, where the label of the curve sits. */
  public double latest() {
    return heights.get(heights.size() - 1);
  }
}
