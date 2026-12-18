package micropolisj.testing;

import javax.swing.JScrollPane;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.views.panel.EvaluationPane;
import micropolisj.presentation.views.panel.GraphsPane;
import micropolisj.presentation.views.panel.MiniMapPanel;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** The panels and dialogs of a city, built from its parts as the main window does. */
public final class CityPanels {

  private CityPanels() {}

  public static EvaluationPane evaluationPane(City city) {
    return new EvaluationPane(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
  }

  public static GraphsPane graphsPane(City city) {
    return new GraphsPane(city.getHistory(), city.getCityEvents());
  }

  public static NotificationBoard notificationBoard(City city) {
    return new NotificationBoard(city.getMapSource());
  }

  public static MiniMapPanel miniMapPanel(
      City city, MicropolisDrawingArea map, JScrollPane scroll) {
    return new MiniMapPanel(city.getMapSource(), map, scroll);
  }
}
