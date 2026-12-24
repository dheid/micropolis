package micropolisj.presentation.client.audio;

import java.time.Duration;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.event.MicropolisMessage;

/** The music of a city that disasters strike when a test says so. */
@RequiredArgsConstructor
final class DisasterStage {
  static final String DAY = "village-day";
  static final String OTHER_DAY = "village-day-2";
  static final String FIRE = "disaster-fire";
  static final String NATURE = "disaster-nature";
  static final String MONSTER = "disaster-monster";

  @Getter private final MusicStage city;

  /** A modern city with two pieces of its own and all pieces of the disasters. */
  static DisasterStage inTheModernMode() {
    return new DisasterStage(new MusicStage(DAY, OTHER_DAY, "classic-1", FIRE, NATURE, MONSTER));
  }

  /** The same city with its music on. */
  static DisasterStage playing() {
    DisasterStage stage = inTheModernMode();
    stage.city.play();
    return stage;
  }

  /** A disaster begins and goes on until it is overcome. */
  void strike(Disaster disaster) {
    city.getDangers().add(disaster);
    city.getMusic().received(MicropolisMessage.valueOf(disaster.name() + "_REPORT"));
  }

  void overcome() {
    city.getDangers().clear();
  }

  /** A disaster that is over at once, with its music until that has faded out. */
  void sitOut(Disaster disaster) {
    strike(disaster);
    overcome();
    city.wake();
    pass(Duration.ofSeconds(8));
  }

  void pass(Duration time) {
    city.getClock().advance(time);
  }

  List<String> calls() {
    return city.getOutput().getCalls();
  }

  int timers() {
    return city.getScheduler().activeTasks();
  }
}
