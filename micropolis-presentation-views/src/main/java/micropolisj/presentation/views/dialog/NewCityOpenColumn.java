// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import java.net.URI;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JRootPane;
import javax.swing.JTextArea;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.ManualAddress;
import micropolisj.subsystem.platform.Browser;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import org.jspecify.annotations.Nullable;

/**
 * The right column of the "new city" window: continuing the last city, opening another one, the
 * manual, the settings and cancelling. It also decides which button is the default.
 */
public final class NewCityOpenColumn {
  private static final int GAP = 8;
  private static final int BLOCK_GAP = 2 * GAP;
  private static final int CANCEL_GAP = 3 * GAP;

  @Getter(AccessLevel.PACKAGE)
  private final StackedPanel column = new StackedPanel();

  private final JButton foundButton;
  private final Browser browser;
  private final JTextArea address = addressArea();
  private @Nullable JButton continueButton;
  private @Nullable JComponent continueBlock;
  private Consumer<JButton> defaultButtonTarget = button -> {};

  NewCityOpenColumn(
      boolean showCancelOption, JButton foundButton, NewCityActions actions, Browser browser) {
    this.foundButton = foundButton;
    this.browser = browser;

    column.addRow(StackedPanel.heading(GuiStrings.STRINGS.getString("welcome.open_city")), 0);
    column.addRow(button("welcome.load_city", actions.onLoad()), GAP);
    column.addRow(button("welcome.samples", actions.onSamples()), GAP);
    column.addRow(button("welcome.scenarios", actions.onScenarios()), GAP);
    column.addGlue();
    column.addRow(manualLink(), BLOCK_GAP);
    column.addRow(button("menu.options.settings", actions.onSettings()), GAP);
    column.addRow(address, GAP);
    if (showCancelOption) {
      column.addTrailingRow(button("welcome.cancel", actions.onLeave()), CANCEL_GAP);
    }
  }

  private JButton manualLink() {
    String label = GuiStrings.STRINGS.getString("welcome.manual");
    JButton link = new JButton(label + " ↗");
    link.getAccessibleContext()
        .setAccessibleName(
            MessageFormat.format(GuiStrings.STRINGS.getString("about.opens_browser"), label));
    link.setToolTipText(manualAddress());
    link.addActionListener(evt -> openManual());
    return link;
  }

  private static String manualAddress() {
    return ManualAddress.forLocale(Locale.getDefault());
  }

  /** Opens the manual, or shows its address to copy where no browser starts. */
  private void openManual() {
    String manual = manualAddress();
    if (browser.open(URI.create(manual))) {
      address.setVisible(false);
      return;
    }
    address.setText(GuiStrings.STRINGS.getString("about.no_browser") + "\n" + manual);
    address.setVisible(true);
    address.requestFocusInWindow();
    address.select(address.getText().length() - manual.length(), address.getText().length());
    column.revalidate();
  }

  private static JTextArea addressArea() {
    JTextArea area = new JTextArea();
    area.setEditable(false);
    area.setOpaque(false);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    area.setFont(new JLabel().getFont());
    area.setVisible(false);
    return area;
  }

  private static JButton button(String key, Runnable action) {
    JButton button = new JButton(GuiStrings.STRINGS.getString(key));
    button.addActionListener(evt -> action.run());
    return button;
  }

  /**
   * Offers to continue the city played last, which then is the default choice.
   *
   * @param onContinue opens it and answers whether that worked; if not, the offer is withdrawn
   */
  public void offerContinue(String cityName, BooleanSupplier onContinue) {
    String title = GuiStrings.STRINGS.getString("welcome.continue");
    JButton button = new JButton(title);
    button.getAccessibleContext().setAccessibleDescription(cityName);
    button.addActionListener(evt -> {
      if (!onContinue.getAsBoolean()) {
        withdrawContinue();
      }
    });

    StackedPanel highlight = new StackedPanel();
    highlight.setBorder(
        BorderFactory.createCompoundBorder(
            ThemeLineBorder.rounded(), Spacing.border(BLOCK_GAP, BLOCK_GAP, BLOCK_GAP, BLOCK_GAP)));
    highlight.addRow(new JLabel(cityName), 0);
    highlight.addRow(button, GAP);

    StackedPanel block = new StackedPanel();
    block.addRow(StackedPanel.heading(title), 0);
    block.addRow(highlight, GAP);

    continueButton = button;
    continueBlock = block;
    column.addTopRow(block, BLOCK_GAP);
  }

  private void withdrawContinue() {
    column.remove(continueBlock);
    continueBlock = null;
    continueButton = null;
    defaultButtonTarget.accept(defaultButton());
    focusDefaultButton();
    column.revalidate();
    column.repaint();
  }

  /** Makes continuing, or else founding, the default button, so that Enter starts the game. */
  public void makeDefaultButtonOf(JRootPane rootPane) {
    defaultButtonTarget = rootPane::setDefaultButton;
    defaultButtonTarget.accept(defaultButton());
  }

  /** Moves the keyboard focus to the default button, so that the first key press acts on it. */
  public void focusDefaultButton() {
    defaultButton().requestFocusInWindow();
  }

  private JButton defaultButton() {
    return continueButton == null ? foundButton : continueButton;
  }
}
