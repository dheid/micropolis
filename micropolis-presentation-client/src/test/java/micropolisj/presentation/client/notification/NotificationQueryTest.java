package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationQueryTest {
  private static final CityLocation PLACE = new CityLocation(3, 4);

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void callsAQueryAQuery() {
    assertThat(NotificationModel.ofQuery(PLACE).kind()).isEqualTo(NoticeKind.QUERY);
  }

  @Test
  void titlesAQueryWithTheQueryHeader() {
    assertThat(NotificationModel.ofQuery(PLACE).title()).isEqualTo("Query Zone Status");
  }

  @Test
  void pointsAQueryToItsZone() {
    assertThat(NotificationModel.ofQuery(PLACE).location()).isEqualTo(PLACE);
  }
}
