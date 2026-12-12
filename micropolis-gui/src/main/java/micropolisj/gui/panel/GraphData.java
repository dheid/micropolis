// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.panel;

import micropolisj.engine.Micropolis;

enum GraphData {
  RESPOP {
    @Override
    int[] series(Micropolis engine) {
      return engine.getHistory().getRes();
    }
  },
  COMPOP {
    @Override
    int[] series(Micropolis engine) {
      return engine.getHistory().getCom();
    }
  },
  INDPOP {
    @Override
    int[] series(Micropolis engine) {
      return engine.getHistory().getInd();
    }
  },
  MONEY {
    @Override
    int[] series(Micropolis engine) {
      return engine.getHistory().getMoney();
    }
  },
  CRIME {
    @Override
    int[] series(Micropolis engine) {
      return engine.getHistory().getCrime();
    }
  },
  POLLUTION {
    @Override
    int[] series(Micropolis engine) {
      return engine.getHistory().getPollution();
    }
  };

  abstract int[] series(Micropolis engine);
}
