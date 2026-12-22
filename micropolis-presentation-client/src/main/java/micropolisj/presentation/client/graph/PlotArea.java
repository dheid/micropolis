// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

/** The part of a graph in which the curves are plotted, in pixels. */
public record PlotArea(double left, double top, double right, double bottom) {
  static final double STEPS = 120.0;

  /** The place of one of the 120 points of a curve. */
  public double xOf(int step) {
    return xBetween(step);
  }

  /** The place of a time that may lie between two points of a curve. */
  public double xBetween(double step) {
    return left + step * ((right - left) / STEPS);
  }

  /** The place of a point at {@code height}, the share of the plot height; 1 is the top. */
  public double yOf(double height) {
    return bottom - height * (bottom - top);
  }
}
