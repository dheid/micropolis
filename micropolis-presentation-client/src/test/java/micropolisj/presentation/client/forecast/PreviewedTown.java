package micropolisj.presentation.client.forecast;

import java.util.List;
import java.util.concurrent.Executor;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.RecordingToolFeedback;
import micropolisj.presentation.client.tool.RecordingToolMapView;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolOutcome;

/** A player with tools in a modern city, who has the preview switched on. */
@Getter
final class PreviewedTown {
  /** Free land for every building. */
  static final CityLocation FREE = new CityLocation(40, 40);

  @Setter private boolean on = true;
  private final City city = new ForecastTown().getCity();
  private final FakeForecaster forecaster = new FakeForecaster();
  private final RecordingToolFeedback feedback = new RecordingToolFeedback();
  private final PreviewMode previews;
  private final ToolOutcome outcome =
      new ToolOutcome(
          city::getToolTarget,
          city::getCityMap,
          feedback,
          line -> {},
          stroke -> new DemolitionWarning(0, /* undoable= */ false),
          move -> {});
  private final ToolController tools =
      new ToolController(
          new RecordingToolMapView(), city::getToolTarget, outcome, new ChalkPen(new ChalkBoard()));

  PreviewedTown() {
    this(Runnable::run);
  }

  PreviewedTown(Executor ui) {
    previews =
        new PreviewMode(this::isOn, city.getStorage().getCheckpoints()::capture, forecaster, ui);
    previews.connect(tools, outcome);
  }

  PreviewedTown uses(MicropolisTool tool, CityLocation place) {
    tools.setTool(tool);
    tools.beginAt(place.getX(), place.getY());
    tools.finishDrawing();
    return this;
  }

  PreviewedTown previewsAPoliceStation() {
    return uses(MicropolisTool.POLICE, FREE);
  }

  List<String> events() {
    return feedback.getEvents();
  }
}
