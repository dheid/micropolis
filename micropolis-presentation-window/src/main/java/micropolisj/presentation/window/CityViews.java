package micropolisj.presentation.window;

import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.views.panel.DemandIndicator;
import micropolisj.presentation.views.panel.EvaluationPane;
import micropolisj.presentation.views.panel.GraphsPane;
import micropolisj.presentation.views.panel.MessagesPane;
import micropolisj.presentation.views.panel.MiniMapPanel;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** The components that show the city being played. */
record CityViews(
    MicropolisDrawingArea map,
    MiniMapPanel miniMap,
    EvaluationPane evaluation,
    DemandIndicator demand,
    GraphsPane graphs,
    NotificationBoard notification,
    MessagesPane messages,
    StatusBarModel status) {

  /** Shows another city; afterwards none of the views keeps the previous one alive. */
  void show(City city) {
    MapSource shown = city.getMapSource();
    map.setCity(shown);
    miniMap.setCity(shown); // must change the mini map after the drawing area
    evaluation.setCity(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
    demand.setCity(city.getDemand(), city.getCityEvents());
    graphs.setCity(city.getHistory(), city.getCityEvents());
    notification.showCity(shown);
    messages.clear();
    showStatus(city);
  }

  /** Fills the status bar, which would otherwise stay empty until the simulation steps. */
  void showStatus(City city) {
    status.showCensus(city.getSimulation().time(), city.getPopulation().getAsInt());
    status.showFunds(city.getBudget());
  }
}
