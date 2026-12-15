// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * How tile and sprite images are interpolated when they are scaled from their native size to the
 * current zoom size.
 */
public enum InterpolationMode {
  /** Smooth (bilinear) scaling whenever the image is actually scaled. This is the default. */
  BILINEAR,

  /** Nearest-neighbour scaling, preserving the blocky pixel-art look. */
  NEAREST_NEIGHBOR;

  /**
   * Returns the value for {@link RenderingHints#KEY_INTERPOLATION} for scaling an image of {@code
   * sourceSize} pixels to {@code destSize} pixels.
   *
   * <p>Bilinear interpolation is only used when the size changes; at the native size nearest
   * neighbour is a no-op and avoids needless blurring and filtering cost.
   */
  public Object renderingHintValue(int sourceSize, int destSize) {
    checkArgument(sourceSize > 0, "sourceSize must be positive: %s", sourceSize);
    checkArgument(destSize > 0, "destSize must be positive: %s", destSize);
    if (this == BILINEAR && sourceSize != destSize) {
      return RenderingHints.VALUE_INTERPOLATION_BILINEAR;
    }
    return RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
  }

  /** Sets {@link RenderingHints#KEY_INTERPOLATION} on {@code graphics} for the given scaling. */
  public void applyTo(Graphics2D graphics, int sourceSize, int destSize) {
    checkNotNull(graphics, "graphics");
    graphics.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, renderingHintValue(sourceSize, destSize));
  }
}
