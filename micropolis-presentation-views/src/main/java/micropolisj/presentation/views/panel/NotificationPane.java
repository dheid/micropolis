// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import java.awt.BorderLayout;
import java.awt.Container;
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
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.notification.NotificationModel;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.ThemeLineBorder;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Panel that explains an event and shows where it happened. */
public final class NotificationPane extends JPanel {
  private static final int VIEWPORT_EDGE = 160;

  /** The widest line of the text before the panel around it has a width, as in a picture. */
  private static final int TEXT_WIDTH = 240;

  /** The room on either side of the text. */
  private static final int TEXT_SIDE = 4;

  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private final JLabel headerLbl;
  private final JPanel mapBox;
  private final JViewport mapViewport;
  private final MicropolisDrawingArea mapView;
  private final JPanel mainPane;
  private @Nullable JComponent infoPane;

  /** Told whenever the notification is shown or hidden, so that a panel can make room for it. */
  @Setter private transient Runnable visibilityListener = () -> {};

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

  private void showPlace(@Nullable CityLocation place) {
    if (place == null) {
      mapBox.setVisible(false);
      return;
    }
    Dimension sz = Spacing.size(VIEWPORT_EDGE, VIEWPORT_EDGE);

    mapBox.setVisible(true);
    mapBox.setVisible(true);
    Rectangle r = mapView.getTileBounds(place.getX(), place.getY());

    mapViewport.setViewPosition(
        new Point(r.x + r.width / 2 - sz.width / 2, r.y + r.height / 2 - sz.height / 2));
  }

  /** Opens the notice of a message that has one, without a map if it has no place. */
  public void cityMessage(MicropolisMessage msg, @Nullable CityLocation loc) {
    if (NotificationModel.opensNotice(msg)) {
      showNotice(NotificationModel.ofMessage(msg, loc));
    }
  }

  public void showMessage(MicropolisMessage msg, int xpos, int ypos) {
    showNotice(NotificationModel.ofMessage(msg, new CityLocation(xpos, ypos)));
  }

  private void showNotice(Notice notice) {
    headerLbl.setText(notice.title());
    NotificationHeading.colorFor(headerLbl, notice.kind());
    showPlace(notice.location());

    // the details hold markup of their own
    JLabel detail = new WrappedLabel(notice.detail(), this::textWidth);
    detail.setBorder(Spacing.border(8, TEXT_SIDE, 8, TEXT_SIDE));
    replaceDetail(detail);

    setVisible(true);
  }

  /** As wide as the panel that holds the notification, so that the text uses its whole width. */
  private int textWidth() {
    Container holder = getParent();
    int width = holder == null ? 0 : holder.getWidth();
    if (width == 0) {
      return Spacing.length(TEXT_WIDTH);
    }
    return width - Spacing.length(2 * TEXT_SIDE);
  }

  @Override
  public void setVisible(boolean shown) {
    super.setVisible(shown);
    visibilityListener.run();
  }

  private void replaceDetail(JComponent detail) {
    if (infoPane != null) {
      mainPane.remove(infoPane);
    }
    infoPane = detail;
    mainPane.add(detail, BorderLayout.CENTER);
  }

  public void showZoneStatus(int xpos, int ypos, ZoneStatus zone) {
    Notice notice = NotificationModel.ofQuery(new CityLocation(xpos, ypos));
    headerLbl.setText(notice.title());
    NotificationHeading.colorFor(headerLbl, notice.kind());
    showPlace(notice.location());

    replaceDetail(ZoneStatusTable.create(zone));

    setVisible(true);
  }
}
