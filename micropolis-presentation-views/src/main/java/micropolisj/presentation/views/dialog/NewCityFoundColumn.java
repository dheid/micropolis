// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewMap;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import micropolisj.subsystem.render.OverlayMapView;

/** The left column of the "new city" window: the map and the difficulty of the city to found. */
final class NewCityFoundColumn {
  private static final int GAP = 8;
  private static final int BLOCK_GAP = 2 * GAP;

  private final Supplier<NewMap> maps;
  private final Deque<NewMap> previousMaps = new ArrayDeque<>();
  private final Deque<NewMap> nextMaps = new ArrayDeque<>();
  private final OverlayMapView mapPane;
  private final JButton previousMapBtn;
  private final List<JRadioButton> levelButtons = new ArrayList<>();
  private int selectedLevel;

  @Getter(AccessLevel.PACKAGE)
  private final StackedPanel column = new StackedPanel();

  @Getter(AccessLevel.PACKAGE)
  private final JButton foundButton;

  /** The map currently shown. */
  @Getter(AccessLevel.PACKAGE)
  private NewMap shownMap;

  NewCityFoundColumn(int initialLevel, Supplier<NewMap> maps) {
    this.maps = maps;
    shownMap = maps.get();
    selectedLevel = Math.clamp(initialLevel, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);

    mapPane = new OverlayMapView(shownMap.map());
    mapPane.setBorder(ThemeLineBorder.rounded());
    mapPane
        .getAccessibleContext()
        .setAccessibleName(GuiStrings.STRINGS.getString("welcome.map_preview"));

    previousMapBtn = arrowButton("‹", "welcome.previous_map", this::showPreviousMap);
    previousMapBtn.setEnabled(false);

    JPanel preview = new JPanel(new BorderLayout(Spacing.length(GAP), 0));
    preview.add(centered(previousMapBtn), BorderLayout.LINE_START);
    preview.add(mapPane, BorderLayout.CENTER);
    preview.add(
        centered(arrowButton("›", "welcome.next_map", this::showNextMap)), BorderLayout.LINE_END);

    foundButton = new JButton(GuiStrings.STRINGS.getString("welcome.play_this_map"));
    foundButton.addActionListener(evt -> found());

    column.addRow(StackedPanel.heading(GuiStrings.STRINGS.getString("welcome.new_city")), 0);
    column.addRow(preview, GAP);
    column.addRow(StackedPanel.heading(GuiStrings.STRINGS.getString("menu.difficulty")), BLOCK_GAP);
    column.addRow(difficulties(), GAP);
    column.addRow(foundButton, BLOCK_GAP);
    column.addGlue();
  }

  /** Founds the city on the shown map with the selected difficulty. */
  void found() {
    shownMap.play().accept(selectedLevel);
  }

  void showDifficulty(int level) {
    selectedLevel = Math.clamp(level, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
    levelButtons.get(selectedLevel - GameLevel.MIN_LEVEL).setSelected(true);
  }

  private Box difficulties() {
    Box levelBox = new Box(BoxLayout.LINE_AXIS);
    levelBox
        .getAccessibleContext()
        .setAccessibleName(GuiStrings.STRINGS.getString("menu.difficulty"));
    ButtonGroup levelGroup = new ButtonGroup();
    IntStream.rangeClosed(GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL)
        .forEach(level -> {
          JRadioButton radioBtn =
              new JRadioButton(GuiStrings.STRINGS.getString("menu.difficulty." + level));
          radioBtn.addActionListener(evt -> {
            selectedLevel = level;
          });
          radioBtn.setSelected(level == selectedLevel);
          levelButtons.add(radioBtn);
          levelGroup.add(radioBtn);
          levelBox.add(radioBtn);
          levelBox.add(Box.createHorizontalStrut(Spacing.length(GAP)));
        });
    levelBox.add(Box.createHorizontalGlue());
    return levelBox;
  }

  /** An icon-like button, named for screen readers and tooltips by what it does. */
  private static JButton arrowButton(String symbol, String nameKey, Runnable action) {
    JButton button = new JButton(symbol);
    String name = GuiStrings.STRINGS.getString(nameKey);
    button.getAccessibleContext().setAccessibleName(name);
    button.setToolTipText(name);
    button.addActionListener(evt -> action.run());
    return button;
  }

  /** Keeps a button at its own size beside the taller preview. */
  private static JPanel centered(JButton button) {
    JPanel pane = new JPanel(new GridBagLayout());
    pane.add(button);
    return pane;
  }

  private void showPreviousMap() {
    if (previousMaps.isEmpty()) {
      return;
    }

    nextMaps.push(shownMap);
    show(previousMaps.pop());
  }

  private void showNextMap() {
    if (nextMaps.isEmpty()) {
      nextMaps.push(maps.get());
    }

    previousMaps.push(shownMap);
    show(nextMaps.pop());
  }

  private void show(NewMap map) {
    shownMap = map;
    mapPane.setCity(map.map());
    previousMapBtn.setEnabled(!previousMaps.isEmpty());
  }
}
