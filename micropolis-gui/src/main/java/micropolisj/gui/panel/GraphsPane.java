// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.panel;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import micropolisj.engine.CityListener;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.gui.platform.Spacing;
import org.jspecify.annotations.Nullable;

/** Panel with the graphs of the city history. */
public final class GraphsPane extends JPanel implements CityListener {
  private final JToggleButton tenYearsBtn;
  private final JToggleButton onetwentyYearsBtn;
  private final GraphArea graphArea;
  private final Map<GraphData, JToggleButton> dataBtns = new EnumMap<>(GraphData.class);
  private Micropolis engine;

  public GraphsPane(Micropolis engine) {
    super(new BorderLayout());

    this.engine = engine;
    engine.getCityEvents().addListener(this);

    JButton dismissBtn = new JButton(STRINGS.getString("dismiss_graph"));
    dismissBtn.addActionListener(evt -> onDismissClicked());
    add(dismissBtn, BorderLayout.PAGE_END);

    JPanel b1 = new JPanel(new BorderLayout());
    add(b1, BorderLayout.CENTER);

    JPanel toolsPane = new JPanel(new GridBagLayout());
    b1.add(toolsPane, BorderLayout.LINE_START);

    GridBagConstraints c = new GridBagConstraints();
    c.gridx = c.gridy = 0;
    c.gridwidth = 2;
    c.fill = GridBagConstraints.BOTH;
    c.insets = Spacing.insets(1, 1, 1, 1);
    tenYearsBtn = new JToggleButton(STRINGS.getString("ten_years"));
    tenYearsBtn.setMargin(Spacing.insets(0, 0, 0, 0));
    tenYearsBtn.addActionListener(evt -> setTimePeriod(TimePeriod.TEN_YEARS));
    toolsPane.add(tenYearsBtn, c);

    c.gridy++;
    onetwentyYearsBtn = new JToggleButton(STRINGS.getString("onetwenty_years"));
    onetwentyYearsBtn.setMargin(Spacing.insets(0, 0, 0, 0));
    onetwentyYearsBtn.addActionListener(evt -> setTimePeriod(TimePeriod.ONETWENTY_YEARS));
    toolsPane.add(onetwentyYearsBtn, c);

    c.gridx = 0;
    c.gridy = 2;
    c.gridwidth = 1;
    c.anchor = GridBagConstraints.PAGE_START;
    c.weightx = 0.5;
    toolsPane.add(makeDataBtn(GraphData.RESPOP), c);

    c.gridy = 3;
    toolsPane.add(makeDataBtn(GraphData.COMPOP), c);

    c.gridy = 4;
    toolsPane.add(makeDataBtn(GraphData.INDPOP), c);

    c.gridx = 1;
    c.gridy = 2;
    toolsPane.add(makeDataBtn(GraphData.MONEY), c);

    c.gridy = 3;
    toolsPane.add(makeDataBtn(GraphData.CRIME), c);

    c.gridy = 4;
    toolsPane.add(makeDataBtn(GraphData.POLLUTION), c);

    graphArea = new GraphArea(() -> this.engine, onetwentyYearsBtn::isSelected, dataBtns);
    b1.add(graphArea, BorderLayout.CENTER);

    setTimePeriod(TimePeriod.TEN_YEARS);
  }

  public void setEngine(Micropolis newEngine) {
    if (engine != null) { // old engine
      engine.getCityEvents().removeListener(this);
    }
    engine = newEngine;
    if (engine != null) { // new engine
      engine.getCityEvents().addListener(this);
      graphArea.repaint();
    }
  }

  private void onDismissClicked() {
    setVisible(false);
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // nothing to do
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // nothing to do
  }

  @Override
  public void fundsChanged() {
    // nothing to do
  }

  @Override
  public void optionsChanged() {
    // nothing to do
  }

  @Override
  public void censusChanged() {
    graphArea.repaint();
  }

  private JToggleButton makeDataBtn(GraphData graph) {
    String icon1name = STRINGS.getString("graph_button." + graph.name());
    String icon2name = STRINGS.getString("graph_button." + graph.name() + ".selected");

    Icon icon1 = new ImageIcon(getClass().getResource("/" + icon1name));
    Icon icon2 = new ImageIcon(getClass().getResource("/" + icon2name));

    JToggleButton btn = new JToggleButton();
    btn.setIcon(icon1);
    btn.setSelectedIcon(icon2);
    btn.setBorder(null);
    btn.setBorderPainted(false);
    btn.setFocusPainted(false);
    btn.setContentAreaFilled(false);
    btn.setMargin(Spacing.insets(0, 0, 0, 0));

    btn.addActionListener(evt -> graphArea.repaint());

    btn.setSelected(graph == GraphData.MONEY || graph == GraphData.POLLUTION);
    dataBtns.put(graph, btn);
    return btn;
  }

  private void setTimePeriod(TimePeriod period) {
    tenYearsBtn.setSelected(period == TimePeriod.TEN_YEARS);
    onetwentyYearsBtn.setSelected(period == TimePeriod.ONETWENTY_YEARS);
    graphArea.repaint();
  }
}
