// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import java.util.List;
import lombok.With;

/**
 * Everything a graph shows.
 *
 * @param period the range that is shown
 * @param selected the data whose buttons are pressed, in the order of {@link GraphData}
 * @param available the data whose buttons are offered, in the order of {@link GraphData}
 * @param years the labeled years of the time axis
 * @param curves the curves of {@code selected}, the one ending lowest first
 * @param historyTooShort whether the range holds too little history for a curve to show a course
 * @param moments the moments of the chronicle within the range, oldest first; none in the classic
 *     mode
 * @param housingShortage whether the texts of the moments speak of a housing shortage
 */
public record GraphView(
    TimePeriod period,
    List<GraphData> selected,
    List<GraphData> available,
    List<YearMark> years,
    List<GraphCurve> curves,
    boolean historyTooShort,
    List<GraphMoment> moments,
    @With boolean housingShortage) {
  public GraphView {
    selected = List.copyOf(selected);
    available = List.copyOf(available);
    years = List.copyOf(years);
    curves = List.copyOf(curves);
    moments = List.copyOf(moments);
  }
}
