// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import micropolisj.gameplay.statistics.HistoryView;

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
  };

  public abstract int[] series(HistoryView history);
}
