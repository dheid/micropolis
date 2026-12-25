// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import java.util.EnumSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.goal.ChosenGoals;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.ClassicHeader;
import micropolisj.gameplay.run.AidWatch;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.setting.Tuning;

/** The current choices of the player for a city; tells the listeners when one changes. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class CitySettings {

  private final CityEvents events;

  /** Is told about the changes that may be aids of a run. */
  private final AidWatch aidWatch;

  @Getter private CityOptions options = CityOptions.initial();

  /** The header of the file the city was loaded from, to be saved with it. */
  @Getter private ClassicHeader fileHeader = ClassicHeader.NONE;

  /** The goals the player chose for free play in the modern mode, if any. */
  @Getter private final ChosenGoals goals = new ChosenGoals();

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
    choose(options.withGameLevel(newLevel));
  }

  public void setMode(GameMode newMode) {
    choose(options.withMode(newMode).withRules(newMode.startingRules()));
  }

  /** Changes the balancing values; they count in the modern mode only. */
  public void setTuning(Tuning newTuning) {
    choose(options.withTuning(newTuning));
  }

  /** The balancing values that count now; ask each time, as for {@link #has}. */
  public Tuning getTuning() {
    return options.tuningInForce();
  }

  /** Switches a single rule of the modern mode on or off. */
  public void switchRule(CityRule rule, boolean on) {
    Set<CityRule> rules = EnumSet.noneOf(CityRule.class);
    rules.addAll(options.rules());
    if (on) {
      rules.add(rule);
    } else {
      rules.remove(rule);
    }
    choose(options.withRules(rules));
  }

  /**
   * Whether the rule is on. Ask each time, because the options are replaced when the player changes
   * them.
   */
  public boolean has(CityRule rule) {
    return options.has(rule);
  }

  /**
   * Takes over the options, the goals and the header of a city file, without telling the listeners.
   */
  void restore(CityRecord city) {
    options = options.restoredFrom(city);
    fileHeader = city.fileHeader();
    goals.restore(city.goals());
  }

  /** A change that may be an aid of a run. */
  private void choose(CityOptions changed) {
    aidWatch.choicesChanged(changed.gameLevel(), changed.mode(), changed.rules(), changed.tuning());
    change(changed);
  }

  private void change(CityOptions changed) {
    options = changed;
    events.optionsChanged();
  }
}
