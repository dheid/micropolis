package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import micropolisj.presentation.client.photo.PhotoCaption;
import org.junit.jupiter.api.Test;

class StatusBarCaptionTest {
  private final StatusBarModel model = new StatusBarModel();

  @Test
  void captionsAPictureWithTheNameDateAndPopulationShown() {
    model.showName(Optional.of("Bruce"));
    model.showCensus(new FixedCityTime(4_512), 23_400);

    assertThat(model.getPhotoCaption()).isEqualTo(new PhotoCaption("Bruce", 4_512, 23_400, 0));
  }
}
