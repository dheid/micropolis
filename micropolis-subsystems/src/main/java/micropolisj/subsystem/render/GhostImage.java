// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import java.awt.image.BufferedImage;

/**
 * The ghost of a tile image: gray and partly transparent, so that what lies below shows through.
 */
final class GhostImage {
  private static final int OPACITY = 0xA0;

  private GhostImage() {}

  static BufferedImage from(BufferedImage image) {
    int width = image.getWidth();
    int height = image.getHeight();
    int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
    for (int i = 0; i < pixels.length; i++) {
      pixels[i] = ghostPixel(pixels[i]);
    }
    BufferedImage ghost = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    ghost.setRGB(0, 0, width, height, pixels, 0, width);
    return ghost;
  }

  private static int ghostPixel(int argb) {
    int red = argb >> 16 & 0xFF;
    int green = argb >> 8 & 0xFF;
    int blue = argb & 0xFF;
    // luma of ITU-R BT.601, the brightness the eye sees
    int gray = (299 * red + 587 * green + 114 * blue) / 1000;
    int alpha = (argb >>> 24) * OPACITY / 0xFF;
    return alpha << 24 | gray << 16 | gray << 8 | gray;
  }
}
