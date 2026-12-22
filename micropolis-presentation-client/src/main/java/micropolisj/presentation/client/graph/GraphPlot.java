// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.statistics.History;
import micropolisj.gameplay.statistics.HistoryView;

/** Turns a history into what the graphs draw: the labeled years and the curves. */
final class GraphPlot {
  private static final int POINTS = 120;
  private static final double MINIMUM_SCALE = 256.0;
  private static final int SHORT_END = 119;
  private static final int LONG_END = 239;
  private static final int HISTORY_LENGTH = 240;
  private static final int WEEKS_PER_YEAR = 12 * History.WEEKS_PER_CENSUS;
  private static final int FIRST_YEAR = 1900;
  private static final int DECADE = 10;
  // one entry is a dot, not yet a course
  private static final int MINIMUM_ENTRIES = 2;

  private GraphPlot() {}

  static GraphView plot(
      HistoryView history,
      TimePeriod period,
      Set<GraphData> selected,
      List<GraphData> available,
      boolean isModern) {
    boolean longRange = period == TimePeriod.ONETWENTY_YEARS;
    return new GraphView(
        period,
        List.copyOf(selected),
        available,
        years(history.getCityTime(), longRange),
        curves(history, selected, longRange),
        history.getCityTime() < MINIMUM_ENTRIES * unit(longRange),
        isModern ? moments(history, longRange) : List.of(),
        /* housingShortage= */ false);
  }

  private static List<GraphMoment> moments(HistoryView history, boolean longRange) {
    int unit = unit(longRange);
    // the newest entry of the range, as for the years
    int end = history.getCityTime() / unit * unit;
    return GraphMoments.place(history.getChronicleEntries(), end, POINTS * unit);
  }

  /** The weeks between two entries of the history of a range. */
  private static int unit(boolean longRange) {
    return longRange ? WEEKS_PER_YEAR : History.WEEKS_PER_CENSUS;
  }

  private static List<YearMark> years(int cityTime, boolean longRange) {
    int unit = unit(longRange);
    int markEvery = longRange ? DECADE * unit : WEEKS_PER_YEAR;
    int start = (cityTime / unit - (POINTS - 1)) * unit;
    List<YearMark> marks = new ArrayList<>();
    for (int step = 0; step < POINTS; step++) {
      int time = start + step * unit; // negative before the first year
      if (time % markEvery == 0) {
        marks.add(new YearMark(step, FIRST_YEAR + time / WEEKS_PER_YEAR));
      }
    }
    return marks;
  }

  private static List<GraphCurve> curves(
      HistoryView history, Set<GraphData> selected, boolean longRange) {
    int end = longRange ? LONG_END : SHORT_END;
    double scale = Math.max(MINIMUM_SCALE, largestValue(history));
    return selected.stream()
        .map(data -> curve(history, data, end, scale))
        .sorted(Comparator.comparingDouble(GraphCurve::latest))
        .toList();
  }

  private static GraphCurve curve(HistoryView history, GraphData data, int end, double scale) {
    int[] series = data.series(history);
    List<Double> heights = new ArrayList<>(POINTS);
    for (int step = 0; step < POINTS; step++) {
      heights.add(series[end - step] / data.fullHeight(scale));
    }
    int latest = series[end - (POINTS - 1)];
    return new GraphCurve(data, heights, latest, latest - series[end]);
  }

  private static int largestValue(HistoryView history) {
    int largest = 0;
    for (GraphData data : GraphData.values()) {
      int[] series = data.series(history);
      for (int pos = 0; pos < HISTORY_LENGTH; pos++) {
        largest = Math.max(largest, series[pos]);
      }
    }
    return largest;
  }
}
