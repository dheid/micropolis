package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

/** The switch of the status bar for the light of the map. */
class StatusBarLightTest {
  private final StatusBarModel status = new StatusBarModel();
  private final AtomicInteger changes = new AtomicInteger();

  @Test
  void followsTheTimeOfDayAtFirst() {
    assertThat(status.getLight()).isEqualTo(MapLight.TIME_OF_DAY);
  }

  @Test
  void cannotBeChangedAtFirst() {
    assertThat(status.isLightChangeable()).isFalse();
  }

  @Test
  void showsTheLight() {
    status.showLight(MapLight.NIGHT, /* changeable= */ true);

    assertThat(status.getLight()).isEqualTo(MapLight.NIGHT);
  }

  @Test
  void showsThatTheLightCanBeChanged() {
    status.showLight(MapLight.TIME_OF_DAY, /* changeable= */ true);

    assertThat(status.isLightChangeable()).isTrue();
  }

  @Test
  void tellsSubscribersOfAnotherLight() {
    status.subscribe(changes::incrementAndGet);
    status.showLight(MapLight.DAY, /* changeable= */ false);

    assertThat(changes).hasValue(1);
  }

  @Test
  void tellsSubscribersThatTheLightCanBeChanged() {
    status.subscribe(changes::incrementAndGet);
    status.showLight(MapLight.TIME_OF_DAY, /* changeable= */ true);

    assertThat(changes).hasValue(1);
  }

  @Test
  void tellsNobodyWhenNothingChanges() {
    status.subscribe(changes::incrementAndGet);
    status.showLight(MapLight.TIME_OF_DAY, /* changeable= */ false);

    assertThat(changes).hasValue(0);
  }
}
