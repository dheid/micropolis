package micropolisj.gui;

import micropolisj.engine.Micropolis;

/** The components that show the city being played. */
record CityViews(
    MicropolisDrawingArea map,
    MiniMapPanel miniMap,
    EvaluationPane evaluation,
    DemandIndicator demand,
    GraphsPane graphs,
    NotificationPane notification) {

  /** Shows another city; afterwards none of the views keeps the previous one alive. */
  void show(Micropolis city) {
    map.setEngine(city);
    miniMap.setEngine(city); // must change the mini map after the drawing area
    evaluation.setEngine(city);
    demand.setEngine(city);
    graphs.setEngine(city);
    notification.showCity(city);
  }
}
