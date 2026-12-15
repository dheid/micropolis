// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.setting;

/**
 * How tile and sprite images are interpolated when they are scaled from their native size to the
 * current zoom size.
 */
public enum InterpolationMode {
  /** Smooth (bilinear) scaling whenever the image is actually scaled. This is the default. */
  BILINEAR,

  /** Nearest-neighbour scaling, preserving the blocky pixel-art look. */
  NEAREST_NEIGHBOR
}
