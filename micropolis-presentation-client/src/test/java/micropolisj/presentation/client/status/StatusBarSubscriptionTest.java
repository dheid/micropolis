package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class StatusBarSubscriptionTest {
  private final StatusBarModel model = new StatusBarModel();
  private final AtomicInteger calls = new AtomicInteger();

  @Test
  void tellsSubscribersOfEveryChange() {
    model.subscribe(calls::incrementAndGet);

    model.showSpeed(Speed.SLOW, /* waiting= */ false);

    assertThat(calls).hasValue(1);
  }

  @Test
  void stopsTellingAfterTheSubscriptionEnded() {
    Runnable end = model.subscribe(calls::incrementAndGet);

    end.run();
    model.showSpeed(Speed.SLOW, /* waiting= */ false);

    assertThat(calls).hasValue(0);
  }
}
