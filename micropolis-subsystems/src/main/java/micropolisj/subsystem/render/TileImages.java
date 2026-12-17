// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileSpec.generateTileNames;

import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.swing.ImageIcon;
import lombok.Getter;
import micropolisj.foundation.map.TileRecipe;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.view.SpriteKind;
import org.jspecify.annotations.Nullable;

/** Images of the tiles, scaled to one tile size. */
public final class TileImages {

  private static final int STD_SIZE = 16;
  private static final Map<TileCacheKey, TileImages> SAVED_INSTANCES = new HashMap<>();
  @Getter private final int tileWidth;
  @Getter private final int tileHeight;
  private final InterpolationMode interpolationMode;
  private final BufferedImage[] images;
  private final @Nullable BufferedImage[] previewImages;
  private Map<SpriteKind, Map<Integer, Image>> spriteImages;

  private TileImages(int size, InterpolationMode interpolationMode) {
    tileWidth = size;
    tileHeight = size;
    this.interpolationMode = interpolationMode;

    images = loadTileImages();
    previewImages = new BufferedImage[images.length];
    loadSpriteImages();
  }

  /**
   * Returns tile images scaled from the native 16-pixel tiles to {@code size} pixels using {@code
   * interpolationMode}. Scaling happens once, here, when the images are created; painting later
   * draws them 1:1, so interpolation adds no per-frame cost on large maps. Each returned tile is
   * exactly {@code size} x {@code size} pixels and tiles are painted at {@code x * size}, so
   * neighbouring tiles abut exactly and cannot show seams.
   */
  public static TileImages getInstance(int size, InterpolationMode interpolationMode) {
    checkNotNull(interpolationMode, "interpolationMode");
    TileCacheKey key = new TileCacheKey(size, interpolationMode);
    return SAVED_INSTANCES.computeIfAbsent(
        key, k -> new TileImages(k.size(), k.interpolationMode()));
  }

  /** Returns the layers of a tile in drawing order, the bottom layer first. */
  private static List<FrameSpec> parseLayers(TileSpec spec) {
    List<FrameSpec> layers = new ArrayList<>();

    for (String layer : spec.getImages()) {
      layers.add(FrameSpec.parse(layer));
    }
    return layers;
  }

  public BufferedImage getTileImage(int cell) {
    return images[tileNumber(cell)];
  }

  /**
   * Returns the ghost of a tile that is only planned: gray and partly transparent, so that the tile
   * built there shows through. Each ghost is made once.
   */
  BufferedImage getPreviewImage(int cell) {
    int tile = tileNumber(cell);
    BufferedImage preview = previewImages[tile];
    if (preview == null) {
      preview = GhostImage.from(images[tile]);
      previewImages[tile] = preview;
    }
    return preview;
  }

  private int tileNumber(int cell) {
    return (cell & LOMASK) % images.length;
  }

  private BufferedImage[] loadTileImages() {
    Properties recipe = TileRecipe.load();
    String[] tileNames = generateTileNames(recipe);
    List<FrameSpec> dirt = parseLayers(tileSpec(DIRT, tileNames, recipe));
    BufferedImage[] images = new BufferedImage[tileNames.length];
    for (int tileNumber = 0; tileNumber < tileNames.length; tileNumber++) {
      List<FrameSpec> layers = parseLayers(tileSpec(tileNumber, tileNames, recipe));
      // some tiles are defined without an image; the simulation can still create them
      images[tileNumber] = drawLayers(layers.isEmpty() ? dirt : layers);
    }
    return images;
  }

  private static TileSpec tileSpec(int tileNumber, String[] tileNames, Properties recipe) {
    String tileName = tileNames[tileNumber];
    return TileSpec.parse(tileNumber, tileName, checkNotNull(recipe.getProperty(tileName)), recipe);
  }

  private BufferedImage drawLayers(List<FrameSpec> layers) {
    // ARGB keeps the alpha channel of the source tiles; an opaque image renders
    // transparent pixels black on some platforms (e.g. Windows Direct3D pipeline)
    BufferedImage bi = new BufferedImage(tileWidth, tileHeight, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gr = bi.createGraphics();
    InterpolationHints.apply(interpolationMode, gr, STD_SIZE, tileWidth);
    for (FrameSpec layer : layers) {
      gr.drawImage(
          layer.image().getImage(),
          0,
          0,
          tileWidth,
          tileHeight,
          layer.offsetX(),
          layer.offsetY(),
          (layer.offsetX() + STD_SIZE),
          (layer.offsetY() + STD_SIZE),
          null);
    }
    gr.dispose();
    return bi;
  }

  public @Nullable Image getSpriteImage(SpriteKind kind, int frameNumber) {
    return checkNotNull(spriteImages.get(kind), kind.name()).get(frameNumber);
  }

  private void loadSpriteImages() {
    spriteImages = new EnumMap<>(SpriteKind.class);
    for (SpriteKind kind : SpriteKind.values()) {
      spriteImages.put(kind, loadSpriteFrames(kind));
    }
  }

  private Map<Integer, Image> loadSpriteFrames(SpriteKind kind) {
    Map<Integer, Image> frames = new HashMap<>();
    for (int i = 0; i < kind.getNumFrames(); i++) {
      Image img = loadSpriteImage(kind, i);
      if (img != null) {
        frames.put(i, img);
      }
    }
    return frames;
  }

  private @Nullable Image loadSpriteImage(SpriteKind kind, int frameNo) {
    String resourceName = "/game-images/sprites/obj" + kind.getObjectId() + "-" + frameNo;

    // first, try to load specific size image
    URL iconUrl =
        TileImages.class.getResource(resourceName + "_" + tileWidth + "x" + tileHeight + ".png");
    if (iconUrl != null) {
      return new ImageIcon(iconUrl).getImage();
    }

    iconUrl = TileImages.class.getResource(resourceName + ".png");
    if (iconUrl == null) {
      return null;
    }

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
    InterpolationHints.apply(interpolationMode, gr, ii.getIconWidth(), destWidth);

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
}
