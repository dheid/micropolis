// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

/** Read access to the demand for new zones. */
public interface DemandView {

  /** The highest residential valve. */
  int MAX_RES_VALVE = 2000;

  /** Between -2000 and 2000. */
  int getResValve();

  /** Between -1500 and 1500. */
  int getComValve();

  /** Between -1500 and 1500. */
  int getIndValve();

  /** Residents demand a stadium, which caps the residential valve at 0. */
  boolean isResCap();

  /** Commerce demands an airport, which caps the commercial valve at 0. */
  boolean isComCap();

  /** Industry demands a seaport, which caps the industrial valve at 0. */
  boolean isIndCap();

  /** The population as of the last update of the valves. */
  int getTotalPopulation();
}
