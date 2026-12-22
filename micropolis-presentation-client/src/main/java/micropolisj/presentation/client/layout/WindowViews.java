// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.layout;

import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.minimap.MiniMapViewport;
import micropolisj.presentation.client.photo.PhotoMode;
import micropolisj.presentation.client.sidepanel.SidePanelState;

/**
 * What the player can show in the window beside the map: the parts that fold away, the cards of the
 * side panel and the map of the small map. The window draws it and the menu changes it.
 */
@Getter
public final class WindowViews {
  private final MiniMapModel miniMap;
  private final SidePanelState sidePanel = new SidePanelState();
  private final FoldingPart tools = FoldingPart.fixedSize();
  private final FoldingPart graphs = FoldingPart.foldedAtFirst();
  private final FoldingPart side = FoldingPart.resizable();
  private final PhotoMode photo = new PhotoMode();

  /** The small map shows the given city and moves the main map through the viewport. */
  public WindowViews(MapSource city, MiniMapViewport viewport) {
    miniMap = new MiniMapModel(city, viewport);
  }

  /** Shows the map on the small map, unfolding what hides it. */
  public void showMap(MapState map) {
    miniMap.select(map);
    unfoldSide();
    if (sidePanel.view().miniMapFolded()) {
      sidePanel.toggleMiniMap();
    }
  }

  /** Folds the shown evaluation, or shows one that is hidden. */
  public void toggleEvaluation() {
    if (shown().evaluation()) {
      sidePanel.toggleEvaluation();
    } else {
      showEvaluation();
    }
  }

  /** Shows the evaluation, unfolding what hides it; a shown one stays. */
  public void showEvaluation() {
    unfoldSide();
    sidePanel.showEvaluation();
  }

  public ShownViews shown() {
    return new ShownViews(
        miniMap.getState(),
        !side.isFolded() && !sidePanel.view().evaluationFolded(),
        !graphs.isFolded(),
        !tools.isFolded(),
        !side.isFolded());
  }

  /** Calls the listener after any change that may show in {@link #shown}. */
  public void subscribe(Runnable listener) {
    miniMap.subscribe(listener);
    sidePanel.subscribe(listener);
    List.of(tools, graphs, side).forEach(part -> part.subscribe(listener));
  }

  private void unfoldSide() {
    if (side.isFolded()) {
      side.toggle();
    }
  }
}
