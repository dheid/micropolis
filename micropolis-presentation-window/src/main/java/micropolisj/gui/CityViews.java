package micropolisj.gui;

import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.panel.MessagesPane;
import micropolisj.gui.panel.MiniMapPanel;
import micropolisj.gui.panel.NotificationPane;
import micropolisj.gui.panel.StatusPanel;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** The components that show the city being played. */
record CityViews(
    MicropolisDrawingArea map,
    MiniMapPanel miniMap,
    EvaluationPane evaluation,
    DemandIndicator demand,
    GraphsPane graphs,
    NotificationPane notification,
    MessagesPane messages,
    StatusPanel status) {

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

  /** Fills the status panel, which would otherwise stay empty until the simulation steps. */
  void showStatus(City city) {
    status.showCensus(city.getSimulation().time(), city.getPopulation().getAsInt());
    status.showFunds(city.getBudget());
  }
}
