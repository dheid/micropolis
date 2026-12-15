// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.IntSupplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;
import micropolisj.subsystem.platform.GridColumns;
import micropolisj.subsystem.platform.Spacing;
import org.jspecify.annotations.Nullable;

/** Panel with the public opinion and the statistics of the city. */
public final class EvaluationPane extends JPanel implements CityListener {
  private static final ResourceBundle CITY_STRINGS = new LocalizedBundle("strings.CityStrings");
  private static final ResourceBundle GUI_STRINGS = GuiStrings.STRINGS;
  private static final int SHOWN_PROBLEMS = 4;
  private static final String HEADING = "h3";

  private EvaluationView evaluation;
  private IntSupplier gameLevel;
  private CityEventSource events;
  private final JLabel yesLbl = new JLabel();
  private final JLabel noLbl = new JLabel();
  private final JLabel[] voterProblemLbl = {new JLabel(), new JLabel(), new JLabel(), new JLabel()};
  private final JLabel[] voterCountLbl = {new JLabel(), new JLabel(), new JLabel(), new JLabel()};
  private final JLabel popLbl = new JLabel();
  private final JLabel deltaLbl = new JLabel();
  private final JLabel assessLbl = new JLabel();
  private final JLabel cityClassLbl = new JLabel();
  private final JLabel gameLevelLbl = new JLabel();
  private final JLabel scoreLbl = new JLabel();
  private final JLabel scoreDeltaLbl = new JLabel();

  public EvaluationPane(EvaluationView evaluation, IntSupplier gameLevel, CityEventSource events) {
    super(new BorderLayout());

    JButton dismissBtn = new JButton(GUI_STRINGS.getString("dismiss-evaluation"));
    dismissBtn.addActionListener(evt -> onDismissClicked());
    add(dismissBtn, BorderLayout.PAGE_END);

    Box b1 = new Box(BoxLayout.LINE_AXIS);
    add(b1, BorderLayout.CENTER);

    b1.add(makePublicOpinionPane());
    b1.add(new JSeparator(SwingConstants.VERTICAL));
    b1.add(makeStatisticsPane());

    this.evaluation = evaluation;
    this.gameLevel = gameLevel;
    this.events = events;
    events.subscribe(this);
    loadEvaluation();
  }

  private static String getCityClassName(int cityClass) {
    return CITY_STRINGS.getString("class." + cityClass);
  }

  private static String getGameLevelName(int gameLevel) {
    return CITY_STRINGS.getString("level." + gameLevel);
  }

  public void setCity(
      EvaluationView newEvaluation, IntSupplier newGameLevel, CityEventSource newEvents) {
    events.unsubscribe(this);
    evaluation = newEvaluation;
    gameLevel = newGameLevel;
    events = newEvents;
    events.subscribe(this);
    loadEvaluation();
  }

  private void onDismissClicked() {
    setVisible(false);
  }

  private JComponent makePublicOpinionPane() {
    JPanel me = new JPanel(new GridBagLayout());
    GridBagConstraints c1 = new GridBagConstraints();
    GridBagConstraints c2 = new GridBagConstraints();
    GridBagConstraints c3 = new GridBagConstraints();

    // c1 is for the full-width headers
    c1.gridx = 0;
    c1.gridy = 0;
    c1.gridwidth = 2;
    c1.gridheight = 1;
    c1.weightx = 1.0;
    c1.fill = GridBagConstraints.NONE;
    c1.anchor = GridBagConstraints.PAGE_START;

    JLabel headerLbl = new JLabel(GUI_STRINGS.getString("public-opinion"));
    headerLbl.putClientProperty(FlatClientProperties.STYLE_CLASS, HEADING);
    me.add(headerLbl, c1);

    c1.gridy = 1;
    c1.insets = Spacing.insets(3, 0, 3, 0);
    me.add(new JLabel(GUI_STRINGS.getString("public-opinion-1")), c1);

    c1.gridy = 4;
    me.add(new JLabel(GUI_STRINGS.getString("public-opinion-2")), c1);

    c2.gridx = 0;
    c2.gridwidth = 1;
    c2.weightx = 1.0;
    c2.anchor = GridBagConstraints.LINE_END;
    c2.insets = Spacing.insets(0, 0, 0, 4);

    c3.gridx = 1;
    c3.gridwidth = 1;
    c3.weightx = 1.0;
    c3.anchor = GridBagConstraints.LINE_START;
    c3.insets = Spacing.insets(0, 4, 0, 0);

    GridColumns grid = new GridColumns(c2, c3);
    grid.addRow(me, 2, new JLabel(GUI_STRINGS.getString("public-opinion-yes")), yesLbl);
    grid.addRow(me, 3, new JLabel(GUI_STRINGS.getString("public-opinion-no")), noLbl);
    for (int i = 0; i < SHOWN_PROBLEMS; i++) {
      grid.addRow(me, 5 + i, voterProblemLbl[i], voterCountLbl[i]);
    }

    // add glue so that everything will align towards the top
    c1.gridy = 999;
    c1.weighty = 1.0;
    me.add(new JLabel(), c1);

    return me;
  }

  private JComponent makeStatisticsPane() {
    JPanel me = new JPanel(new GridBagLayout());
    GridBagConstraints c1 = new GridBagConstraints();
    GridBagConstraints c2 = new GridBagConstraints();
    GridBagConstraints c3 = new GridBagConstraints();

    c1.gridx = 0;
    c1.gridy = 0;
    c1.gridwidth = 2;
    c1.gridheight = 1;
    c1.weightx = 1.0;
    c1.fill = GridBagConstraints.NONE;
    c1.anchor = GridBagConstraints.PAGE_START;
    c1.insets = Spacing.insets(0, 0, 3, 0);

    JLabel headerLbl = new JLabel(GUI_STRINGS.getString("statistics-head"));
    headerLbl.putClientProperty(FlatClientProperties.STYLE_CLASS, HEADING);
    me.add(headerLbl, c1);

    c1.gridy = 20;
    c1.insets = Spacing.insets(9, 0, 3, 0);
    c1.fill = GridBagConstraints.VERTICAL;
    JLabel header2Lbl = new JLabel(GUI_STRINGS.getString("city-score-head"));
    me.add(header2Lbl, c1);

    c2.gridx = 0;
    c2.gridwidth = 1;
    c2.weightx = 0.5;
    c2.anchor = GridBagConstraints.LINE_END;
    c2.insets = Spacing.insets(0, 0, 0, 4);

    c3.gridx = 1;
    c3.gridwidth = 1;
    c3.weightx = 0.5;
    c3.anchor = GridBagConstraints.LINE_START;
    c3.insets = Spacing.insets(0, 4, 0, 0);

    GridColumns grid = new GridColumns(c2, c3);
    grid.addRow(me, 1, new JLabel(GUI_STRINGS.getString("stats-population")), popLbl);
    grid.addRow(me, 2, new JLabel(GUI_STRINGS.getString("stats-net-migration")), deltaLbl);
    grid.addRow(me, 3, new JLabel(GUI_STRINGS.getString("stats-last-year")));
    grid.addRow(me, 4, new JLabel(GUI_STRINGS.getString("stats-assessed-value")), assessLbl);
    grid.addRow(me, 5, new JLabel(GUI_STRINGS.getString("stats-category")), cityClassLbl);
    grid.addRow(me, 6, new JLabel(GUI_STRINGS.getString("stats-game-level")), gameLevelLbl);
    grid.addRow(me, 21, new JLabel(GUI_STRINGS.getString("city-score-current")), scoreLbl);
    grid.addRow(me, 22, new JLabel(GUI_STRINGS.getString("city-score-change")), scoreDeltaLbl);

    // add glue so that everything will align towards the top
    c1.gridy = 999;
    c1.weighty = 1.0;
    c1.insets = Spacing.insets(0, 0, 0, 0);
    me.add(new JLabel(), c1);

    return me;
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
  public void evaluationChanged() {
    loadEvaluation();
  }

  private void loadEvaluation() {
    NumberFormat pctFmt =
        NumberFormat.getPercentInstance(Locale.getDefault(Locale.Category.FORMAT));
    yesLbl.setText(pctFmt.format(0.01 * evaluation.getCityYes()));
    noLbl.setText(pctFmt.format(0.01 * evaluation.getCityNo()));

    for (int i = 0; i < voterProblemLbl.length; i++) {
      CityProblem p =
          i < evaluation.getProblemOrder().length ? evaluation.getProblemOrder()[i] : null;
      int numVotes = p != null ? evaluation.getProblemVotes().getOrDefault(p, 0) : 0;

      if (p == null || numVotes == 0) {
        voterProblemLbl[i].setVisible(false);
        voterCountLbl[i].setVisible(false);
      } else {
        voterProblemLbl[i].setText(CITY_STRINGS.getString("problem." + p.name()));
        voterCountLbl[i].setText(pctFmt.format(0.01 * numVotes));
        voterProblemLbl[i].setVisible(true);
        voterCountLbl[i].setVisible(true);
      }
    }

    NumberFormat nf = NumberFormat.getInstance(Locale.getDefault(Locale.Category.FORMAT));
    popLbl.setText(nf.format(evaluation.getCityPop()));
    deltaLbl.setText(nf.format(evaluation.getDeltaCityPop()));
    assessLbl.setText(GameFormats.funds(evaluation.getCityAssValue()));
    cityClassLbl.setText(getCityClassName(evaluation.getCityClass()));
    gameLevelLbl.setText(getGameLevelName(gameLevel.getAsInt()));
    scoreLbl.setText(nf.format(evaluation.getCityScore()));
    scoreDeltaLbl.setText(nf.format(evaluation.getDeltaCityScore()));
  }
}
