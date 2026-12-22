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
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import lombok.Setter;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.HistoryView;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.text.HousingWording;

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
  private BooleanSupplier modern;
  private TimePeriod period = TimePeriod.TEN_YEARS;

  /** The words of the moments about the housing problem of the city shown. */
  @Setter private HousingWording housingWording = HousingWording.costs();

  /**
   * A board of a city whose mode {@code modern} tells each time, because the player can change it;
   * the curves that exist only in the modern mode follow it.
   */
  public GraphBoard(HistoryView history, CityEventSource events, BooleanSupplier modern) {
    this.history = Preconditions.checkNotNull(history);
    this.events = Preconditions.checkNotNull(events);
    this.modern = Preconditions.checkNotNull(modern);
    events.subscribe(census);
  }

  /** A board of a classic city, which has no traffic curve. */
  public GraphBoard(HistoryView history, CityEventSource events) {
    this(history, events, () -> false);
  }

  /** Tells whether the city of {@code settings} plays in the modern mode, asked each time. */
  public static BooleanSupplier modeOf(CitySettings settings) {
    return () -> settings.getOptions().mode() == GameMode.MODERN;
  }

  /** Shows the history of a classic city and lets go of the previous one. */
  public void showCity(HistoryView nextHistory, CityEventSource nextEvents) {
    showCity(nextHistory, nextEvents, () -> false);
  }

  /** Shows the history of another city and lets go of the previous one. */
  public void showCity(
      HistoryView nextHistory, CityEventSource nextEvents, BooleanSupplier nextModern) {
    events.unsubscribe(census);
    history = Preconditions.checkNotNull(nextHistory);
    events = Preconditions.checkNotNull(nextEvents);
    modern = Preconditions.checkNotNull(nextModern);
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
    boolean isModern = modern.getAsBoolean();
    List<GraphData> offered = available(isModern);
    Set<GraphData> shown = EnumSet.noneOf(GraphData.class);
    for (GraphData data : selected) {
      if (offered.contains(data)) {
        shown.add(data);
      }
    }
    return GraphPlot.plot(history, period, shown, offered, isModern)
        .withHousingShortage(housingWording.isShortage());
  }

  private static List<GraphData> available(boolean isModern) {
    return Arrays.stream(GraphData.values())
        .filter(data -> isModern || !data.isModernOnly())
        .toList();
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
