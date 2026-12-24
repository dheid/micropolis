package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GameFormats;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class ToolPaletteModelTest {
  private final List<@Nullable MicropolisTool> chosen = new ArrayList<>();
  private final ToolPaletteModel model = new ToolPaletteModel(chosen::add);

  @Test
  void startsWithoutATool() {
    assertThat(model.selected()).isNull();
  }

  @Test
  void takesUpTheChosenTool() {
    model.select(MicropolisTool.PARK);

    assertThat(model.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void reportsTheChosenToolToTheGame() {
    model.select(MicropolisTool.WIRE);

    assertThat(chosen).containsExactly(MicropolisTool.WIRE);
  }

  @Test
  void showsThePriceOfTheChosenTool() {
    model.select(MicropolisTool.BULLDOZER);

    assertThat(model.cost()).isEqualTo(GameFormats.funds(1));
  }

  @Test
  void showsNoPriceForAToolThatIsFree() {
    model.select(MicropolisTool.QUERY);

    assertThat(model.cost()).isEmpty();
  }

  @Test
  void tellsSubscribersAboutAChoice() {
    List<String> calls = new ArrayList<>();
    model.subscribe(() -> calls.add("changed"));
    model.select(MicropolisTool.ROADS);

    assertThat(calls).hasSize(1);
  }

  @Test
  void stopsTellingAfterTheSubscriptionEnded() {
    List<String> calls = new ArrayList<>();
    model.subscribe(() -> calls.add("changed")).run();
    model.select(MicropolisTool.ROADS);

    assertThat(calls).isEmpty();
  }

  @Test
  void offersEveryToolOnce() {
    assertThat(ToolPaletteModel.rows().stream().flatMap(List::stream))
        .containsExactlyInAnyOrder(
            MicropolisTool.BULLDOZER,
            MicropolisTool.WIRE,
            MicropolisTool.PARK,
            MicropolisTool.ROADS,
            MicropolisTool.RAIL,
            MicropolisTool.WIDE_ROADS,
            MicropolisTool.CHALK,
            MicropolisTool.ERASER,
            MicropolisTool.RESIDENTIAL,
            MicropolisTool.COMMERCIAL,
            MicropolisTool.INDUSTRIAL,
            MicropolisTool.FIRE,
            MicropolisTool.QUERY,
            MicropolisTool.POLICE,
            MicropolisTool.POWERPLANT,
            MicropolisTool.NUCLEAR,
            MicropolisTool.WIND,
            MicropolisTool.SOLAR,
            MicropolisTool.STADIUM,
            MicropolisTool.SEAPORT,
            MicropolisTool.AIRPORT,
            MicropolisTool.MUSEUM,
            MicropolisTool.TRAIN_STATION,
            MicropolisTool.STAGE,
            MicropolisTool.LARGE_PARK,
            MicropolisTool.CITY_HALL,
            MicropolisTool.LANDMARK);
  }
}
