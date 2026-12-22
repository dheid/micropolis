package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** The palette offers a tool of the modern mode only while its rule is on (#398). */
class ToolPaletteOfferTest {
  private final List<@Nullable MicropolisTool> chosen = new ArrayList<>();
  private final ToolPaletteModel model = new ToolPaletteModel(chosen::add);

  private void windOn() {
    model.offer(rule -> rule == CityRule.WIND_POWER);
  }

  private List<MicropolisTool> offered() {
    return model.offeredRows().stream().flatMap(List::stream).toList();
  }

  @Test
  void offersNoToolOfTheModernModeBeforeTheRulesAreKnown() {
    assertThat(offered()).doesNotContain(MicropolisTool.WIND);
  }

  @Test
  void offersTheWindPlantWithItsRule() {
    windOn();

    assertThat(offered()).containsSubsequence(MicropolisTool.NUCLEAR, MicropolisTool.WIND);
  }

  @Test
  void offersTheSolarPlantWithItsRule() {
    model.offer(rule -> rule == CityRule.SOLAR_POWER);

    assertThat(offered()).containsSubsequence(MicropolisTool.NUCLEAR, MicropolisTool.SOLAR);
  }

  @Test
  void offersTheMuseumWithTheCultureRule() {
    model.offer(rule -> rule == CityRule.CULTURE);

    assertThat(offered()).containsSubsequence(MicropolisTool.AIRPORT, MicropolisTool.MUSEUM);
  }

  @Test
  void keepsEveryRowNarrowEnoughForTheSidePanel() {
    model.offer(rule -> true);

    assertThat(model.offeredRows()).allSatisfy(row -> assertThat(row).hasSizeBetween(1, 3));
  }

  @Test
  void refusesToTakeUpAToolThatIsNotOffered() {
    model.select(MicropolisTool.WIND);

    assertThat(model.selected()).isEqualTo(MicropolisTool.QUERY);
  }

  @Test
  void fallsBackToTheQueryToolWhenTheRuleOfTheChosenToolGoesOff() {
    windOn();
    model.select(MicropolisTool.WIND);
    model.offer(rule -> false);

    assertThat(chosen).containsExactly(MicropolisTool.WIND, MicropolisTool.QUERY);
  }

  @Test
  void tellsSubscribersWhenTheOfferChanges() {
    List<String> calls = new ArrayList<>();
    model.subscribe(() -> calls.add("changed"));
    windOn();

    assertThat(calls).hasSize(1);
  }
}
