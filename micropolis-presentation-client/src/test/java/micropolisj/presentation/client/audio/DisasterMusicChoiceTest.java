package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MusicStyle;
import org.junit.jupiter.api.Test;

/** Which choices of the player let disasters have music, before one strikes and during it. */
class DisasterMusicChoiceTest {
  private static final String CLASSIC = "classic-1";

  private final DisasterStage stage = DisasterStage.inTheModernMode();
  private final MusicStage city = stage.getCity();

  @Test
  void playsNothingWhileTheMusicIsOff() {
    city.switchOff();

    stage.strike(Disaster.FIRE);

    assertThat(city.played()).isEmpty();
  }

  @Test
  void leavesTheMusicOfAClassicCityAlone() {
    city.setMode(GameMode.CLASSIC);
    city.setClassicModeMusic(true);
    city.play();

    stage.strike(Disaster.FIRE);

    assertThat(city.played()).containsExactly(CLASSIC);
  }

  @Test
  void leavesTheClassicStyleInAModernCityAlone() {
    city.setStyle(MusicStyle.CLASSIC);
    city.play();

    stage.strike(Disaster.FIRE);

    assertThat(city.played()).containsExactly(CLASSIC);
  }

  @Test
  void leavesTheMusicAloneWithoutTheFile() {
    DisasterStage without = new DisasterStage(new MusicStage(DisasterStage.DAY));
    without.getCity().play();

    without.strike(Disaster.FIRE);

    assertThat(without.calls()).endsWith("play").doesNotContain("fadeOut PT4S");
  }

  @Test
  void runsNoTimerWithoutADisaster() {
    city.play();

    assertThat(stage.timers()).isZero();
  }

  @Test
  void keepsThePieceWhenAnotherSettingChanges() {
    city.play();
    stage.strike(Disaster.FIRE);

    city.play();

    assertThat(city.played()).hasSize(2);
  }

  @Test
  void endsWithTheMusicThatIsSwitchedOff() {
    city.play();
    stage.strike(Disaster.FIRE);

    city.switchOff();

    assertThat(stage.timers()).isZero();
  }

  @Test
  void returnsToTheProgramWhenTheMusicIsSwitchedOnAgain() {
    city.play();
    stage.strike(Disaster.FIRE);
    city.switchOff();

    city.play();

    assertThat(city.played()).hasSize(3).last().isNotEqualTo(DisasterStage.FIRE);
  }

  @Test
  void makesRoomForTheClassicStyleAtOnce() {
    city.play();
    stage.strike(Disaster.FIRE);
    city.setStyle(MusicStyle.CLASSIC);

    city.play();

    assertThat(stage.calls()).endsWith("fadeOut PT2S", "play");
  }

  @Test
  void endsWhenTheCityBecomesClassic() {
    city.play();
    stage.strike(Disaster.FIRE);
    city.setMode(GameMode.CLASSIC);

    city.play();

    assertThat(stage.calls()).endsWith("fadeOut PT2S");
  }
}
