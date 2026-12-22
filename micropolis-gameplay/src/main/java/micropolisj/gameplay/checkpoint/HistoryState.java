package micropolisj.gameplay.checkpoint;

import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.statistics.History;

/** The graphs of the city; its chronicle is one of the values of the city file. */
@RequiredArgsConstructor
final class HistoryState implements Checkpointed {

  private final History history;

  @Override
  public void sync(StateCursor state) {
    history.setCityTime(state.sync(history.getCityTime()));
    state.syncAll(history.getRes());
    state.syncAll(history.getCom());
    state.syncAll(history.getInd());
    state.syncAll(history.getMoney());
    state.syncAll(history.getPollution());
    state.syncAll(history.getCrime());
    state.since(
        StateLayout.TRAFFIC_HISTORY,
        traffic -> traffic.syncAll(history.getTraffic()),
        () -> Arrays.fill(history.getTraffic(), 0));
    state.since(
        StateLayout.POWER_HISTORY,
        power -> power.syncAll(history.getPower()),
        () -> Arrays.fill(history.getPower(), 0));
  }
}
