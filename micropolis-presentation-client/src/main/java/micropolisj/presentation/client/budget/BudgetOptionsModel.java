// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.budget;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.Speed;

/** The options below the budget form, which take effect when the player continues. */
@RequiredArgsConstructor
public final class BudgetOptionsModel {
  private final CitySettings settings;

  public boolean isAutoBudget() {
    return settings.getOptions().autoBudget();
  }

  public boolean isPaused() {
    return settings.getOptions().simSpeed() == Speed.PAUSED;
  }

  /** Makes the city follow the options as the player left them. */
  public void apply(boolean autoBudget, boolean paused) {
    if (autoBudget != isAutoBudget()) {
      settings.toggleAutoBudget();
    }
    if (paused && !isPaused()) {
      settings.setSpeed(Speed.PAUSED);
    } else if (!paused && isPaused()) {
      settings.setSpeed(Speed.NORMAL);
    }
  }
}
