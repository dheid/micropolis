// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.panel;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import micropolisj.engine.Micropolis;
import micropolisj.gui.platform.ThemeLineBorder;

final class GraphArea extends JComponent {
  private static final int LEFT_MARGIN = 4;
  private static final int RIGHT_MARGIN = 4;
  private static final int TOP_MARGIN = 2;
  private static final int BOTTOM_MARGIN = 2;
  private static final int LEGEND_PADDING = 6;
  private final transient Supplier<Micropolis> city;
  private final transient BooleanSupplier oneTwentyYears;
  private final Map<GraphData, JToggleButton> dataBtns;

  GraphArea(
      Supplier<Micropolis> city,
      BooleanSupplier oneTwentyYears,
      Map<GraphData, JToggleButton> dataBtns) {
    super();
    this.city = city;
    this.oneTwentyYears = oneTwentyYears;
    this.dataBtns = dataBtns;
    setBorder(ThemeLineBorder.hairline());
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D gr = (Graphics2D) g;
    FontMetrics fm = gr.getFontMetrics();

    gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    gr.setColor(UIManager.getColor("Micropolis.graph.background"));
    gr.fill(gr.getClipBounds());

    // determine length of longest label
    int maxLabelWidth = 0;
    for (GraphData gd : GraphData.values()) {
      String labelStr = STRINGS.getString("graph_label." + gd.name());
      int adv = fm.stringWidth(labelStr);
      if (adv > maxLabelWidth) {
        maxLabelWidth = adv;
      }
    }

    int leftEdge = getInsets().left + LEFT_MARGIN;
    int topEdge = getInsets().top + TOP_MARGIN + fm.getHeight() * 2;
    int bottomEdge = getHeight() - getInsets().bottom - getInsets().top - BOTTOM_MARGIN;
    int rightEdge =
        getWidth()
            - getInsets().right
            - getInsets().left
            - RIGHT_MARGIN
            - maxLabelWidth
            - LEGEND_PADDING;

    // draw graph lower, upper borders
    gr.setColor(UIManager.getColor("Micropolis.graph.axis"));
    gr.drawLine(leftEdge, topEdge, rightEdge, topEdge);
    gr.drawLine(leftEdge, bottomEdge, rightEdge, bottomEdge);

    // draw vertical bars and label the dates
    boolean isOneTwenty = oneTwentyYears.getAsBoolean();
    Micropolis engine = city.get();
    int unitPeriod = isOneTwenty ? 12 * Micropolis.CENSUSRATE : Micropolis.CENSUSRATE;
    int hashPeriod = isOneTwenty ? 10 * unitPeriod : 12 * unitPeriod;
    int startTime = (engine.getHistory().getCityTime() / unitPeriod - 119) * unitPeriod;

    double xInterval = (rightEdge - leftEdge) / 120.0;
    for (int i = 0; i < 120; i++) {
      int t = startTime + i * unitPeriod; // t might be negative
      if (t % hashPeriod == 0) {
        // year
        int year = 1900 + t / (12 * Micropolis.CENSUSRATE);
        int numHashes = t / hashPeriod;
        int x = (int) Math.round(leftEdge + i * xInterval);
        int y =
            getInsets().top
                + TOP_MARGIN
                + (numHashes % 2 == 0 ? fm.getHeight() : 0)
                + fm.getAscent();
        gr.drawString(Integer.toString(year), x, y);
        gr.drawLine(x, topEdge, x, bottomEdge);
      }
    }

    int history = isOneTwenty ? 239 : 119;
    Curve[] curves = new Curve[dataBtns.size()];
    int curveCount = 0;
    double scale = Math.max(256.0, getHistoryMax());
    for (Map.Entry<GraphData, JToggleButton> button : dataBtns.entrySet()) {
      if (button.getValue().isSelected()) {
        GraphData gd = button.getKey();

        Path2D.Double path = new Path2D.Double();
        for (int i = 0; i < 120; i++) {
          double xp = leftEdge + i * xInterval;
          double yp = bottomEdge - gd.series(engine)[history - i] * (bottomEdge - topEdge) / scale;
          if (i == 0) {
            path.moveTo(xp, yp);
          } else {
            path.lineTo(xp, yp);
          }
        }
        curves[curveCount] = new Curve(gd, path);
        curveCount++;
      }
    }

    Arrays.sort(
        curves,
        0,
        curveCount,
        (a, b) -> {
          double y0 = a.path().getCurrentPoint().getY();
          double y1 = b.path().getCurrentPoint().getY();
          return Double.compare(y1, y0);
        });

    int lbottom = bottomEdge;
    for (int i = 0; i < curveCount; i++) {
      GraphData gd = curves[i].graph();
      String labelStr = STRINGS.getString("graph_label." + gd.name());
      Color col = UIManager.getColor("Micropolis.graph." + gd.name());
      Path2D.Double path = curves[i].path();

      gr.setColor(col);
      gr.setStroke(new BasicStroke(2));
      gr.draw(path);

      int x = rightEdge + LEGEND_PADDING;
      int y = (int) Math.round(path.getCurrentPoint().getY() + fm.getAscent() / 2.0);
      y = Math.min(lbottom, y);
      lbottom = y - fm.getAscent();

      gr.setColor(col);
      gr.drawString(labelStr, x - 1, y);
      gr.drawString(labelStr, x, y - 1);

      gr.setColor(UIManager.getColor("Micropolis.graph.foreground"));
      gr.drawString(labelStr, x, y);
    }
  }

  private int getHistoryMax() {
    Micropolis engine = city.get();
    int max = 0;
    for (GraphData g : GraphData.values()) {
      for (int pos = 0; pos < 240; pos++) {
        max = Math.max(max, g.series(engine)[pos]);
      }
    }
    return max;
  }
}
