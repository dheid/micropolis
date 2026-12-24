package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.minimap.MiniMapModel;
import org.junit.jupiter.api.Test;

/** The warning of a district whose land value keeps falling leads the player there (#1337). */
class DeclineNoticeTest {

  private static final MicropolisMessage MESSAGE = MicropolisMessage.LAND_VALUE_DECLINING;

  @Test
  void opensAnAlertWithATextThatSaysWhatToCheck() {
    Notice notice = NotificationModel.ofMessage(MESSAGE, new CityLocation(30, 24));

    assertThat(notice.detail()).contains("crime, pollution and traffic");
  }

  @Test
  void showsTheLandValueMapOfTheDistrict() {
    CenteringViewport viewport = new CenteringViewport();
    MiniMapModel miniMap = new MiniMapModel(new City(new Random(1)).getMapSource(), viewport);

    new PlaceShower(miniMap).show(MESSAGE, new CityLocation(30, 24));

    assertThat(miniMap.getState()).isEqualTo(MapState.LANDVALUE_OVERLAY);
  }

  @Test
  void opensNoSecondNoticeWhileTheDeclineLastsIntoTheNextYear() {
    AdviceMemory memory = new AdviceMemory();
    memory.isNews(MESSAGE, 97);

    assertThat(memory.isNews(MESSAGE, 145)).isFalse();
  }
}
