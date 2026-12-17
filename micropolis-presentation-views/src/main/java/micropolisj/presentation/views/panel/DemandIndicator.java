// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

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
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.subsystem.platform.PixelArt;
import micropolisj.subsystem.platform.Spacing;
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
  private @Nullable DemandView demand;
  private @Nullable CityEventSource events;

  private static BufferedImage loadImage() {
    URL iconUrl = DemandIndicator.class.getResource("/game-images/icons/demandg.png");
    Image refImage = new ImageIcon(iconUrl).getImage();

    BufferedImage bi =
        new BufferedImage(
            refImage.getWidth(null), refImage.getHeight(null), BufferedImage.TYPE_INT_RGB);
    Graphics2D gr = bi.createGraphics();
    gr.drawImage(refImage, 0, 0, null);

    return bi;
  }

  public void setCity(DemandView newDemand, CityEventSource newEvents) {
    if (events != null) { // old city
      events.unsubscribe(this);
    }

    demand = newDemand;
    events = newEvents;

    if (events != null) { // new city
      events.subscribe(this);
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
    gr.drawImage(BACKGROUND_IMAGE, 0, 0, null);

    if (demand != null) {
      int resValve = demand.getResValve();
      // only the residential bar is limited, as in the original
      int resLength = Math.max(-MAX_LENGTH, Math.min(-(resValve / 100), MAX_LENGTH));
      drawBar(gr, RES_LEFT, resValve, resLength, "Micropolis.demand.residential");

      int comValve = demand.getComValve();
      drawBar(gr, COM_LEFT, comValve, -(comValve / 100), "Micropolis.demand.commercial");

      int indValve = demand.getIndValve();
      drawBar(gr, IND_LEFT, indValve, -(indValve / 100), "Micropolis.demand.industrial");
    }
    gr.dispose();
  }

  /** Draws a bar from the edge of the sign of the valve, upwards for a negative length. */
  private static void drawBar(Graphics2D gr, int left, int valve, int length, String colorKey) {
    if (length == 0) {
      return;
    }
    int start = valve <= 0 ? LOWER_EDGE : UPPER_EDGE;
    Shape bar = new Rectangle(left, Math.min(start, start + length), BAR_WIDTH, Math.abs(length));
    gr.setColor(UIManager.getColor(colorKey));
    gr.fill(bar);
    gr.setColor(UIManager.getColor("Micropolis.demand.outline"));
    gr.draw(bar);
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
