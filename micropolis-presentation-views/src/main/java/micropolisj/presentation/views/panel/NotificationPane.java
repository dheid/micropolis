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
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ResourceBundle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Panel that explains an event and shows where it happened. */
public final class NotificationPane extends JPanel {
  private static final int VIEWPORT_EDGE = 160;

  /** The widest line of the text, so that it fits into the side panel. */
  private static final int TEXT_WIDTH = 240;

  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final ResourceBundle MESSAGE_STRINGS = new LocalizedBundle("strings.CityMessages");
  private final JLabel headerLbl;
  private final JPanel mapBox;
  private final JViewport mapViewport;
  private final MicropolisDrawingArea mapView;
  private final JPanel mainPane;
  private @Nullable JComponent infoPane;

  public NotificationPane(MapSource city) {
    super(new BorderLayout());
    setVisible(false);

    headerLbl = new JLabel();
    headerLbl.setOpaque(true);
    headerLbl.setHorizontalAlignment(SwingConstants.CENTER);
    headerLbl.setBorder(Spacing.border(4, 8, 4, 8));
    add(headerLbl, BorderLayout.PAGE_START);

    JButton dismissBtn = new JButton(STRINGS.getString("notification.dismiss"));
    dismissBtn.addActionListener(evt -> setVisible(false));
    add(dismissBtn, BorderLayout.PAGE_END);

    mainPane = new JPanel(new BorderLayout());
    add(mainPane, BorderLayout.CENTER);

    // above the text, so that the text has the whole width of the narrow side panel
    mapBox = new JPanel(new GridBagLayout());
    mapBox.setBorder(Spacing.border(8, 4, 0, 4));
    mainPane.add(mapBox, BorderLayout.PAGE_START);

    mapViewport = new JViewport();
    Dimension viewportSize = Spacing.size(VIEWPORT_EDGE, VIEWPORT_EDGE);
    mapViewport.setPreferredSize(viewportSize);
    mapViewport.setMaximumSize(viewportSize);
    mapViewport.setMinimumSize(viewportSize);
    // a frame of its own, because a viewport takes no border
    JPanel frame = new JPanel(new BorderLayout());
    frame.setBorder(ThemeLineBorder.hairline());
    frame.add(mapViewport);
    mapBox.add(frame);

    mapView = new MicropolisDrawingArea(city);
    mapViewport.setView(mapView);
  }

  /** Dismisses the notification and lets go of the city it was about. */
  public void showCity(MapSource city) {
    mapView.setCity(city);
    setVisible(false);
  }

  /** Lets go of the city of a panel that is not used any more. */
  public void dispose() {
    mapView.dispose();
  }

  private void setPicture(int xpos, int ypos) {
    Dimension sz = Spacing.size(VIEWPORT_EDGE, VIEWPORT_EDGE);

    mapBox.setVisible(true);
    Rectangle r = mapView.getTileBounds(xpos, ypos);

    mapViewport.setViewPosition(
        new Point(r.x + r.width / 2 - sz.width / 2, r.y + r.height / 2 - sz.height / 2));
  }

  /** Opens the notice of a message that has one, without a map if it has no place. */
  public void cityMessage(MicropolisMessage msg, @Nullable CityLocation loc) {
    if (!msg.isUseNotificationPane()) {
      return;
    }
    if (loc != null) {
      showMessage(msg, loc.getX(), loc.getY());
      return;
    }
    mapBox.setVisible(false);
    showDetail(msg);
  }

  public void showMessage(MicropolisMessage msg, int xpos, int ypos) {
    setPicture(xpos, ypos);
    showDetail(msg);
  }

  private void showDetail(MicropolisMessage msg) {
    headerLbl.setText(MESSAGE_STRINGS.getString(msg.name() + ".title"));
    colorHeader(kindOf(msg));

    // the details hold markup of their own
    JLabel detail =
        new WrappedLabel(
            "<p>" + MESSAGE_STRINGS.getString(msg.name() + ".detail") + "</p>", TEXT_WIDTH);
    detail.setBorder(Spacing.border(8, 4, 8, 4));
    replaceDetail(detail);

    setVisible(true);
  }

  private static String kindOf(MicropolisMessage message) {
    if (message.isPraise()) {
      return "milestone";
    }
    return switch (message) {
      case POP_2K_REACHED,
          POP_10K_REACHED,
          POP_50K_REACHED,
          POP_100K_REACHED,
          POP_500K_REACHED,
          SCENARIO_WON ->
          "milestone";
      default -> "alert";
    };
  }

  // a style is applied again when the theme changes, a color set directly would stay
  private void colorHeader(String kind) {
    headerLbl.putClientProperty(
        FlatClientProperties.STYLE,
        "foreground: $Micropolis.notification.foreground;"
            + " background: $Micropolis.notification."
            + kind
            + ".background");
  }

  private void replaceDetail(JComponent detail) {
    if (infoPane != null) {
      mainPane.remove(infoPane);
    }
    infoPane = detail;
    mainPane.add(detail, BorderLayout.CENTER);
  }

  public void showZoneStatus(int xpos, int ypos, ZoneStatus zone) {
    headerLbl.setText(STRINGS.getString("notification.query_hdr"));
    colorHeader("query");

    setPicture(xpos, ypos);

    replaceDetail(ZoneStatusTable.create(zone));

    setVisible(true);
  }
}
