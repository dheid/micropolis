// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import micropolisj.gameplay.statistics.HistoryView;

/**
 * What a curve of the graphs shows; {@link #TRAFFIC} and {@link #POWER} only for a city in the
 * modern mode.
 */
public enum GraphData {
  RESPOP {
    @Override
    public int[] series(HistoryView history) {
      return history.getRes();
    }
  },
  COMPOP {
    @Override
    public int[] series(HistoryView history) {
      return history.getCom();
    }
  },
  INDPOP {
    @Override
    public int[] series(HistoryView history) {
      return history.getInd();
    }
  },
  MONEY {
    @Override
    public int[] series(HistoryView history) {
      return history.getMoney();
    }
  },
  CRIME {
    @Override
    public int[] series(HistoryView history) {
      return history.getCrime();
    }
  },
  POLLUTION {
    @Override
    public int[] series(HistoryView history) {
      return history.getPollution();
    }
  },
  TRAFFIC {
    @Override
    public int[] series(HistoryView history) {
      return history.getTraffic();
    }
  },
  POWER {
    @Override
    public int[] series(HistoryView history) {
      return history.getPower();
    }
  };

  private static final double PERCENT_HEIGHT = 100;

  public abstract int[] series(HistoryView history);

  /** Whether the curve exists only for a city in the modern mode. */
  public boolean isModernOnly() {
    return this == TRAFFIC || this == POWER;
  }

  /** The value at the top of the plot: the {@code shared} scale, unless the series is a percent. */
  double fullHeight(double shared) {
    return this == POWER ? PERCENT_HEIGHT : shared;
  }
}
