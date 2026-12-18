// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.statistics.HistoryView;
import micropolisj.gameplay.view.CityEventSource;

/**
 * The state of the graphs, whatever draws them: the range, the curves that are switched on and the
 * history of the city. It tells its listeners when one of them or the census changes. Call it on
 * the UI thread only, like the views that listen to it.
 */
public final class GraphBoard {
  private final Set<GraphData> selected = EnumSet.of(GraphData.MONEY, GraphData.POLLUTION);
  private final List<Runnable> listeners = new ArrayList<>();
  private final CensusListener census = new CensusListener(this::notifyListeners);
  private HistoryView history;
  private CityEventSource events;
  private TimePeriod period = TimePeriod.TEN_YEARS;

  public GraphBoard(HistoryView history, CityEventSource events) {
    this.history = Preconditions.checkNotNull(history);
    this.events = Preconditions.checkNotNull(events);
    events.subscribe(census);
  }

  /** Shows the history of another city and lets go of the previous one. */
  public void showCity(HistoryView nextHistory, CityEventSource nextEvents) {
    events.unsubscribe(census);
    history = Preconditions.checkNotNull(nextHistory);
    events = Preconditions.checkNotNull(nextEvents);
    events.subscribe(census);
    notifyListeners();
  }

  /** Stops listening to the city, for a board that is discarded while the city goes on. */
  public void close() {
    events.unsubscribe(census);
  }

  public void setPeriod(TimePeriod next) {
    period = Preconditions.checkNotNull(next);
    notifyListeners();
  }

  /** Switches the curve of {@code data} on or off. */
  public void toggle(GraphData data) {
    if (!selected.remove(data)) {
      selected.add(data);
    }
    notifyListeners();
  }

  /** What the graphs show now. */
  public GraphView view() {
    return GraphPlot.plot(history, period, selected);
  }

  /** Has {@code listener} called whenever {@link #view()} may have changed; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void notifyListeners() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
