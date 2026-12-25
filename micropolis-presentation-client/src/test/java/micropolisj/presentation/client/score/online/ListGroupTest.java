package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class ListGroupTest {

  private static final String HASH =
      "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

  @Test
  void namesEverybody() {
    assertThat(ListGroup.everyone().pathPart()).isEqualTo("everyone");
  }

  @Test
  void namesAPlatform() {
    assertThat(ListGroup.platform(Platform.ANDROID).pathPart()).isEqualTo("platform-android");
  }

  @Test
  void namesACountry() {
    assertThat(ListGroup.country("DE").pathPart()).isEqualTo("country-de");
  }

  @Test
  void namesFriendsByTheStartOfTheHashOfTheirCode() {
    assertThat(ListGroup.friends(HASH).pathPart())
        .isEqualTo("group-0123456789abcdef0123456789abcdef");
  }

  @Test
  void refusesACountryThatIsNone() {
    assertThatIllegalArgumentException().isThrownBy(() -> ListGroup.country("../"));
  }
}
