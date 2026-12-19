package micropolisj.presentation.client.loop;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/** Records the period and the ticks that the simulation loop reports for the map's motion. */
class TickRecordingListener implements SimulationListener {
  @Getter private final List<String> events = new ArrayList<>();

  @Override
  public void budgetDue() {
    // not of interest here
  }

  @Override
  public void stepped() {
    // not of interest here
  }

  @Override
  public void shake(int step) {
    // not of interest here
  }

  @Override
  public void tickPeriod(int millis) {
    events.add("period " + millis);
  }

  @Override
  public void ticked() {
    events.add("tick");
  }
}
