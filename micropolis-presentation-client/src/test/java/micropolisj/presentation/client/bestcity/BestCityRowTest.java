package micropolisj.presentation.client.bestcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BestCityRowTest {

  private final BestCityRow row = new BestCityRow();
  private final List<Optional<RowText>> told = new ArrayList<>();

  private Runnable listen() {
    return row.subscribe(() -> told.add(row.line()));
  }

  @Test
  void tellsOfANewLead() {
    listen();

    row.show(Optional.of(new Lead(5)));

    assertThat(told).containsExactly(Optional.of(new Lead(5)));
  }

  @Test
  void tellsNothingWhenTheLeadStays() {
    row.show(Optional.of(new Lead(5)));
    listen();

    row.show(Optional.of(new Lead(5)));

    assertThat(told).isEmpty();
  }

  @Test
  void hidesTheLeadWhileOff() {
    row.show(Optional.of(new Lead(5)));
    listen();

    row.setOn(false);

    assertThat(told).containsExactly(Optional.empty());
  }

  @Test
  void stopsTellingWhoLeft() {
    listen().run();

    row.show(Optional.of(new Lead(5)));

    assertThat(told).isEmpty();
  }
}
