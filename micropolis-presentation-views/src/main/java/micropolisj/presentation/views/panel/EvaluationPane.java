// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import java.awt.BorderLayout;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.IntSupplier;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.evaluation.ProblemRow;
import micropolisj.presentation.client.text.GuiStrings;
import org.jspecify.annotations.Nullable;

/**
 * The public opinion and the statistics of the city as one table: a column of labels and a column
 * of values, so that the values line up and nothing wraps.
 */
public final class EvaluationPane extends JPanel implements CityListener {
  private static final ResourceBundle GUI_STRINGS = GuiStrings.STRINGS;
  private static final int SHOWN_PROBLEMS = 4;

  /** Room above the first heading. */
  private static final int TOP_GAP = 6;

  /** Room above a heading, which separates it from the rows before. */
  private static final int SECTION_GAP = 12;

  /** The widest the table gets, so that it fits into the side panel. */
  private static final int WIDTH = 240;

  private EvaluationModel model;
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

    model = new EvaluationModel(evaluation, gameLevel);
    this.events = events;
    events.subscribe(this);
    loadEvaluation();
  }

  public void setCity(
      EvaluationView newEvaluation, IntSupplier newGameLevel, CityEventSource newEvents) {
    events.unsubscribe(this);
    model = new EvaluationModel(newEvaluation, newGameLevel);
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
    yesLbl.setText(model.getYesText());
    noLbl.setText(model.getNoText());

    List<ProblemRow> problems = model.getProblems();
    for (int i = 0; i < voterProblemLbl.length; i++) {
      boolean shown = i < problems.size();
      if (shown) {
        voterProblemLbl[i].setText(problems.get(i).name());
        voterCountLbl[i].setText(problems.get(i).votesText());
      }
      voterProblemLbl[i].setVisible(shown);
      voterCountLbl[i].setVisible(shown);
    }

    popLbl.setText(model.getPopulationText());
    deltaLbl.setText(model.getMigrationText());
    assessLbl.setText(model.getAssessedValueText());
    cityClassLbl.setText(model.getCityClassText());
    gameLevelLbl.setText(model.getGameLevelText());
    scoreLbl.setText(model.getScoreText());
    scoreDeltaLbl.setText(model.getScoreChangeText());
  }
}
