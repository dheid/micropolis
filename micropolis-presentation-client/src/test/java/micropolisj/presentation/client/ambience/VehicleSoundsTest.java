package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What moves through the view or close by, and where it is heard from. */
class VehicleSoundsTest {
  private static final int TEN_MINUTES = 600;
  private static final int CLEARED_ZONE = 244;

  private final AmbienceStage stage = new AmbienceStage();

  private List<String> singlesOver(int tile) {
    stage.loopsOver(tile);
    stage.pass(TEN_MINUTES);
    return stage.getOutput().getSingles();
  }

  @ParameterizedTest
  @CsvSource({
    "TRA, 1, train-pass",
    "TRA, 1, train-horn",
    "AIR, 9, jet-takeoff",
    "AIR, 3, jet-landing"
  })
  void hearsAVehicleInView(SpriteKind kind, int frame, String sound) {
    stage.getCity().getSprites().add(new StagedSprite(kind, 10, 10, frame));

    assertThat(singlesOver(CLEARED_ZONE)).contains(sound);
  }

  @ParameterizedTest
  @CsvSource({"100, 10, 1", "10, 60, 1", "10, 10, 0"})
  void hearsNoVehicleThatIsFarAwayOrGone(int column, int row, int frame) {
    stage.getCity().getSprites().add(new StagedSprite(SpriteKind.TRA, column, row, frame));

    assertThat(singlesOver(CLEARED_ZONE)).isEmpty();
  }

  @Test
  void hearsTheRotorOfTheHelicopterAsALoop() {
    stage.getCity().getSprites().add(new StagedSprite(SpriteKind.COP, 10, 10));

    assertThat(stage.loopsOver(CLEARED_ZONE)).containsKey("rotor");
  }

  @Test
  void hearsTheFireEngineWhereItBurns() {
    stage.getCity().buildEverywhere(CLEARED_ZONE);
    stage.getCity().build(56, 3, 4);
    stage.begin();
    stage.pass(TEN_MINUTES);

    assertThat(stage.getOutput().getSingles()).containsOnly("siren-fire");
  }

  @ParameterizedTest
  @CsvSource({"150, true", "50, false"})
  void hearsThePoliceWhereCrimeIsHigh(int crime, boolean heard) {
    stage.getCity().setCrime(crime);

    assertThat(singlesOver(66).contains("siren-police")).isEqualTo(heard);
  }

  @Test
  void placesTheTrainWhereItIsInThePicture() {
    stage.getCity().getSprites().add(new StagedSprite(SpriteKind.TRA, 0, 10));
    singlesOver(CLEARED_ZONE);

    assertThat(stage.getOutput().getPlacements())
        .first()
        .extracting(SoundPlacement::pan)
        .asString()
        .startsWith("-0.6");
  }
}
