// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import java.awt.BorderLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Stack;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.GameLevel;
import micropolisj.engine.MapGenerator;
import micropolisj.engine.Micropolis;

/**
 * Map browser and difficulty selection of the "new city" window. Free of window code, so it can be
 * tested without a display; {@link NewCityDialog} hosts it.
 */
public final class NewCityPanel extends JPanel {
  private static final ResourceBundle STRINGS = MainWindow.STRINGS;
  private final Supplier<Micropolis> cities;
  private final JButton previousMapBtn;
  private final JButton playBtn;
  private final JButton nextMapBtn;
  private final Stack<Micropolis> previousMaps = new Stack<>();
  private final Stack<Micropolis> nextMaps = new Stack<>();
  private final OverlayMapView mapPane;
  private final Map<Integer, JRadioButton> levelBtns = new HashMap<>();

  /** The map currently shown. */
  @Getter(AccessLevel.PACKAGE)
  private Micropolis engine;

  /**
   * @param cities creates the empty cities that the maps are generated into
   * @param initialLevel the preselected difficulty
   * @param onPlay receives the chosen map, with game level and starting funds applied
   * @param onLoad called when the player wants to load a saved city instead
   * @param onLeave called by the cancel (or quit) button
   */
  public NewCityPanel(
      boolean showCancelOption,
      int initialLevel,
      Supplier<Micropolis> cities,
      Consumer<Micropolis> onPlay,
      Runnable onLoad,
      Runnable onLeave) {
    super(new BorderLayout());

    JPanel p1 = new JPanel(new BorderLayout());
    p1.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    add(p1, BorderLayout.CENTER);

    this.cities = cities;
    engine = newMap();

    mapPane = new OverlayMapView(engine);
    mapPane.setBorder(BorderFactory.createLoweredBevelBorder());
    p1.add(mapPane, BorderLayout.LINE_START);

    JPanel p2 = new JPanel(new BorderLayout());
    p1.add(p2, BorderLayout.CENTER);

    Box levelBox = new Box(BoxLayout.PAGE_AXIS);
    levelBox.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
    p2.add(levelBox, BorderLayout.CENTER);

    levelBox.add(Box.createVerticalGlue());
    for (int lev = GameLevel.MIN_LEVEL; lev <= GameLevel.MAX_LEVEL; lev++) {
      int x = lev;
      JRadioButton radioBtn = new JRadioButton(STRINGS.getString("menu.difficulty." + lev));
      radioBtn.addActionListener(evt -> setGameLevel(x));
      levelBox.add(radioBtn);
      levelBtns.put(lev, radioBtn);
    }
    levelBox.add(Box.createVerticalGlue());
    setGameLevel(initialLevel);

    JPanel buttonPane = new JPanel();
    add(buttonPane, BorderLayout.PAGE_END);

    previousMapBtn = new JButton(STRINGS.getString("welcome.previous_map"));
    previousMapBtn.addActionListener(evt -> onPreviousMapClicked());
    previousMapBtn.setEnabled(false);
    buttonPane.add(previousMapBtn);

    playBtn = new JButton(STRINGS.getString("welcome.play_this_map"));
    playBtn.addActionListener(evt -> {
      engine.setGameLevel(getSelectedGameLevel());
      engine.setFunds(GameLevel.getStartingFunds(engine.getGameLevel()));
      onPlay.accept(engine);
    });
    buttonPane.add(playBtn);

    nextMapBtn = new JButton(STRINGS.getString("welcome.next_map"));
    nextMapBtn.addActionListener(evt -> onNextMapClicked());
    buttonPane.add(nextMapBtn);

    JButton loadBtn = new JButton(STRINGS.getString("welcome.load_city"));
    loadBtn.addActionListener(evt -> onLoad.run());
    buttonPane.add(loadBtn);

    JButton leaveBtn =
        new JButton(STRINGS.getString(showCancelOption ? "welcome.cancel" : "welcome.quit"));
    leaveBtn.addActionListener(evt -> onLeave.run());
    buttonPane.add(leaveBtn);
  }

  /** The button that starts the game on the shown map (the dialog's default button). */
  JButton getPlayButton() {
    return playBtn;
  }

  private void onPreviousMapClicked() {
    if (previousMaps.isEmpty()) {
      return;
    }

    nextMaps.push(engine);
    engine = previousMaps.pop();
    mapPane.setEngine(engine);

    previousMapBtn.setEnabled(!previousMaps.isEmpty());
  }

  private Micropolis newMap() {
    Micropolis map = cities.get();
    new MapGenerator(map).generateNewCity();
    return map;
  }

  private void onNextMapClicked() {
    if (nextMaps.isEmpty()) {
      nextMaps.add(newMap());
    }

    previousMaps.push(engine);
    engine = nextMaps.pop();
    mapPane.setEngine(engine);

    previousMapBtn.setEnabled(true);
  }

  private int getSelectedGameLevel() {
    for (Map.Entry<Integer, JRadioButton> entry : levelBtns.entrySet()) {
      if (entry.getValue().isSelected()) {
        return entry.getKey();
      }
    }
    return GameLevel.MIN_LEVEL;
  }

  private void setGameLevel(int level) {
    for (Map.Entry<Integer, JRadioButton> entry : levelBtns.entrySet()) {
      entry.getValue().setSelected(entry.getKey() == level);
    }
  }
}
