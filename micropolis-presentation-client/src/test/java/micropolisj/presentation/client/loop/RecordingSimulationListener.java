package micropolisj.presentation.client.loop;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/** Records what the simulation loop reports. */
class RecordingSimulationListener implements SimulationListener {
  static final String STEP = "stepped";

  @Getter private final List<String> events = new ArrayList<>();

  @Override
  public void budgetDue() {
    events.add("budget");
  }

  @Override
  public void stepped() {
    events.add(STEP);
  }

  @Override
  public void shake(int step) {
    events.add("shake " + step);
  }
}
