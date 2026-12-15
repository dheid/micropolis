// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import micropolisj.gameplay.statistics.History;
import micropolisj.gameplay.statistics.HistoryView;
import micropolisj.presentation.client.graph.GraphData;
import micropolisj.presentation.client.graph.PlotArea;
import micropolisj.subsystem.platform.ThemeLineBorder;

final class GraphArea extends JComponent {
  private static final int LEFT_MARGIN = 4;
  private static final int RIGHT_MARGIN = 4;
  private static final int TOP_MARGIN = 2;
  private static final int BOTTOM_MARGIN = 2;
  private static final int LEGEND_PADDING = 6;
  private static final Stroke CURVE_STROKE = new BasicStroke(2);
  private final transient Supplier<HistoryView> histories;
  private final transient BooleanSupplier oneTwentyYears;
  private final Map<GraphData, JToggleButton> dataBtns;

  GraphArea(
      Supplier<HistoryView> histories,
      BooleanSupplier oneTwentyYears,
      Map<GraphData, JToggleButton> dataBtns) {
    super();
    this.histories = histories;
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

    PlotArea area = plotArea(fm);
    // draw graph lower, upper borders
    gr.setColor(UIManager.getColor("Micropolis.graph.axis"));
    gr.drawLine(area.left(), area.top(), area.right(), area.top());
    gr.drawLine(area.left(), area.bottom(), area.right(), area.bottom());

    boolean isOneTwenty = oneTwentyYears.getAsBoolean();
    drawYears(gr, area, isOneTwenty);
    drawCurves(gr, area, curves(area, isOneTwenty));
  }

  private PlotArea plotArea(FontMetrics fm) {
    // the legend needs room for the longest label
    int maxLabelWidth =
        Arrays.stream(GraphData.values())
            .mapToInt(data -> fm.stringWidth(label(data)))
            .max()
            .orElse(0);
    Insets insets = getInsets();
    return new PlotArea(
        insets.left + LEFT_MARGIN,
        insets.top + TOP_MARGIN + fm.getHeight() * 2,
        getWidth() - insets.right - insets.left - RIGHT_MARGIN - maxLabelWidth - LEGEND_PADDING,
        getHeight() - insets.bottom - insets.top - BOTTOM_MARGIN);
  }

  private static String label(GraphData data) {
    return STRINGS.getString("graph_label." + data.name());
  }

  /** Draws the vertical bars and labels the dates. */
  private void drawYears(Graphics2D gr, PlotArea area, boolean isOneTwenty) {
    FontMetrics fm = gr.getFontMetrics();
    HistoryView shown = histories.get();
    int unitPeriod = unitPeriod(isOneTwenty);
    int hashPeriod = isOneTwenty ? 10 * unitPeriod : 12 * unitPeriod;
    int startTime = (shown.getCityTime() / unitPeriod - 119) * unitPeriod;

    for (int i = 0; i < 120; i++) {
      int t = startTime + i * unitPeriod; // t might be negative
      if (t % hashPeriod == 0) {
        // year
        int year = 1900 + t / (12 * History.WEEKS_PER_CENSUS);
        int numHashes = t / hashPeriod;
        int x = (int) Math.round(area.xOf(i));
        int y =
            getInsets().top
                + TOP_MARGIN
                + (numHashes % 2 == 0 ? fm.getHeight() : 0)
                + fm.getAscent();
        gr.drawString(Integer.toString(year), x, y);
        gr.drawLine(x, area.top(), x, area.bottom());
      }
    }
  }

  private static int unitPeriod(boolean isOneTwenty) {
    return isOneTwenty ? 12 * History.WEEKS_PER_CENSUS : History.WEEKS_PER_CENSUS;
  }

  /** The curves of the chosen data, the one ending lowest first. */
  private List<Curve> curves(PlotArea area, boolean isOneTwenty) {
    int history = isOneTwenty ? 239 : 119;
    double scale = Math.max(256.0, getHistoryMax());
    return dataBtns.entrySet().stream()
        .filter(button -> button.getValue().isSelected())
        .map(button -> curve(button.getKey(), area, history, scale))
        .sorted(
            Comparator.comparingDouble((Curve curve) -> curve.path().getCurrentPoint().getY())
                .reversed())
        .toList();
  }

  private Curve curve(GraphData data, PlotArea area, int history, double scale) {
    int[] series = data.series(histories.get());
    Path2D.Double path = new Path2D.Double();
    for (int i = 0; i < 120; i++) {
      double xp = area.xOf(i);
      double yp = area.bottom() - series[history - i] * (area.bottom() - area.top()) / scale;
      if (i == 0) {
        path.moveTo(xp, yp);
      } else {
        path.lineTo(xp, yp);
      }
    }
    return new Curve(data, path);
  }

  private static void drawCurves(Graphics2D gr, PlotArea area, List<Curve> curves) {
    FontMetrics fm = gr.getFontMetrics();
    int lbottom = area.bottom();
    for (Curve curve : curves) {
      String labelStr = label(curve.graph());
      Color col = UIManager.getColor("Micropolis.graph." + curve.graph().name());

      gr.setColor(col);
      gr.setStroke(CURVE_STROKE);
      gr.draw(curve.path());

      int x = area.right() + LEGEND_PADDING;
      int y = (int) Math.round(curve.path().getCurrentPoint().getY() + fm.getAscent() / 2.0);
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
    HistoryView shown = histories.get();
    int max = 0;
    for (GraphData g : GraphData.values()) {
      int[] series = g.series(shown);
      for (int pos = 0; pos < 240; pos++) {
        max = Math.max(max, series[pos]);
      }
    }
    return max;
  }
}
