package micropolisj.presentation.client.map;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.PlannedTilesView;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.presentation.client.tool.ReachKind;
import micropolisj.presentation.client.tool.ToolMapView;
import org.jspecify.annotations.Nullable;

/**
 * What the tools show on the large map: the cursor in the colors of the tool and the tiles a stroke
 * would build. A front end draws it and listens for changes.
 */
public final class MapToolLayer implements ToolMapView {
  private final List<Runnable> listeners = new ArrayList<>();
  private @Nullable ToolMark cursor;
  private @Nullable PlannedTilesView preview;

  /** The places that the station about to be built would reach, in the order of the search. */
  @Getter private Set<CityLocation> reach = ImmutableSet.of();

  /** What the places of the reach are. */
  @Getter private ReachKind reachKind = ReachKind.ROADS;

  @Override
  public void showCursor(
      CityRect area,
      @Nullable MicropolisTool tool,
      Set<CityLocation> blocked,
      Set<SiteNeed> missing) {
    replaceCursor(
        new ToolMark(
            CursorArea.covering(area),
            tool == null ? ToolCursorPalette.plain() : ToolCursorPalette.forTool(tool),
            blocked,
            missing));
  }

  @Override
  public void hideNeeds() {
    ToolMark shown = cursor;
    if (shown != null) {
      replaceCursor(new ToolMark(shown.area(), shown.colors(), shown.blocked(), Set.of()));
    }
  }

  @Override
  public void showReach(ReachKind kind, Set<CityLocation> places) {
    if (kind != reachKind || !reach.equals(places)) {
      reach = ImmutableSet.copyOf(places);
      reachKind = kind;
      listeners.forEach(Runnable::run);
    }
  }

  @Override
  public void hideCursor() {
    hideReach();
    replaceCursor(null);
  }

  @Override
  public void showPreview(ToolPreview plan) {
    preview = plan;
    listeners.forEach(Runnable::run);
  }

  @Override
  public void hidePreview() {
    preview = null;
    listeners.forEach(Runnable::run);
  }

  /** The cursor of the tool, if it is shown. */
  public Optional<ToolMark> getCursor() {
    return Optional.ofNullable(cursor);
  }

  /** What the stroke being drawn would build, if one is drawn. */
  public Optional<PlannedTilesView> getPreview() {
    return Optional.ofNullable(preview);
  }

  /** Calls the listener whenever the cursor or the preview changes; the result stops it. */
  public Runnable subscribe(Runnable changed) {
    listeners.add(changed);
    return () -> listeners.remove(changed);
  }

  private void replaceCursor(@Nullable ToolMark newCursor) {
    if (!Objects.equals(cursor, newCursor)) {
      cursor = newCursor;
      listeners.forEach(Runnable::run);
    }
  }
}
