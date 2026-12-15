// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import micropolisj.gameplay.statistics.HistoryView;

enum GraphData {
  RESPOP {
    @Override
    int[] series(HistoryView history) {
      return history.getRes();
    }
  },
  COMPOP {
    @Override
    int[] series(HistoryView history) {
      return history.getCom();
    }
  },
  INDPOP {
    @Override
    int[] series(HistoryView history) {
      return history.getInd();
    }
  },
  MONEY {
    @Override
    int[] series(HistoryView history) {
      return history.getMoney();
    }
  },
  CRIME {
    @Override
    int[] series(HistoryView history) {
      return history.getCrime();
    }
  },
  POLLUTION {
    @Override
    int[] series(HistoryView history) {
      return history.getPollution();
    }
  };

  abstract int[] series(HistoryView history);
}
