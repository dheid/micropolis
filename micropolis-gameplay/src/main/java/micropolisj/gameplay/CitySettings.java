// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.ClassicHeader;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;

/** The current choices of the player for a city; tells the listeners when one changes. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class CitySettings {

  private final CityEvents events;

  @Getter private CityOptions options = CityOptions.initial();

  /** The header of the file the city was loaded from, to be saved with it. */
  @Getter private ClassicHeader fileHeader = ClassicHeader.NONE;

  public void toggleAutoBudget() {
    change(options.withAutoBudget(!options.autoBudget()));
  }

  public void toggleAutoBulldoze() {
    change(options.withAutoBulldoze(!options.autoBulldoze()));
  }

  public void toggleAutoGo() {
    change(options.withAutoGo(!options.autoGo()));
  }

  public void toggleDisasters() {
    change(options.withNoDisasters(!options.noDisasters()));
  }

  public void setSpeed(Speed newSpeed) {
    change(options.withSimSpeed(newSpeed));
  }

  public void setGameLevel(int newLevel) {
    change(options.withGameLevel(newLevel));
  }

  public void setMode(GameMode newMode) {
    change(options.withMode(newMode));
  }

  /** Takes over the options and the header of a city file, without telling the listeners. */
  void restore(CityRecord city) {
    options = options.restoredFrom(city);
    fileHeader = city.fileHeader();
  }

  private void change(CityOptions changed) {
    options = changed;
    events.optionsChanged();
  }
}
