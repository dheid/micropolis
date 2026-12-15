// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ResourceBundle;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.text.LocalizedBundle;
import micropolisj.subsystem.platform.GridColumns;
import micropolisj.subsystem.platform.Spacing;

/** What a query tells about a place of the city. */
final class ZoneStatusTable {
  private static final ResourceBundle STATUS_STRINGS =
      new LocalizedBundle("strings.StatusMessages");

  private ZoneStatusTable() {}

  static JComponent create(ZoneStatus zone) {
    JPanel table = new JPanel(new GridBagLayout());
    GridBagConstraints names =
        GridColumns.column(0, 0.0, GridBagConstraints.LINE_START, Spacing.insets(0, 0, 0, 8));
    GridBagConstraints values =
        GridColumns.column(1, 1.0, GridBagConstraints.LINE_START, Spacing.insets(0, 0, 0, 0));
    GridColumns grid = new GridColumns(names, values);

    String building =
        zone.getBuilding() == -1 ? "" : STATUS_STRINGS.getString("zone." + zone.getBuilding());
    addRow(table, grid, 0, "notification.zone_lbl", building);
    addRow(table, grid, 1, "notification.density_lbl", statusText(zone.getPopDensity()));
    addRow(table, grid, 2, "notification.value_lbl", statusText(zone.getLandValue()));
    addRow(table, grid, 3, "notification.crime_lbl", statusText(zone.getCrimeLevel()));
    addRow(table, grid, 4, "notification.pollution_lbl", statusText(zone.getPollution()));
    addRow(table, grid, 5, "notification.growth_lbl", statusText(zone.getGrowthRate()));

    // add glue so that everything will align towards the top
    names.gridwidth = 2;
    names.weighty = 1.0;
    grid.add(table, 0, 6, new JLabel());
    return table;
  }

  private static String statusText(int level) {
    return STATUS_STRINGS.getString("status." + level);
  }

  private static void addRow(
      JPanel table, GridColumns grid, int row, String nameKey, String value) {
    grid.addRow(table, row, new JLabel(STRINGS.getString(nameKey)), new JLabel(value));
  }
}
