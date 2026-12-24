package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.compose.dialog.DialogHost;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** What the citizens say to the tax rate once the budget window is closed. */
@NullMarked
class BudgetWindowCrowdTest {
  private final City city = new City(new Random(1));
  private final DialogHost host = new DialogHost();
  private final RecordedCrowd crowd = new RecordedCrowd(city);

  /** A window in which the player has settled on that tax rate by the time it closes. */
  private BudgetWindow choosing(int taxRate) {
    return new BudgetWindow(
        new ImmediateQuestions(),
        host,
        () -> {
          // the form takes back only what changes after this
          city.getBudget().chooseCityTax(taxRate);
          return BudgetForm.from(city.getBudget(), city.getBudgetNumbers(), city.getSettings());
        },
        () -> InterfaceTheme.LIGHT,
        1,
        new Tutorial(),
        crowd.getReactions());
  }

  @Test
  void isAnsweredOnceTheWindowIsClosed() {
    choosing(city.getBudget().getCityTax() + 5).showDue();

    host.dialogs().getFirst().closeRequested();

    assertThat(crowd.getCues()).hasSize(1);
  }

  @Test
  void isNotAnsweredWhileTheWindowIsOpen() {
    choosing(city.getBudget().getCityTax() + 5).showDue();

    assertThat(crowd.getCues()).isEmpty();
  }
}
