package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.local;
import static micropolisj.presentation.client.score.comparing.Lists.entry;
import static micropolisj.presentation.client.score.comparing.Lists.gap;
import static micropolisj.presentation.client.score.comparing.Lists.list;
import static micropolisj.presentation.client.score.comparing.Lists.unlistedOwn;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.reading.OwnStanding;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The marked row of a list. */
class OnlineMarkedRowTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private OnlineModel unpublished() {
    comparing.getScores().add(local(1, 500));
    OnlineModel model = comparing.shown();
    comparing
        .getReader()
        .answer(
            list(
                40,
                new OwnStanding(500, 30, 41, 74, 11, /* listed= */ false),
                entry(1, 900),
                gap(),
                unlistedOwn(),
                entry(30, 490)));
    return model;
  }

  @Test
  void marksTheOwnRowFirst() {
    assertThat(unpublished().view().selected()).isEqualTo(2);
  }

  @Test
  void keepsTheMarkedRowWhenANewerListArrives() {
    OnlineModel model = comparing.shown();
    comparing.getReader().answer(list(2, null, entry(1, 900), entry(2, 800)));
    model.select(1);
    comparing.getReader().answer(list(3, null, entry(1, 950), entry(2, 900), entry(3, 800)));

    assertThat(model.view().selected()).isEqualTo(1);
  }
}
