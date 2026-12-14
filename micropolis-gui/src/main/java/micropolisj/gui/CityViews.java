package micropolisj.gui;

import micropolisj.engine.Micropolis;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.panel.MessagesPane;
import micropolisj.gui.panel.MiniMapPanel;
import micropolisj.gui.panel.NotificationPane;
import micropolisj.gui.render.MapSource;
import micropolisj.gui.render.MicropolisDrawingArea;

/** The components that show the city being played. */
record CityViews(
    MicropolisDrawingArea map,
    MiniMapPanel miniMap,
    EvaluationPane evaluation,
    DemandIndicator demand,
    GraphsPane graphs,
    NotificationPane notification,
    MessagesPane messages) {

  /** Shows another city; afterwards none of the views keeps the previous one alive. */
  void show(Micropolis city) {
    MapSource shown = MapSource.from(city);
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
  }
}
