// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.util.ResourceBundle;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.GridColumns;
import micropolisj.subsystem.platform.Spacing;

/**
 * The budget form: tax rate, funding levels and balance. Changes of the rates take effect at once;
 * the Esc key takes them back. Hosted by {@link BudgetDialog}.
 */
public final class BudgetPanel extends JPanel {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private final BudgetControl budget;
  private final Supplier<BudgetNumbers> forecast;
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
  private final BudgetOptions options;

  /** The primary action, which the dialog makes its default button. */
  @Getter private final JButton applyButton = new JButton(STRINGS.getString("budgetdlg.continue"));

  private final Runnable onClose;

  public BudgetPanel(
      BudgetControl budget,
      Supplier<BudgetNumbers> forecast,
      CitySettings settings,
      Runnable onClose) {
    super(new BorderLayout());
    this.onClose = onClose;
    this.budget = budget;
    this.forecast = forecast;
    originalRates = BudgetRates.from(budget);
    options = new BudgetOptions(settings);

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

    mainBox.add(BalanceTable.create(budget));

    JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
    mainBox.add(sep2);

    mainBox.add(options.pane());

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
    originalRates.restore(budget);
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

    budget.chooseCityTax(newTaxRate);
    budget.fundRoads(newRoadPct / 100.0);
    budget.fundPoliceStations(newPolicePct / 100.0);
    budget.fundFireStations(newFirePct / 100.0);

    loadBudgetNumbers(false);
  }

  private void loadBudgetNumbers(boolean updateEntries) {
    BudgetNumbers b = forecast.get();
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

    GridColumns grid =
        new GridColumns(
            column(0, 0.25, GridBagConstraints.LINE_START),
            column(1, 0.25, GridBagConstraints.LINE_END),
            column(2, 0.5, GridBagConstraints.LINE_END),
            column(3, 0.5, GridBagConstraints.LINE_END));

    grid.add(fundingRatesPane, 1, 0, new JLabel(STRINGS.getString("budgetdlg.funding_level_hdr")));
    grid.add(fundingRatesPane, 2, 0, new JLabel(STRINGS.getString("budgetdlg.requested_hdr")));
    grid.add(fundingRatesPane, 3, 0, new JLabel(STRINGS.getString("budgetdlg.allocation_hdr")));

    grid.addRow(
        fundingRatesPane,
        1,
        new JLabel(STRINGS.getString("budgetdlg.road_fund")),
        roadFundEntry,
        roadFundRequest,
        roadFundAlloc);
    grid.addRow(
        fundingRatesPane,
        2,
        new JLabel(STRINGS.getString("budgetdlg.police_fund")),
        policeFundEntry,
        policeFundRequest,
        policeFundAlloc);
    grid.addRow(
        fundingRatesPane,
        3,
        new JLabel(STRINGS.getString("budgetdlg.fire_fund")),
        fireFundEntry,
        fireFundRequest,
        fireFundAlloc);

    return fundingRatesPane;
  }

  private static GridBagConstraints column(int gridx, double weightx, int anchor) {
    return GridColumns.column(gridx, weightx, anchor, Spacing.insets(1, 4, 1, 4));
  }

  private JComponent makeTaxPane() {
    JPanel pane = new JPanel(new GridBagLayout());
    pane.setBorder(Spacing.border(0, 0, 8, 0));

    GridColumns grid =
        new GridColumns(
            column(0, 0.25, GridBagConstraints.LINE_START),
            column(1, 0.25, GridBagConstraints.LINE_END),
            column(2, 0.5, GridBagConstraints.LINE_END));

    grid.add(pane, 1, 0, new JLabel(STRINGS.getString("budgetdlg.tax_rate_hdr")));
    grid.add(pane, 2, 0, new JLabel(STRINGS.getString("budgetdlg.annual_receipts_hdr")));
    grid.addRow(
        pane,
        1,
        new JLabel(STRINGS.getString("budgetdlg.tax_revenue")),
        taxRateEntry,
        taxRevenueLbl);

    return pane;
  }

  private void onContinueClicked() {
    options.apply();
    onClose.run();
  }

  private void onResetClicked() {
    originalRates.restore(budget);
    loadBudgetNumbers(true);
    // showing the values rounded the funding to the whole percent of the sliders
    originalRates.restore(budget);
    loadBudgetNumbers(false);
  }
}
