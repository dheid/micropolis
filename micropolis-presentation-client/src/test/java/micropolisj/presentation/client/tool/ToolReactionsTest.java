package micropolisj.presentation.client.tool;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import org.junit.jupiter.api.Test;

/** Each effect of a tool reaches the part of the front end that reacts to it. */
class ToolReactionsTest {
  private static final CityLocation TILE = new CityLocation(3, 4);

  private final List<String> log = new ArrayList<>();
  private final ToolReactions reactions =
      new ToolReactions(
          warning -> completedStage(true),
          (x, y) -> log.add("queried " + x + "," + y),
          () -> log.add("built"),
          message -> log.add("message " + message.name()),
          (sound, location) -> log.add("sound " + sound.name() + " " + location.getX()),
          (tool, location) -> log.add("built with " + tool.name() + " " + location.getX()),
          at -> log.add("grew " + at.getX()),
          (tool, area) -> log.add("applied " + tool.name() + " " + area),
          () -> log.add("player acted"));

  @Test
  void demolitionIsConfirmedByTheWindow() {
    assertThat(reactions.confirmDemolition(new DemolitionWarning(0, /* undoable= */ false)))
        .isCompletedWithValue(true);
  }

  @Test
  void queryPassesTheTileOn() {
    reactions.queried(3, 4);

    assertThat(log).containsExactly("queried 3,4");
  }

  @Test
  void anActionOfThePlayerReachesTheWindow() {
    reactions.playerActed();

    assertThat(log).containsExactly("player acted");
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

  @Test
  void theBuiltStrokeIsHeardAtItsTile() {
    reactions.builtWith(MicropolisTool.RAIL, TILE);

    assertThat(log).containsExactly("built with RAIL 3");
  }

  @Test
  void theGrowingStrokeIsHeardAtThePointer() {
    reactions.strokeGrew(TILE);

    assertThat(log).containsExactly("grew 3");
  }

  @Test
  void theUsedToolReachesTheMapWithItsArea() {
    reactions.applied(MicropolisTool.ROADS, new CityRect(1, 2, 3, 1));

    assertThat(log).containsExactly("applied ROADS [1,2,3x1]");
  }
}
