package micropolisj.presentation.client.tutorial;

import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.tool.ToolFeedback;

/**
 * Tells the tutorial what the player does in the window that the city does not store. Without a
 * running lesson this changes nothing and costs a comparison of a few numbers.
 */
public final class TutorialReports {

  private TutorialReports() {}

  /** Reports every move and zoom of the player on {@code view} and every opened evaluation. */
  public static void watch(Tutorial tutorial, MapView view, WindowViews views) {
    view.subscribe(new MapMoveReport(tutorial, view));
    EvaluationReport evaluation = new EvaluationReport(tutorial, views);
    views.getSidePanel().subscribe(evaluation);
    views.getSide().subscribe(evaluation);
    OverlayReport overlays = new OverlayReport(tutorial, views.getMiniMap());
    views.getMiniMap().subscribe(overlays);
    tutorial.subscribe(overlays);
  }

  /** The {@code effects} of the tools, which the tutorial hears of as well. */
  public static ToolFeedback following(ToolFeedback effects, Tutorial tutorial) {
    return new TutorialToolFeedback(effects, tutorial);
  }
}
