// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.util.ResourceBundle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeListener;
import lombok.Getter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.platform.Spacing;
import micropolisj.gui.text.GameFormats;
import micropolisj.gui.text.GuiStrings;

/**
 * The budget form: tax rate, funding levels and balance. Changes of the rates take effect at once;
 * the Esc key takes them back. Hosted by {@link BudgetDialog}.
 */
public final class BudgetPanel extends JPanel {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private final Micropolis engine;
  private final JSpinner taxRateEntry;
  private final BudgetRates originalRates;
  private final JLabel roadFundRequest = new JLabel();
  private final JLabel roadFundAlloc = new JLabel();
  private final JSlider roadFundEntry;
  private final JLabel policeFundRequest = new JLabel();
  private final JLabel policeFundAlloc = new JLabel();
  private final JSlider policeFundEntry;
  private final JLabel fireFundRequest = new JLabel();
  private final JLabel fireFundAlloc = new JLabel();
  private final JSlider fireFundEntry;
  private final JLabel taxRevenueLbl = new JLabel();
  private final JCheckBox autoBudgetBtn = new JCheckBox(STRINGS.getString("budgetdlg.auto_budget"));
  private final JCheckBox pauseBtn = new JCheckBox(STRINGS.getString("budgetdlg.pause_game"));

  /** The primary action, which the dialog makes its default button. */
  @Getter private final JButton applyButton = new JButton(STRINGS.getString("budgetdlg.continue"));

  private final Runnable onClose;

  public BudgetPanel(Micropolis engine, Runnable onClose) {
    super(new BorderLayout());
    this.onClose = onClose;
    this.engine = engine;
    originalRates = BudgetRates.from(engine.getBudget());

    // give text fields of the fund-level spinners a minimum size
    taxRateEntry = new JSpinner(new SpinnerNumberModel(7, 0, 20, 1));

    // widgets to set funding levels
    roadFundEntry = new JSlider(SwingConstants.HORIZONTAL, 0, 100, 100);
    adjustSliderSize(roadFundEntry);
    fireFundEntry = new JSlider(SwingConstants.HORIZONTAL, 0, 100, 100);
    adjustSliderSize(fireFundEntry);
    policeFundEntry = new JSlider(SwingConstants.HORIZONTAL, 0, 100, 100);
    adjustSliderSize(policeFundEntry);

    Box mainBox = new Box(BoxLayout.PAGE_AXIS);
    mainBox.setBorder(Spacing.border(8, 8, 8, 8));
    add(mainBox, BorderLayout.CENTER);

    mainBox.add(makeTaxPane());

    JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
    mainBox.add(sep);

    mainBox.add(makeFundingRatesPane());

    JSeparator sep1 = new JSeparator(SwingConstants.HORIZONTAL);
    mainBox.add(sep1);

    mainBox.add(BalanceTable.create(engine));

    JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
    mainBox.add(sep2);

    mainBox.add(makeOptionsPane());

    JPanel buttonPane = new JPanel();
    add(buttonPane, BorderLayout.PAGE_END);

    JButton resetBtn = new JButton(STRINGS.getString("budgetdlg.reset"));
    resetBtn.addActionListener(ev -> onResetClicked());
    buttonPane.add(resetBtn);

    // the primary action stands at the far right
    applyButton.addActionListener(ev -> onContinueClicked());
    buttonPane.add(applyButton);

    loadBudgetNumbers(true);

    registerKeyboardAction(
        event -> cancel(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), WHEN_IN_FOCUSED_WINDOW);

    // listening only now, so that showing the budget does not round the funding of the city
    ChangeListener change = ev -> applyChange();
    taxRateEntry.addChangeListener(change);
    roadFundEntry.addChangeListener(change);
    fireFundEntry.addChangeListener(change);
    policeFundEntry.addChangeListener(change);
  }

  /** Takes back all changes and closes, the safe way out of the dialog. */
  void cancel() {
    originalRates.restore(engine.getBudget());
    onClose.run();
  }

  /**
   * Unties the entries of a panel that is not used any more: Swing holds on to the sliders it
   * painted last, which must not keep the panel and its city.
   */
  public void dispose() {
    for (ChangeListener listener : taxRateEntry.getChangeListeners()) {
      taxRateEntry.removeChangeListener(listener);
    }
    for (JSlider entry : new JSlider[] {roadFundEntry, fireFundEntry, policeFundEntry}) {
      for (ChangeListener listener : entry.getChangeListeners()) {
        entry.removeChangeListener(listener);
      }
    }
    removeAll();
  }

  private static void adjustSliderSize(JSlider slider) {
    Dimension sz = slider.getPreferredSize();
    slider.setPreferredSize(new Dimension(Spacing.length(80), sz.height));
  }

  private void applyChange() {
    int newTaxRate = ((Number) taxRateEntry.getValue()).intValue();
    int newRoadPct = ((Number) roadFundEntry.getValue()).intValue();
    int newPolicePct = ((Number) policeFundEntry.getValue()).intValue();
    int newFirePct = ((Number) fireFundEntry.getValue()).intValue();

    engine.getBudget().setCityTax(newTaxRate);
    engine.getBudget().setRoadPercent(newRoadPct / 100.0);
    engine.getBudget().setPolicePercent(newPolicePct / 100.0);
    engine.getBudget().setFirePercent(newFirePct / 100.0);

    loadBudgetNumbers(false);
  }

  private void loadBudgetNumbers(boolean updateEntries) {
    BudgetNumbers b = engine.generateBudget();
    if (updateEntries) {
      taxRateEntry.setValue(b.getTaxRate());
      roadFundEntry.setValue((int) Math.round(b.getRoadPercent() * 100.0));
      policeFundEntry.setValue((int) Math.round(b.getPolicePercent() * 100.0));
      fireFundEntry.setValue((int) Math.round(b.getFirePercent() * 100.0));
    }

    taxRevenueLbl.setText(GameFormats.funds(b.getTaxIncome()));

    roadFundRequest.setText(GameFormats.funds(b.getRoadRequest()));
    roadFundAlloc.setText(GameFormats.funds(b.getRoadFunded()));

    policeFundRequest.setText(GameFormats.funds(b.getPoliceRequest()));
    policeFundAlloc.setText(GameFormats.funds(b.getPoliceFunded()));

    fireFundRequest.setText(GameFormats.funds(b.getFireRequest()));
    fireFundAlloc.setText(GameFormats.funds(b.getFireFunded()));
  }

  private JComponent makeFundingRatesPane() {
    JPanel fundingRatesPane = new JPanel(new GridBagLayout());
    fundingRatesPane.setBorder(Spacing.border(8, 0, 8, 0));

    GridBagConstraints c0 = new GridBagConstraints();
    c0.gridx = 0;
    c0.weightx = 0.25;
    c0.anchor = GridBagConstraints.LINE_START;
    GridBagConstraints c1 = new GridBagConstraints();
    c1.gridx = 1;
    c1.weightx = 0.25;
    c1.anchor = GridBagConstraints.LINE_END;
    GridBagConstraints c2 = new GridBagConstraints();
    c2.gridx = 2;
    c2.weightx = 0.5;
    c2.anchor = GridBagConstraints.LINE_END;
    GridBagConstraints c3 = new GridBagConstraints();
    c0.insets = c1.insets = c2.insets = c3.insets = Spacing.insets(1, 4, 1, 4);
    c3.gridx = 3;
    c3.weightx = 0.5;
    c3.anchor = GridBagConstraints.LINE_END;

    c1.gridy = c2.gridy = c3.gridy = 0;
    fundingRatesPane.add(new JLabel(STRINGS.getString("budgetdlg.funding_level_hdr")), c1);
    fundingRatesPane.add(new JLabel(STRINGS.getString("budgetdlg.requested_hdr")), c2);
    fundingRatesPane.add(new JLabel(STRINGS.getString("budgetdlg.allocation_hdr")), c3);

    c0.gridy = c1.gridy = c2.gridy = c3.gridy = 1;
    fundingRatesPane.add(new JLabel(STRINGS.getString("budgetdlg.road_fund")), c0);
    fundingRatesPane.add(roadFundEntry, c1);
    fundingRatesPane.add(roadFundRequest, c2);
    fundingRatesPane.add(roadFundAlloc, c3);

    c0.gridy = c1.gridy = c2.gridy = c3.gridy = 2;
    fundingRatesPane.add(new JLabel(STRINGS.getString("budgetdlg.police_fund")), c0);
    fundingRatesPane.add(policeFundEntry, c1);
    fundingRatesPane.add(policeFundRequest, c2);
    fundingRatesPane.add(policeFundAlloc, c3);

    c0.gridy = c1.gridy = c2.gridy = c3.gridy = 3;
    fundingRatesPane.add(new JLabel(STRINGS.getString("budgetdlg.fire_fund")), c0);
    fundingRatesPane.add(fireFundEntry, c1);
    fundingRatesPane.add(fireFundRequest, c2);
    fundingRatesPane.add(fireFundAlloc, c3);

    return fundingRatesPane;
  }

  private JComponent makeOptionsPane() {
    JPanel optionsPane = new JPanel(new GridBagLayout());
    optionsPane.setBorder(Spacing.border(8, 0, 0, 0));

    GridBagConstraints c0 = new GridBagConstraints();
    GridBagConstraints c1 = new GridBagConstraints();
    c0.insets = c1.insets = Spacing.insets(1, 4, 1, 4);

    c0.gridx = 0;
    c1.gridx = 1;
    c0.anchor = c1.anchor = GridBagConstraints.LINE_START;
    c0.gridy = c1.gridy = 0;
    c0.weightx = c1.weightx = 0.5;
    optionsPane.add(autoBudgetBtn, c0);
    optionsPane.add(pauseBtn, c1);

    autoBudgetBtn.setSelected(engine.getOptions().autoBudget());
    pauseBtn.setSelected(engine.getOptions().simSpeed() == Speed.PAUSED);

    return optionsPane;
  }

  private JComponent makeTaxPane() {
    JPanel pane = new JPanel(new GridBagLayout());
    pane.setBorder(Spacing.border(0, 0, 8, 0));

    GridBagConstraints c0 = new GridBagConstraints();
    GridBagConstraints c1 = new GridBagConstraints();
    GridBagConstraints c2 = new GridBagConstraints();
    c0.insets = c1.insets = c2.insets = Spacing.insets(1, 4, 1, 4);

    c0.gridx = 0;
    c0.anchor = GridBagConstraints.LINE_START;
    c0.weightx = 0.25;
    c1.gridx = 1;
    c1.anchor = GridBagConstraints.LINE_END;
    c1.weightx = 0.25;
    c2.gridx = 2;
    c2.anchor = GridBagConstraints.LINE_END;
    c2.weightx = 0.5;

    c0.gridy = c1.gridy = c2.gridy = 0;
    pane.add(new JLabel(STRINGS.getString("budgetdlg.tax_rate_hdr")), c1);
    pane.add(new JLabel(STRINGS.getString("budgetdlg.annual_receipts_hdr")), c2);

    c0.gridy = c1.gridy = c2.gridy = 1;
    pane.add(new JLabel(STRINGS.getString("budgetdlg.tax_revenue")), c0);
    pane.add(taxRateEntry, c1);
    pane.add(taxRevenueLbl, c2);

    return pane;
  }

  private void onContinueClicked() {
    if (autoBudgetBtn.isSelected() != engine.getOptions().autoBudget()) {
      engine.getSettings().toggleAutoBudget();
    }
    if (pauseBtn.isSelected() && engine.getOptions().simSpeed() != Speed.PAUSED) {
      engine.getSettings().setSpeed(Speed.PAUSED);
    } else if (!pauseBtn.isSelected() && engine.getOptions().simSpeed() == Speed.PAUSED) {
      engine.getSettings().setSpeed(Speed.NORMAL);
    }

    onClose.run();
  }

  private void onResetClicked() {
    originalRates.restore(engine.getBudget());
    loadBudgetNumbers(true);
    // showing the values rounded the funding to the whole percent of the sliders
    originalRates.restore(engine.getBudget());
    loadBudgetNumbers(false);
  }
}
