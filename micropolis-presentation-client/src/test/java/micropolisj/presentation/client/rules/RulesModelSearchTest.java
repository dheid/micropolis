package micropolisj.presentation.client.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.ImmutableList;
import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class RulesModelSearchTest {
  private static final String FIRE = "fire";

  private final RulesModel model = RulesModelFixture.withAllRulesOn();

  @Test
  void searchesTheTitlesAndHintsOfAllGroups() {
    model.setQuery(FIRE);

    assertThat(model.view().sections())
        .extracting(RuleSection::group)
        .containsExactly(RuleGroup.GROWTH, RuleGroup.CITY_SERVICES, RuleGroup.DISASTERS);
  }

  @Test
  void findsARuleByTheWordsOfItsHint() {
    model.setQuery("woods");

    assertThat(model.view().sections())
        .containsExactly(
            new RuleSection(RuleGroup.GROWTH, ImmutableList.of(CityRule.VALUED_PUBLIC_BUILDINGS)));
  }

  @Test
  void ignoresTheCaseOfTheSearch() {
    model.setQuery("WOODS");

    assertThat(model.view().shownCount()).isEqualTo(1);
  }

  @Test
  void keepsTheTypedTextForTheField() {
    model.setQuery("Fire ");

    assertThat(model.view().query()).isEqualTo("Fire ");
  }

  @Test
  void isSearchingWhileTheFieldHoldsText() {
    model.setQuery(FIRE);

    assertThat(model.view().searching()).isTrue();
  }

  @Test
  void isNotSearchingWithBlankText() {
    model.setQuery("   ");

    assertThat(model.view().searching()).isFalse();
  }

  @Test
  void showsTheChosenGroupAgainWhenTheSearchIsCleared() {
    model.chooseGroup(RuleGroup.DISASTERS);
    model.setQuery(FIRE);

    model.setQuery("");

    assertThat(model.view().sections())
        .extracting(RuleSection::group)
        .containsExactly(RuleGroup.DISASTERS);
  }

  @Test
  void clearsTheSearchWhenAGroupIsChosen() {
    model.setQuery(FIRE);

    model.chooseGroup(RuleGroup.GROWTH);

    assertThat(model.view().query()).isEmpty();
  }

  @Test
  void showsNoSectionWithoutHits() {
    model.setQuery("xyzzy");

    assertThat(model.view().sections()).isEqualTo(List.of());
  }

  @Test
  void countsTheHits() {
    model.setQuery(FIRE);

    assertThat(model.view().shownCount()).isEqualTo(5);
  }
}
