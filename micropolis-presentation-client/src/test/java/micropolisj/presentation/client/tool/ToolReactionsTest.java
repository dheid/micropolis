package micropolisj.presentation.client.tool;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.junit.jupiter.api.Test;

/** Each effect of a tool reaches the part of the front end that reacts to it. */
class ToolReactionsTest {
  private static final CityLocation TILE = new CityLocation(3, 4);

  private final List<String> log = new ArrayList<>();
  private final ToolReactions reactions =
      new ToolReactions(
          () -> completedStage(true),
          (x, y) -> log.add("queried " + x + "," + y),
          () -> log.add("built"),
          message -> log.add("message " + message.name()),
          (sound, location) -> log.add("sound " + sound.name() + " " + location.getX()));

  @Test
  void demolitionIsConfirmedByTheWindow() {
    assertThat(reactions.confirmDemolition()).isCompletedWithValue(true);
  }

  @Test
  void queryPassesTheTileOn() {
    reactions.queried(3, 4);

    assertThat(log).containsExactly("queried 3,4");
  }

  @Test
  void buildingReportsTheChangedCity() {
    reactions.built();

    assertThat(log).containsExactly("built");
  }

  @Test
  void messageIsShownInTheWindow() {
    reactions.message(MicropolisMessage.INSUFFICIENT_FUNDS);

    assertThat(log).containsExactly("message INSUFFICIENT_FUNDS");
  }

  @Test
  void soundIsPlayedAtItsTile() {
    reactions.sound(Sound.BUILD, TILE);

    assertThat(log).containsExactly("sound BUILD 3");
  }
}
