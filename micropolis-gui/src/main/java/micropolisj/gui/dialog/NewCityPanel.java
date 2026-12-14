// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.dialog;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.generation.MapGenerator;
import micropolisj.engine.setting.GameLevel;
import micropolisj.gui.platform.Spacing;
import micropolisj.gui.platform.ThemeLineBorder;
import micropolisj.gui.render.OverlayMapView;
import micropolisj.gui.text.GuiStrings;

/**
 * Map browser and difficulty selection of the "new city" window. Free of window code, so it can be
 * tested without a display; {@link NewCityDialog} hosts it.
 */
public final class NewCityPanel extends JPanel {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final String DISMISS_ACTION = "dismiss";

  /** Spacing of the interface grid. */
  private static final int SPACING = 8;

  /** Keeps the quit button visibly apart from the buttons that go on. */
  private static final int QUIT_GAP = 6 * SPACING;

  private final boolean showCancelOption;
  private final Consumer<Micropolis> onPlay;
  private final Runnable onLeave;
  private final Supplier<Micropolis> cities;
  private final JButton previousMapBtn;

  @Getter(AccessLevel.PACKAGE)
  private final JButton playButton;

  private final JButton nextMapBtn;
  private final Deque<Micropolis> previousMaps = new ArrayDeque<>();
  private final Deque<Micropolis> nextMaps = new ArrayDeque<>();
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
   * @param onSamples called when the player wants to open a sample city instead
   * @param onLeave called by the cancel (or quit) button, and when the player dismisses the window
   *     that has a cancel option
   */
  public NewCityPanel(
      boolean showCancelOption,
      int initialLevel,
      Supplier<Micropolis> cities,
      Consumer<Micropolis> onPlay,
      Runnable onLoad,
      Runnable onSamples,
      Runnable onLeave) {
    super(new BorderLayout());

    JPanel p1 = new JPanel(new BorderLayout());
    p1.setBorder(Spacing.border(10, 20, 10, 20));
    add(p1, BorderLayout.CENTER);

    this.showCancelOption = showCancelOption;
    this.onPlay = onPlay;
    this.onLeave = onLeave;
    this.cities = cities;
    engine = newMap();

    mapPane = new OverlayMapView(engine);
    mapPane.setBorder(ThemeLineBorder.rounded());
    mapPane.getAccessibleContext().setAccessibleName(STRINGS.getString("welcome.map_preview"));

    JPanel previewPane = new JPanel(new BorderLayout());
    previewPane.add(mapPane, BorderLayout.CENTER);
    p1.add(previewPane, BorderLayout.LINE_START);

    JPanel p2 = new JPanel(new BorderLayout());
    p1.add(p2, BorderLayout.CENTER);

    Box levelBox = new Box(BoxLayout.PAGE_AXIS);
    levelBox.setBorder(Spacing.border(0, 10, 0, 10));
    levelBox.getAccessibleContext().setAccessibleName(STRINGS.getString("menu.difficulty"));
    p2.add(levelBox, BorderLayout.CENTER);

    ButtonGroup levelGroup = new ButtonGroup();
    levelBox.add(Box.createVerticalGlue());
    IntStream.rangeClosed(GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL)
        .forEach(level -> {
          JRadioButton radioBtn = new JRadioButton(STRINGS.getString("menu.difficulty." + level));
          radioBtn.addActionListener(evt -> setGameLevel(level));
          levelGroup.add(radioBtn);
          levelBox.add(radioBtn);
          levelBtns.put(level, radioBtn);
        });
    levelBox.add(Box.createVerticalGlue());
    setGameLevel(initialLevel);

    JPanel navigationPane = new JPanel();
    previewPane.add(navigationPane, BorderLayout.PAGE_END);

    previousMapBtn = new JButton(STRINGS.getString("welcome.previous_map"));
    previousMapBtn.addActionListener(evt -> onPreviousMapClicked());
    previousMapBtn.setEnabled(false);
    navigationPane.add(previousMapBtn);

    nextMapBtn = new JButton(STRINGS.getString("welcome.next_map"));
    nextMapBtn.addActionListener(evt -> onNextMapClicked());
    navigationPane.add(nextMapBtn);

    playButton = new JButton(STRINGS.getString("welcome.play_this_map"));
    playButton.addActionListener(evt -> play());

    JButton loadBtn = new JButton(STRINGS.getString("welcome.load_city"));
    loadBtn.addActionListener(evt -> onLoad.run());

    JButton samplesBtn = new JButton(STRINGS.getString("welcome.samples"));
    samplesBtn.addActionListener(evt -> onSamples.run());

    add(footer(loadBtn, samplesBtn), BorderLayout.PAGE_END);
    bindEscape();
  }

  /** Quit stays on the far side of the footer, cancel is the last button. */
  private Box footer(JButton loadBtn, JButton samplesBtn) {
    JButton leaveBtn =
        new JButton(STRINGS.getString(showCancelOption ? "welcome.cancel" : "welcome.quit"));
    leaveBtn.addActionListener(evt -> onLeave.run());

    Box footer = new Box(BoxLayout.LINE_AXIS);
    footer.setBorder(Spacing.border(SPACING, 2 * SPACING, SPACING, 2 * SPACING));
    if (!showCancelOption) {
      leaveBtn.setContentAreaFilled(false);
      footer.add(leaveBtn);
      footer.add(Box.createHorizontalStrut(Spacing.length(QUIT_GAP)));
    }
    footer.add(Box.createHorizontalGlue());
    footer.add(playButton);
    footer.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    footer.add(loadBtn);
    footer.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
    footer.add(samplesBtn);
    if (showCancelOption) {
      footer.add(Box.createHorizontalStrut(Spacing.length(SPACING)));
      footer.add(leaveBtn);
    }
    return footer;
  }

  private void bindEscape() {
    getInputMap(WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), DISMISS_ACTION);
    getActionMap()
        .put(
            DISMISS_ACTION,
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent evt) {
                dismiss();
              }
            });
  }

  /**
   * The safe way out: cancels, or at the first start, where there is no city to return to, plays
   * the shown map.
   */
  public void dismiss() {
    if (showCancelOption) {
      onLeave.run();
    } else {
      play();
    }
  }

  private void play() {
    engine.getSettings().setGameLevel(getSelectedGameLevel());
    engine.setFunds(GameLevel.getStartingFunds(engine.getOptions().gameLevel()));
    onPlay.accept(engine);
  }

  /** Makes Play the default button of {@code rootPane}, so that Enter starts the game. */
  public void makePlayTheDefaultButtonOf(JRootPane rootPane) {
    rootPane.setDefaultButton(playButton);
  }

  /** Moves the keyboard focus to Play, so that the first key press acts on it. */
  public void focusPlayButton() {
    playButton.requestFocusInWindow();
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
      nextMaps.push(newMap());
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
