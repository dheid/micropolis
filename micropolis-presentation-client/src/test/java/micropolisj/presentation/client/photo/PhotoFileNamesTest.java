package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import org.junit.jupiter.api.Test;

class PhotoFileNamesTest {
  @Test
  void addsThePngSuffixToAName() {
    assertThat(PhotoFileNames.withExtension(new File("dir", "city")))
        .isEqualTo(new File("dir", "city.png"));
  }

  @Test
  void keepsAPngSuffixInAnyCase() {
    assertThat(PhotoFileNames.withExtension(new File("CITY.PNG"))).isEqualTo(new File("CITY.PNG"));
  }

  @Test
  void recognizesPicturesByTheirSuffix() {
    assertThat(PhotoFileNames.isPicture("a.PNG")).isTrue();
  }

  @Test
  void doesNotOfferCities() {
    assertThat(PhotoFileNames.isPicture("a.cty")).isFalse();
  }
}
