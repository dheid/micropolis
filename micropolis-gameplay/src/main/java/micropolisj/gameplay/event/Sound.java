// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.event;

/**
 * Enumerates the various sounds that the city may produce. The engine is not responsible for
 * actually playing the sound. That task belongs to the front-end (i.e. the user interface).
 */
public enum Sound {
  EXPLOSION_LOW,
  EXPLOSION_HIGH,
  EXPLOSION_BOTH,
  UHUH,
  SORRY,
  BUILD,
  BULLDOZE,
  HONKHONK_LOW,
  HONKHONK_MED,
  HONKHONK_HIGH,
  HONKHONK_HI,
  SIREN,
  HEAVYTRAFFIC,
  MONSTER
}
