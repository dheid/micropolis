// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import java.awt.BorderLayout;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.IntSupplier;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
import org.jspecify.annotations.Nullable;

/**
 * The public opinion and the statistics of the city as one table: a column of labels and a column
 * of values, so that the values line up and nothing wraps.
 */
public final class EvaluationPane extends JPanel implements CityListener {
  private static final ResourceBundle CITY_STRINGS = new LocalizedBundle("strings.CityStrings");
  private static final ResourceBundle GUI_STRINGS = GuiStrings.STRINGS;
  private static final int SHOWN_PROBLEMS = 4;

  /** Room above the first heading. */
  private static final int TOP_GAP = 6;

  /** Room above a heading, which separates it from the rows before. */
  private static final int SECTION_GAP = 12;

  /** The widest the table gets, so that it fits into the side panel. */
  private static final int WIDTH = 240;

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
    LabeledTable table = new LabeledTable(WIDTH);
    addPublicOpinion(table);
    addStatistics(table);
    add(table, BorderLayout.PAGE_START);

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

  private void addPublicOpinion(LabeledTable table) {
    table.addHeading(GUI_STRINGS.getString("public-opinion"), TOP_GAP);
    table.addText(GUI_STRINGS.getString("public-opinion-1"), TOP_GAP);
    table.addRow(GUI_STRINGS.getString("public-opinion-yes"), yesLbl);
    table.addRow(GUI_STRINGS.getString("public-opinion-no"), noLbl);
    table.addText(GUI_STRINGS.getString("public-opinion-2"), TOP_GAP);
    for (int i = 0; i < SHOWN_PROBLEMS; i++) {
      table.addRow(voterProblemLbl[i], voterCountLbl[i]);
    }
  }

  private void addStatistics(LabeledTable table) {
    table.addHeading(GUI_STRINGS.getString("statistics-head"), SECTION_GAP);
    table.addRow(GUI_STRINGS.getString("stats-population"), popLbl);
    table.addRow(GUI_STRINGS.getString("stats-net-migration"), deltaLbl);
    table.addRow(GUI_STRINGS.getString("stats-assessed-value"), assessLbl);
    table.addRow(GUI_STRINGS.getString("stats-category"), cityClassLbl);
    table.addRow(GUI_STRINGS.getString("stats-game-level"), gameLevelLbl);
    table.addHeading(GUI_STRINGS.getString("city-score-head"), SECTION_GAP);
    table.addRow(GUI_STRINGS.getString("city-score-current"), scoreLbl);
    table.addRow(GUI_STRINGS.getString("city-score-change"), scoreDeltaLbl);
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
    deltaLbl.setText(GameFormats.perYear(evaluation.getDeltaCityPop()));
    assessLbl.setText(GameFormats.funds(evaluation.getCityAssValue()));
    cityClassLbl.setText(getCityClassName(evaluation.getCityClass()));
    gameLevelLbl.setText(getGameLevelName(gameLevel.getAsInt()));
    scoreLbl.setText(nf.format(evaluation.getCityScore()));
    scoreDeltaLbl.setText(nf.format(evaluation.getDeltaCityScore()));
  }
}
