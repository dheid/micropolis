// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.panel;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.UIManager;
import micropolisj.engine.CityListener;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.gui.platform.PixelArt;
import micropolisj.gui.platform.Spacing;
import micropolisj.gui.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Bar chart of the demand for residential, commercial and industrial zones. */
public class DemandIndicator extends JComponent implements CityListener {
  private static final BufferedImage BACKGROUND_IMAGE = loadImage();
  private static final int UPPER_EDGE = 19;
  private static final int LOWER_EDGE = 28;
  private static final int MAX_LENGTH = 16;
  private static final int RES_LEFT = 8;
  private static final int COM_LEFT = 17;
  private static final int IND_LEFT = 26;
  private static final int BAR_WIDTH = 6;
  private @Nullable Micropolis engine;

  private static BufferedImage loadImage() {
    URL iconUrl = MicropolisDrawingArea.class.getResource("/demandg.png");
    Image refImage = new ImageIcon(iconUrl).getImage();

    BufferedImage bi =
        new BufferedImage(
            refImage.getWidth(null), refImage.getHeight(null), BufferedImage.TYPE_INT_RGB);
    Graphics2D gr = bi.createGraphics();
    gr.drawImage(refImage, 0, 0, null);

    return bi;
  }

  public void setEngine(Micropolis newEngine) {
    if (engine != null) { // old engine
      engine.getCityEvents().removeListener(this);
    }

    engine = newEngine;

    if (engine != null) { // new engine
      engine.getCityEvents().addListener(this);
    }
    repaint();
  }

  private static Dimension enlargedSize() {
    return Spacing.size(BACKGROUND_IMAGE.getWidth(), BACKGROUND_IMAGE.getHeight());
  }

  @Override
  public Dimension getMinimumSize() {
    return enlargedSize();
  }

  @Override
  public Dimension getPreferredSize() {
    return enlargedSize();
  }

  @Override
  public Dimension getMaximumSize() {
    return enlargedSize();
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D gr = PixelArt.graphics(g);
    paintChart(gr);
    gr.dispose();
  }

  private void paintChart(Graphics2D gr) {
    gr.drawImage(BACKGROUND_IMAGE, 0, 0, null);

    if (engine == null) {
      return;
    }

    int resValve = engine.getDemand().getResValve();
    int ry0 = resValve <= 0 ? LOWER_EDGE : UPPER_EDGE;
    int ry1 = ry0 - resValve / 100;

    if (ry1 - ry0 > MAX_LENGTH) {
      ry1 = ry0 + MAX_LENGTH;
    }
    if (ry1 - ry0 < -MAX_LENGTH) {
      ry1 = ry0 - MAX_LENGTH;
    }

    int comValve = engine.getDemand().getComValve();
    int cy0 = comValve <= 0 ? LOWER_EDGE : UPPER_EDGE;
    int cy1 = cy0 - comValve / 100;

    int indValve = engine.getDemand().getIndValve();
    int iy0 = indValve <= 0 ? LOWER_EDGE : UPPER_EDGE;
    int iy1 = iy0 - indValve / 100;

    if (ry0 != ry1) {
      Shape resRect = new Rectangle(RES_LEFT, Math.min(ry0, ry1), BAR_WIDTH, Math.abs(ry1 - ry0));
      gr.setColor(UIManager.getColor("Micropolis.demand.residential"));
      gr.fill(resRect);
      gr.setColor(UIManager.getColor("Micropolis.demand.outline"));
      gr.draw(resRect);
    }

    if (cy0 != cy1) {
      Shape comRect = new Rectangle(COM_LEFT, Math.min(cy0, cy1), BAR_WIDTH, Math.abs(cy1 - cy0));
      gr.setColor(UIManager.getColor("Micropolis.demand.commercial"));
      gr.fill(comRect);
      gr.setColor(UIManager.getColor("Micropolis.demand.outline"));
      gr.draw(comRect);
    }

    if (iy0 != iy1) {
      Shape indRect = new Rectangle(IND_LEFT, Math.min(iy0, iy1), BAR_WIDTH, Math.abs(iy1 - iy0));
      gr.setColor(UIManager.getColor("Micropolis.demand.industrial"));
      gr.fill(indRect);
      gr.setColor(UIManager.getColor("Micropolis.demand.outline"));
      gr.draw(indRect);
    }
  }

  @Override
  public void demandChanged() {
    repaint();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // nothing to do
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // nothing to do
  }

  @Override
  public void fundsChanged() {
    // nothing to do
  }

  @Override
  public void optionsChanged() {
    // nothing to do
  }
}
