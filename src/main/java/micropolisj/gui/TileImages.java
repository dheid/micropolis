// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import static micropolisj.engine.TileConstants.LOMASK;
import static micropolisj.engine.TileSpec.generateTileNames;

import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import javax.swing.ImageIcon;
import micropolisj.engine.SpriteKind;
import micropolisj.engine.TileSpec;

public class TileImages {

  private static final int STD_SIZE = 16;
  private static final Map<CacheKey, TileImages> savedInstances = new HashMap<>();
  private final int tileWidth;
  private final int tileHeight;
  private final InterpolationMode interpolationMode;
  private final BufferedImage[] images;
  private Map<SpriteKind, Map<Integer, Image>> spriteImages;

  private record CacheKey(int size, InterpolationMode interpolationMode) {}

  private TileImages(int size, InterpolationMode interpolationMode) {
    tileWidth = size;
    tileHeight = size;
    this.interpolationMode = interpolationMode;

    images = loadTileImages();
    loadSpriteImages();
  }

  /**
   * Returns tile images scaled with nearest-neighbour interpolation. Kept for callers that do not
   * scale the main map (for example the 3-pixel minimap in {@code OverlayMapView}).
   */
  public static TileImages getInstance(int size) {
    return getInstance(size, InterpolationMode.NEAREST_NEIGHBOR);
  }

  /**
   * Returns tile images scaled from the native 16-pixel tiles to {@code size} pixels using {@code
   * interpolationMode}. Scaling happens once, here, when the images are created; painting later
   * draws them 1:1, so interpolation adds no per-frame cost on large maps. Each returned tile is
   * exactly {@code size} x {@code size} pixels and tiles are painted at {@code x * size}, so
   * neighbouring tiles abut exactly and cannot show seams.
   */
  public static TileImages getInstance(int size, InterpolationMode interpolationMode) {
    Objects.requireNonNull(interpolationMode, "interpolationMode");
    CacheKey key = new CacheKey(size, interpolationMode);
    if (!savedInstances.containsKey(key)) {
      savedInstances.put(key, new TileImages(size, interpolationMode));
    }
    return savedInstances.get(key);
  }

  private static FrameSpec parseFrameSpec(TileSpec spec) {
    FrameSpec result = null;

    for (String layerStr : spec.getImages()) {

      FrameSpec rv = new FrameSpec();
      result = rv;

      String[] parts = layerStr.split("@", 2);
      rv.setImage(loadImage(parts[0]));

      if (parts.length >= 2) {
        String offsetInfo = parts[1];
        parts = offsetInfo.split(",");
        if (parts.length >= 1) {
          rv.setOffsetX(Integer.parseInt(parts[0]));
        }
        if (parts.length >= 2) {
          rv.setOffsetY(Integer.parseInt(parts[1]));
        }
      } // endif something given after '@' in image specifier
    } // end foreach layer in image specification

    return result;
  }

  private static SourceImage loadImage(String fileName) {
    URL pngFile = TileImages.class.getResource("/graphics/" + fileName + ".png");
    ImageIcon ii = new ImageIcon(pngFile);
    return new SourceImage(ii.getImage());
  }

  public BufferedImage getTileImage(int cell) {
    int tile = (cell & LOMASK) % images.length;
    return images[tile];
  }

  private BufferedImage[] loadTileImages() {

    Properties recipe = new Properties();
    try (InputStream recipeFile = TileImages.class.getResourceAsStream("/graphics/tiles.rc")) {
      recipe.load(new InputStreamReader(recipeFile, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException("Could not load tiles recipe file tiles.rc", e);
    }

    String[] tileNames = generateTileNames(recipe);
    int ntiles = tileNames.length;
    BufferedImage[] images = new BufferedImage[ntiles];

    for (int tileNumber = 0; tileNumber < ntiles; tileNumber++) {

      // ARGB keeps the alpha channel of the source tiles; an opaque image renders
      // transparent pixels black on some platforms (e.g. Windows Direct3D pipeline)
      BufferedImage bi = new BufferedImage(tileWidth, tileHeight, BufferedImage.TYPE_INT_ARGB);
      Graphics2D gr = bi.createGraphics();
      interpolationMode.applyTo(gr, STD_SIZE, tileWidth);

      String tileName = tileNames[tileNumber];
      String rawSpec = recipe.getProperty(tileName);
      assert rawSpec != null;

      TileSpec tileSpec = TileSpec.parse(tileNumber, tileName, rawSpec, recipe);
      FrameSpec ref = parseFrameSpec(tileSpec);
      if (ref == null) {
        // tile is defined, but it has no images
        continue;
      }

      SourceImage sourceImg = ref.getImage();
      gr.drawImage(
          sourceImg.getImage(),
          0,
          0,
          tileWidth,
          tileHeight,
          ref.getOffsetX(),
          ref.getOffsetY(),
          (ref.getOffsetX() + STD_SIZE),
          (ref.getOffsetY() + STD_SIZE),
          null);
      gr.dispose();

      images[tileNumber] = bi;
    }
    return images;
  }

  public Image getSpriteImage(SpriteKind kind, int frameNumber) {
    return spriteImages.get(kind).get(frameNumber);
  }

  private void loadSpriteImages() {
    spriteImages = new EnumMap<>(SpriteKind.class);
    for (SpriteKind kind : SpriteKind.values()) {
      Map<Integer, Image> imgs = new HashMap<>();
      for (int i = 0; i < kind.numFrames; i++) {
        Image img = loadSpriteImage(kind, i);
        if (img != null) {
          imgs.put(i, img);
        }
      }
      spriteImages.put(kind, imgs);
    }
  }

  private Image loadSpriteImage(SpriteKind kind, int frameNo) {
    String resourceName = "/obj" + kind.objectId + "-" + frameNo;

    // first, try to load specific size image
    URL iconUrl =
        TileImages.class.getResource(resourceName + "_" + tileWidth + "x" + tileHeight + ".png");
    if (iconUrl != null) {
      return new ImageIcon(iconUrl).getImage();
    }

    iconUrl = TileImages.class.getResource(resourceName + ".png");
    if (iconUrl == null) return null;

    if (tileWidth == 16 && tileHeight == 16) {
      return new ImageIcon(iconUrl).getImage();
    }

    // scale the image ourselves
    ImageIcon ii = new ImageIcon(iconUrl);
    int destWidth = ii.getIconWidth() * tileWidth / 16;
    int destHeight = ii.getIconHeight() * tileHeight / 16;

    BufferedImage bi;
    if (GraphicsEnvironment.isHeadless()) {
      // no screen device exists (tests, servers), so a plain ARGB image is the best fit
      bi = new BufferedImage(destWidth, destHeight, BufferedImage.TYPE_INT_ARGB);
    } else {
      GraphicsDevice dev =
          GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
      GraphicsConfiguration conf = dev.getDefaultConfiguration();
      bi = conf.createCompatibleImage(destWidth, destHeight, Transparency.TRANSLUCENT);
    }
    Graphics2D gr = bi.createGraphics();
    interpolationMode.applyTo(gr, ii.getIconWidth(), destWidth);

    gr.drawImage(
        ii.getImage(),
        0,
        0,
        destWidth,
        destHeight,
        0,
        0,
        ii.getIconWidth(),
        ii.getIconHeight(),
        null);
    gr.dispose();
    return bi;
  }

  public int getTileWidth() {
    return tileWidth;
  }

  public int getTileHeight() {
    return tileHeight;
  }
}
