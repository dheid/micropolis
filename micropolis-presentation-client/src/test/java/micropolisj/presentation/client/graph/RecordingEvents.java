// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.view.CityEventSource;

/**
 * Keeps the listeners of a city, so that a test can tell the census and check who still listens.
 */
final class RecordingEvents implements CityEventSource {
  private final List<CityListener> listeners = new ArrayList<>();

  @Override
  public void subscribe(CityListener listener) {
    listeners.add(listener);
  }

  @Override
  public void unsubscribe(CityListener listener) {
    listeners.remove(listener);
  }

  int listenerCount() {
    return listeners.size();
  }

  void changeCensus() {
    for (CityListener listener : List.copyOf(listeners)) {
      listener.censusChanged();
    }
  }

  void changeOptions() {
    for (CityListener listener : List.copyOf(listeners)) {
      listener.optionsChanged();
    }
  }
}
